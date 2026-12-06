package travelplanner.repository;

import travelplanner.exception.DataAccessException;
import travelplanner.model.*;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Implementasi PlanRepository menggunakan JDBC MySQL sesuai data/schema.sql.
 * Menerapkan konsep PBO:
 *  - Realization        : implements PlanRepository.
 *  - Polymorphism       : memetakan kolom ENUM `type` pada tabel transportation dan
 *                         accommodation menjadi instance subclass konkret (Flight, Train, Bus,
 *                         Hotel, Hostel).
 *  - Exception Handling : membungkus seluruh SQLException ke dalam DataAccessException.
 *  - Transaction        : menyimpan TripPlan beserta itinerary_day dan itinerary_activity
 *                         secara atomik menggunakan commit() / rollback().
 */
public class MySqlPlanRepository implements PlanRepository {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/travel_planner?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASS = "";

    /** Sumber koneksi JDBC untuk mendukung konfigurasi maupun pengujian */
    @FunctionalInterface
    public interface ConnectionSupplier {
        Connection getConnection() throws SQLException;
    }

    private final ConnectionSupplier connectionSupplier;

    public MySqlPlanRepository() {
        this(
                envOrDefault("DB_URL", DEFAULT_URL),
                envOrDefault("DB_USER", DEFAULT_USER),
                envOrDefault("DB_PASS", DEFAULT_PASS)
        );
    }

    public MySqlPlanRepository(String jdbcUrl, String username, String password) {
        if (jdbcUrl == null || jdbcUrl.isBlank()) {
            throw new IllegalArgumentException("JDBC URL tidak boleh kosong.");
        }
        this.connectionSupplier = () -> DriverManager.getConnection(jdbcUrl, username, password);
    }

    public MySqlPlanRepository(ConnectionSupplier connectionSupplier) {
        if (connectionSupplier == null) {
            throw new IllegalArgumentException("ConnectionSupplier tidak boleh null.");
        }
        this.connectionSupplier = connectionSupplier;
    }

    private static String envOrDefault(String key, String fallback) {
        String val = System.getenv(key);
        return (val != null && !val.isBlank()) ? val : fallback;
    }

    // ==================== Operasi Tulis (Transaksi) ====================

    @Override
    public void savePlan(TripPlan plan) {
        if (plan == null) {
            throw new IllegalArgumentException("TripPlan tidak boleh null.");
        }
        savePlans(List.of(plan));
    }

    /**
     * Menyimpan daftar TripPlan beserta itinerary_day dan itinerary_activity
     * dalam satu transaksi JDBC (commit jika sukses, rollback jika gagal).
     */
    @Override
    public void savePlans(List<TripPlan> plans) {
        if (plans == null) {
            throw new IllegalArgumentException("Daftar rencana tidak boleh null.");
        }

        try (Connection conn = connectionSupplier.getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                for (TripPlan plan : plans) {
                    if (plan != null) {
                        saveSinglePlanInTransaction(conn, plan);
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                rollbackQuietly(conn, e);
                throw new DataAccessException(
                        "Gagal menyimpan rencana perjalanan ke MySQL; transaksi dibatalkan (rollback).", e);
            } catch (RuntimeException e) {
                rollbackQuietly(conn, e);
                throw e;
            } finally {
                restoreAutoCommitQuietly(conn, originalAutoCommit);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal membuka atau menutup koneksi MySQL.", e);
        }
    }

    @Override
    public void deletePlan(String planId) {
        if (planId == null || planId.isBlank()) {
            return;
        }
        String sql = "DELETE FROM trip_plan WHERE id = ?";
        try (Connection conn = connectionSupplier.getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, planId);
                ps.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                rollbackQuietly(conn, e);
                throw new DataAccessException("Gagal menghapus rencana " + planId + "; transaksi di-rollback.", e);
            } finally {
                restoreAutoCommitQuietly(conn, originalAutoCommit);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mengakses database saat menghapus rencana " + planId, e);
        }
    }

    private void saveSinglePlanInTransaction(Connection conn, TripPlan plan) throws SQLException {
        // Pastikan entitas referensi memenuhi constraint FOREIGN KEY di schema.sql
        if (plan.getTraveler() != null) {
            upsertTraveler(conn, plan.getTraveler());
        }
        if (plan.getDestination() != null) {
            upsertDestination(conn, plan.getDestination());
        }
        if (plan.getTransportation() != null) {
            upsertTransportation(conn, plan.getTransportation());
        }
        if (plan.getAccommodation() != null) {
            upsertAccommodation(conn, plan.getAccommodation());
        }

        // 1. Upsert trip_plan
        String upsertPlanSql = """
                INSERT INTO trip_plan
                  (id, traveler_id, destination_id, transportation_id, accommodation_id,
                   people, nights, round_trip, budget_total, budget_spent, status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                  traveler_id       = VALUES(traveler_id),
                  destination_id    = VALUES(destination_id),
                  transportation_id = VALUES(transportation_id),
                  accommodation_id  = VALUES(accommodation_id),
                  people            = VALUES(people),
                  nights            = VALUES(nights),
                  round_trip        = VALUES(round_trip),
                  budget_total      = VALUES(budget_total),
                  budget_spent      = VALUES(budget_spent),
                  status            = VALUES(status)
                """;
        try (PreparedStatement ps = conn.prepareStatement(upsertPlanSql)) {
            ps.setString(1, plan.getId());
            ps.setString(2, plan.getTraveler() != null ? plan.getTraveler().getId() : null);
            ps.setString(3, plan.getDestination() != null ? plan.getDestination().getId() : null);
            ps.setString(4, plan.getTransportation() != null ? plan.getTransportation().getId() : null);
            ps.setString(5, plan.getAccommodation() != null ? plan.getAccommodation().getId() : null);
            ps.setInt(6, plan.getPeople());
            ps.setInt(7, plan.getNights());
            ps.setBoolean(8, plan.isRoundTrip());
            ps.setDouble(9, plan.getBudget() != null ? plan.getBudget().getTotal() : 0);
            ps.setDouble(10, plan.getBudget() != null ? plan.getBudget().getSpent() : 0);
            ps.setString(11, plan.getStatus() != null ? plan.getStatus().name() : PlanStatus.DRAFT.name());
            ps.executeUpdate();
        }

        // 2. Hapus itinerary_day lama (itinerary_activity ikut terhapus oleh ON DELETE CASCADE)
        String deleteDaysSql = "DELETE FROM itinerary_day WHERE plan_id = ?";
        try (PreparedStatement psDel = conn.prepareStatement(deleteDaysSql)) {
            psDel.setString(1, plan.getId());
            psDel.executeUpdate();
        }

        // 3. Simpan ulang itinerary_day dan itinerary_activity dalam transaksi yang sama
        if (plan.getDays() == null || plan.getDays().isEmpty()) {
            return;
        }
        String insertDaySql = "INSERT INTO itinerary_day (plan_id, day_number) VALUES (?, ?)";
        String insertDayActSql = "INSERT INTO itinerary_activity (day_id, activity_id) VALUES (?, ?)";

        try (PreparedStatement psDay = conn.prepareStatement(insertDaySql, Statement.RETURN_GENERATED_KEYS);
             PreparedStatement psAct = conn.prepareStatement(insertDayActSql)) {

            for (ItineraryDay day : plan.getDays()) {
                if (day == null) {
                    continue;
                }
                psDay.setString(1, plan.getId());
                psDay.setInt(2, day.getDayNumber());
                psDay.executeUpdate();

                int generatedDayId;
                try (ResultSet keys = psDay.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Gagal memperoleh generated key id untuk itinerary_day hari ke-"
                                + day.getDayNumber());
                    }
                    generatedDayId = keys.getInt(1);
                }

                if (day.getActivities() != null) {
                    for (Activity act : day.getActivities()) {
                        if (act == null) {
                            continue;
                        }
                        psAct.setInt(1, generatedDayId);
                        psAct.setString(2, act.getId());
                        psAct.executeUpdate();
                    }
                }
            }
        }
    }

    private void upsertTraveler(Connection conn, Traveler traveler) throws SQLException {
        String sqlTraveler = """
                INSERT INTO traveler (id, name) VALUES (?, ?)
                ON DUPLICATE KEY UPDATE name = VALUES(name)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sqlTraveler)) {
            ps.setString(1, traveler.getId());
            ps.setString(2, traveler.getName());
            ps.executeUpdate();
        }

        String delPrefSql = "DELETE FROM traveler_preference WHERE traveler_id = ?";
        try (PreparedStatement psDel = conn.prepareStatement(delPrefSql)) {
            psDel.setString(1, traveler.getId());
            psDel.executeUpdate();
        }

        if (traveler.getPreferences() != null && !traveler.getPreferences().isEmpty()) {
            String insPrefSql = "INSERT INTO traveler_preference (traveler_id, category) VALUES (?, ?)";
            try (PreparedStatement psIns = conn.prepareStatement(insPrefSql)) {
                for (String pref : traveler.getPreferences()) {
                    if (pref != null && !pref.isBlank()) {
                        psIns.setString(1, traveler.getId());
                        psIns.setString(2, pref.trim().toUpperCase());
                        psIns.executeUpdate();
                    }
                }
            }
        }
    }

    private void upsertDestination(Connection conn, Destination dest) throws SQLException {
        String sqlDest = """
                INSERT INTO destination (id, name, city) VALUES (?, ?, ?)
                ON DUPLICATE KEY UPDATE name = VALUES(name), city = VALUES(city)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sqlDest)) {
            ps.setString(1, dest.getId());
            ps.setString(2, dest.getName());
            ps.setString(3, dest.getCity());
            ps.executeUpdate();
        }
    }

    private void upsertTransportation(Connection conn, Transportation t) throws SQLException {
        String sql = """
                INSERT INTO transportation
                  (id, type, name, origin, destination, base_price, departure,
                   airline, baggage_fee, travel_class, operator_name)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                  type          = VALUES(type),
                  name          = VALUES(name),
                  origin        = VALUES(origin),
                  destination   = VALUES(destination),
                  base_price    = VALUES(base_price),
                  departure     = VALUES(departure),
                  airline       = VALUES(airline),
                  baggage_fee   = VALUES(baggage_fee),
                  travel_class  = VALUES(travel_class),
                  operator_name = VALUES(operator_name)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getId());
            ps.setString(3, t.getName());
            ps.setString(4, t.getOrigin());
            ps.setString(5, t.getDestination());
            ps.setDouble(6, t.getBasePrice());
            LocalDateTime dep = (t.getDeparture() != null) ? t.getDeparture() : LocalDateTime.now();
            ps.setTimestamp(7, Timestamp.valueOf(dep));

            // Single-table inheritance mapping dari subclass ke kolom type
            if (t instanceof Flight flight) {
                ps.setString(2, "FLIGHT");
                ps.setString(8, flight.getAirline());
                ps.setDouble(9, flight.getBaggageFee());
                ps.setNull(10, Types.VARCHAR);
                ps.setNull(11, Types.VARCHAR);
            } else if (t instanceof Train train) {
                ps.setString(2, "TRAIN");
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.DECIMAL);
                ps.setString(10, train.getTravelClass());
                ps.setNull(11, Types.VARCHAR);
            } else if (t instanceof Bus bus) {
                ps.setString(2, "BUS");
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.DECIMAL);
                ps.setNull(10, Types.VARCHAR);
                ps.setString(11, bus.getOperatorName());
            } else {
                throw new DataAccessException("Subclass Transportation tidak dikenal: " + t.getClass().getName());
            }
            ps.executeUpdate();
        }
    }

    private void upsertAccommodation(Connection conn, Accommodation a) throws SQLException {
        String sql = """
                INSERT INTO accommodation
                  (id, type, name, city, price_per_night, rating,
                   breakfast_included, breakfast_fee, beds_per_room)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                  type               = VALUES(type),
                  name               = VALUES(name),
                  city               = VALUES(city),
                  price_per_night    = VALUES(price_per_night),
                  rating             = VALUES(rating),
                  breakfast_included = VALUES(breakfast_included),
                  breakfast_fee      = VALUES(breakfast_fee),
                  beds_per_room      = VALUES(beds_per_room)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, a.getId());
            ps.setString(3, a.getName());
            ps.setString(4, a.getCity());
            ps.setDouble(5, a.getPricePerNight());
            ps.setDouble(6, a.getRating());

            if (a instanceof Hotel hotel) {
                ps.setString(2, "HOTEL");
                ps.setBoolean(7, hotel.isBreakfastIncluded());
                ps.setDouble(8, hotel.getBreakfastFee());
                ps.setNull(9, Types.INTEGER);
            } else if (a instanceof Hostel hostel) {
                ps.setString(2, "HOSTEL");
                ps.setNull(7, Types.BOOLEAN);
                ps.setNull(8, Types.DECIMAL);
                ps.setInt(9, hostel.getBedPerRoom());
            } else {
                throw new DataAccessException("Subclass Accommodation tidak dikenal: " + a.getClass().getName());
            }
            ps.executeUpdate();
        }
    }

    // ==================== Operasi Baca ====================

    @Override
    public List<TripPlan> loadPlans() {
        try (Connection conn = connectionSupplier.getConnection()) {
            Map<String, Destination> destMap = loadDestinationMap(conn);
            Map<String, Activity> actMap = indexActivities(destMap.values());
            Map<String, Transportation> transMap = loadTransportationMap(conn);
            Map<String, Accommodation> accomMap = loadAccommodationMap(conn);
            Map<String, Traveler> travelerMap = loadTravelerMap(conn);

            return loadPlansInternal(conn, null, destMap, actMap, transMap, accomMap, travelerMap);
        } catch (SQLException e) {
            throw new DataAccessException("Gagal memuat daftar rencana perjalanan dari MySQL.", e);
        }
    }

    @Override
    public Optional<TripPlan> findById(String planId) {
        if (planId == null || planId.isBlank()) {
            return Optional.empty();
        }
        try (Connection conn = connectionSupplier.getConnection()) {
            Map<String, Destination> destMap = loadDestinationMap(conn);
            Map<String, Activity> actMap = indexActivities(destMap.values());
            Map<String, Transportation> transMap = loadTransportationMap(conn);
            Map<String, Accommodation> accomMap = loadAccommodationMap(conn);
            Map<String, Traveler> travelerMap = loadTravelerMap(conn);

            List<TripPlan> found = loadPlansInternal(conn, planId, destMap, actMap, transMap, accomMap, travelerMap);
            return found.isEmpty() ? Optional.empty() : Optional.of(found.get(0));
        } catch (SQLException e) {
            throw new DataAccessException("Gagal mencari rencana dengan ID: " + planId, e);
        }
    }

    @Override
    public CatalogData loadCatalog() {
        try (Connection conn = connectionSupplier.getConnection()) {
            Map<String, Destination> destMap = loadDestinationMap(conn);
            Map<String, Activity> actMap = indexActivities(destMap.values());
            Map<String, Transportation> transMap = loadTransportationMap(conn);
            Map<String, Accommodation> accomMap = loadAccommodationMap(conn);
            Map<String, Traveler> travelerMap = loadTravelerMap(conn);
            List<TripPlan> plans = loadPlansInternal(conn, null, destMap, actMap, transMap, accomMap, travelerMap);

            CatalogData catalog = new CatalogData();
            catalog.setDestinations(new ArrayList<>(destMap.values()));
            catalog.setTransportations(new ArrayList<>(transMap.values()));
            catalog.setAccommodations(new ArrayList<>(accomMap.values()));
            catalog.setTravelers(new ArrayList<>(travelerMap.values()));
            catalog.setPlans(plans);
            return catalog;
        } catch (SQLException e) {
            throw new DataAccessException("Gagal memuat katalog dari MySQL.", e);
        }
    }

    private List<TripPlan> loadPlansInternal(Connection conn,
                                             String filterPlanId,
                                             Map<String, Destination> destMap,
                                             Map<String, Activity> actMap,
                                             Map<String, Transportation> transMap,
                                             Map<String, Accommodation> accomMap,
                                             Map<String, Traveler> travelerMap) throws SQLException {
        String baseSql = """
                SELECT id, traveler_id, destination_id, transportation_id, accommodation_id,
                       people, nights, round_trip, budget_total, budget_spent, status
                FROM trip_plan
                """;
        String sql = (filterPlanId != null) ? baseSql + " WHERE id = ?" : baseSql + " ORDER BY id";

        List<TripPlan> plans = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (filterPlanId != null) {
                ps.setString(1, filterPlanId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String planId = rs.getString("id");
                    Traveler traveler = travelerMap.get(rs.getString("traveler_id"));
                    Destination destination = destMap.get(rs.getString("destination_id"));
                    Transportation transportation = transMap.get(rs.getString("transportation_id"));
                    Accommodation accommodation = accomMap.get(rs.getString("accommodation_id"));

                    Budget budget = new Budget(rs.getDouble("budget_total"));
                    budget.setSpent(rs.getDouble("budget_spent"));

                    TripPlan plan = new TripPlan(
                            planId,
                            traveler,
                            destination,
                            transportation,
                            accommodation,
                            budget,
                            rs.getInt("people"),
                            rs.getInt("nights"),
                            rs.getBoolean("round_trip")
                    );
                    plan.setStatus(PlanStatus.valueOf(rs.getString("status")));
                    plan.setDays(loadItineraryDays(conn, planId, actMap));
                    plans.add(plan);
                }
            }
        }
        return plans;
    }

    private List<ItineraryDay> loadItineraryDays(Connection conn,
                                                 String planId,
                                                 Map<String, Activity> actMap) throws SQLException {
        String sqlDays = "SELECT id, day_number FROM itinerary_day WHERE plan_id = ? ORDER BY day_number";
        String sqlActs = "SELECT activity_id FROM itinerary_activity WHERE day_id = ?";

        List<ItineraryDay> days = new ArrayList<>();
        try (PreparedStatement psDay = conn.prepareStatement(sqlDays);
             PreparedStatement psAct = conn.prepareStatement(sqlActs)) {

            psDay.setString(1, planId);
            try (ResultSet rsDay = psDay.executeQuery()) {
                while (rsDay.next()) {
                    int dayId = rsDay.getInt("id");
                    ItineraryDay day = new ItineraryDay(rsDay.getInt("day_number"));

                    psAct.setInt(1, dayId);
                    try (ResultSet rsAct = psAct.executeQuery()) {
                        while (rsAct.next()) {
                            Activity act = actMap.get(rsAct.getString("activity_id"));
                            if (act != null) {
                                day.addActivity(act);
                            }
                        }
                    }
                    days.add(day);
                }
            }
        }
        return days;
    }

    private Map<String, Destination> loadDestinationMap(Connection conn) throws SQLException {
        Map<String, Destination> map = new LinkedHashMap<>();
        String sqlDest = "SELECT id, name, city FROM destination ORDER BY id";
        try (PreparedStatement ps = conn.prepareStatement(sqlDest);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Destination d = new Destination(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("city")
                );
                map.put(d.getId(), d);
            }
        }

        String sqlAct = "SELECT id, destination_id, name, category, price, duration_hours FROM activity ORDER BY id";
        try (PreparedStatement ps = conn.prepareStatement(sqlAct);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String destId = rs.getString("destination_id");
                Destination dest = map.get(destId);
                if (dest != null) {
                    Activity act = new Activity(
                            rs.getString("id"),
                            rs.getString("name"),
                            rs.getString("category"),
                            rs.getDouble("price"),
                            rs.getInt("duration_hours")
                    );
                    dest.addActivity(act);
                }
            }
        }
        return map;
    }

    private Map<String, Activity> indexActivities(Collection<Destination> destinations) {
        Map<String, Activity> actMap = new HashMap<>();
        for (Destination dest : destinations) {
            for (Activity act : dest.getActivities()) {
                actMap.put(act.getId(), act);
            }
        }
        return actMap;
    }

    private Map<String, Traveler> loadTravelerMap(Connection conn) throws SQLException {
        Map<String, Traveler> map = new LinkedHashMap<>();
        String sqlTraveler = "SELECT id, name FROM traveler ORDER BY id";
        try (PreparedStatement ps = conn.prepareStatement(sqlTraveler);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Traveler t = new Traveler(rs.getString("id"), rs.getString("name"));
                map.put(t.getId(), t);
            }
        }

        String sqlPref = "SELECT traveler_id, category FROM traveler_preference";
        try (PreparedStatement ps = conn.prepareStatement(sqlPref);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Traveler t = map.get(rs.getString("traveler_id"));
                if (t != null) {
                    t.addPreference(rs.getString("category"));
                }
            }
        }
        return map;
    }

    private Map<String, Transportation> loadTransportationMap(Connection conn) throws SQLException {
        Map<String, Transportation> map = new LinkedHashMap<>();
        String sql = """
                SELECT id, type, name, origin, destination, base_price, departure,
                       airline, baggage_fee, travel_class, operator_name
                FROM transportation
                ORDER BY id
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Transportation t = mapTransportation(rs);
                map.put(t.getId(), t);
            }
        }
        return map;
    }

    private Map<String, Accommodation> loadAccommodationMap(Connection conn) throws SQLException {
        Map<String, Accommodation> map = new LinkedHashMap<>();
        String sql = """
                SELECT id, type, name, city, price_per_night, rating,
                       breakfast_included, breakfast_fee, beds_per_room
                FROM accommodation
                ORDER BY id
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Accommodation a = mapAccommodation(rs);
                map.put(a.getId(), a);
            }
        }
        return map;
    }

    // ==================== Mapper Polimorfik Berbasis Kolom `type` ====================

    /**
     * Memetakan satu baris tabel `transportation` ke subclass Flight, Train, atau Bus
     * berdasarkan kolom ENUM `type` (Single Table Inheritance).
     */
    private Transportation mapTransportation(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        String typeRaw = rs.getString("type");
        if (typeRaw == null) {
            throw new DataAccessException("Kolom 'type' bernilai null pada tabel transportation (id=" + id + ").");
        }
        String name = rs.getString("name");
        String origin = rs.getString("origin");
        String destination = rs.getString("destination");
        double basePrice = rs.getDouble("base_price");
        Timestamp depTs = rs.getTimestamp("departure");
        LocalDateTime departure = (depTs != null) ? depTs.toLocalDateTime() : null;

        return switch (typeRaw.trim().toUpperCase()) {
            case "FLIGHT" -> new Flight(
                    id, name, origin, destination, basePrice, departure,
                    rs.getString("airline"),
                    getDoubleOrZero(rs, "baggage_fee")
            );
            case "TRAIN" -> new Train(
                    id, name, origin, destination, basePrice, departure,
                    rs.getString("travel_class")
            );
            case "BUS" -> new Bus(
                    id, name, origin, destination, basePrice, departure,
                    rs.getString("operator_name")
            );
            default -> throw new DataAccessException(
                    "Nilai kolom 'type' transportation tidak dikenal: " + typeRaw + " (id=" + id + ")");
        };
    }

    /**
     * Memetakan satu baris tabel `accommodation` ke subclass Hotel atau Hostel
     * berdasarkan kolom ENUM `type` (Single Table Inheritance).
     */
    private Accommodation mapAccommodation(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        String typeRaw = rs.getString("type");
        if (typeRaw == null) {
            throw new DataAccessException("Kolom 'type' bernilai null pada tabel accommodation (id=" + id + ").");
        }
        String name = rs.getString("name");
        String city = rs.getString("city");
        double pricePerNight = rs.getDouble("price_per_night");
        double rating = rs.getDouble("rating");

        return switch (typeRaw.trim().toUpperCase()) {
            case "HOTEL" -> new Hotel(
                    id, name, city, pricePerNight, rating,
                    rs.getBoolean("breakfast_included"),
                    getDoubleOrZero(rs, "breakfast_fee")
            );
            case "HOSTEL" -> new Hostel(
                    id, name, city, pricePerNight, rating,
                    getIntOrZero(rs, "beds_per_room")
            );
            default -> throw new DataAccessException(
                    "Nilai kolom 'type' accommodation tidak dikenal: " + typeRaw + " (id=" + id + ")");
        };
    }

    private double getDoubleOrZero(ResultSet rs, String col) throws SQLException {
        double val = rs.getDouble(col);
        return rs.wasNull() ? 0.0 : val;
    }

    private int getIntOrZero(ResultSet rs, String col) throws SQLException {
        int val = rs.getInt(col);
        return rs.wasNull() ? 0 : val;
    }

    private void rollbackQuietly(Connection conn, Exception original) {
        try {
            conn.rollback();
        } catch (SQLException rollbackEx) {
            original.addSuppressed(rollbackEx);
        }
    }

    private void restoreAutoCommitQuietly(Connection conn, boolean originalAutoCommit) {
        try {
            conn.setAutoCommit(originalAutoCommit);
        } catch (SQLException ignored) {
            // Abaikan kegagalan restore autoCommit sebelum koneksi ditutup
        }
    }
}
