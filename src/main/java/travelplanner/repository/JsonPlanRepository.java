package travelplanner.repository;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import travelplanner.exception.DataAccessException;
import travelplanner.model.*;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementasi PlanRepository berbasis file JSON menggunakan Gson.
 * Menerapkan konsep PBO:
 *  - Realization  : implements PlanRepository.
 *  - Polymorphism : TypeAdapter berbasis field "type" untuk Transportation & Accommodation.
 */
public class JsonPlanRepository implements PlanRepository {

    private static final String DEFAULT_PLANS_FILE = "data/plans.json";
    private static final String DEFAULT_SEED_FILE  = "data/seed.json";
    private static final String TYPE_FIELD         = "type";

    private final Path plansPath;
    private final Path seedPath;
    private final Gson gson;

    public JsonPlanRepository() {
        this(DEFAULT_PLANS_FILE, DEFAULT_SEED_FILE);
    }

    /** Konstruktor overload untuk pengujian dengan path file kustom */
    public JsonPlanRepository(String plansFilePath, String seedFilePath) {
        if (plansFilePath == null || plansFilePath.isBlank()) {
            throw new IllegalArgumentException("Path plansFile tidak boleh kosong.");
        }
        if (seedFilePath == null || seedFilePath.isBlank()) {
            throw new IllegalArgumentException("Path seedFile tidak boleh kosong.");
        }
        this.plansPath = Paths.get(plansFilePath);
        this.seedPath  = Paths.get(seedFilePath);
        this.gson      = buildGson();
    }

    private Gson buildGson() {
        return new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(Transportation.class, new TransportationAdapter())
                .registerTypeAdapter(Accommodation.class, new AccommodationAdapter())
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
    }

    @Override
    public void savePlan(TripPlan plan) {
        if (plan == null) {
            throw new IllegalArgumentException("TripPlan tidak boleh null.");
        }
        List<TripPlan> plans = new ArrayList<>(loadPlans());
        boolean updated = false;
        for (int i = 0; i < plans.size(); i++) {
            if (plans.get(i).getId() != null && plans.get(i).getId().equals(plan.getId())) {
                plans.set(i, plan);
                updated = true;
                break;
            }
        }
        if (!updated) {
            plans.add(plan);
        }
        savePlans(plans);
    }

    @Override
    public void savePlans(List<TripPlan> plans) {
        if (plans == null) {
            throw new IllegalArgumentException("Daftar rencana tidak boleh null.");
        }
        try {
            Path parent = plansPath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (Writer writer = Files.newBufferedWriter(plansPath, StandardCharsets.UTF_8)) {
                gson.toJson(plans, writer);
            }
        } catch (IOException e) {
            throw new DataAccessException("Gagal menyimpan rencana ke " + plansPath, e);
        }
    }

    @Override
    public List<TripPlan> loadPlans() {
        if (Files.exists(plansPath)) {
            try (Reader reader = Files.newBufferedReader(plansPath, StandardCharsets.UTF_8)) {
                Type listType = new TypeToken<List<TripPlan>>() {}.getType();
                List<TripPlan> loaded = gson.fromJson(reader, listType);
                return (loaded != null) ? loaded : new ArrayList<>();
            } catch (IOException e) {
                throw new DataAccessException("Gagal membaca rencana dari " + plansPath, e);
            }
        }

        if (Files.exists(seedPath)) {
            CatalogData seed = loadCatalog();
            return (seed.getPlans() != null) ? seed.getPlans() : new ArrayList<>();
        }
        return new ArrayList<>();
    }

    @Override
    public Optional<TripPlan> findById(String planId) {
        if (planId == null || planId.isBlank()) {
            return Optional.empty();
        }
        return loadPlans().stream()
                .filter(p -> planId.equals(p.getId()))
                .findFirst();
    }

    @Override
    public void deletePlan(String planId) {
        if (planId == null || planId.isBlank()) {
            return;
        }
        List<TripPlan> plans = new ArrayList<>(loadPlans());
        plans.removeIf(p -> planId.equals(p.getId()));
        savePlans(plans);
    }

    @Override
    public CatalogData loadCatalog() {
        if (!Files.exists(seedPath)) {
            throw new DataAccessException("File seed tidak ditemukan: " + seedPath);
        }
        try (Reader reader = Files.newBufferedReader(seedPath, StandardCharsets.UTF_8)) {
            CatalogData data = gson.fromJson(reader, CatalogData.class);
            if (data == null) {
                throw new DataAccessException("Isi file seed kosong: " + seedPath);
            }
            return data;
        } catch (IOException e) {
            throw new DataAccessException("Gagal membaca katalog dari " + seedPath, e);
        }
    }

    private static class TransportationAdapter
            implements JsonSerializer<Transportation>, JsonDeserializer<Transportation> {

        @Override
        public JsonElement serialize(Transportation src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject obj = context.serialize(src, src.getClass()).getAsJsonObject();
            obj.addProperty(TYPE_FIELD, src.getClass().getSimpleName());
            return obj;
        }

        @Override
        public Transportation deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
                throws JsonParseException {
            JsonObject obj = json.getAsJsonObject();
            JsonElement typeEl = obj.get(TYPE_FIELD);
            if (typeEl == null || typeEl.isJsonNull()) {
                throw new JsonParseException("Field 'type' tidak ditemukan pada data Transportation.");
            }
            String type = typeEl.getAsString().trim().toLowerCase();
            return switch (type) {
                case "flight" -> context.deserialize(obj, Flight.class);
                case "train"  -> context.deserialize(obj, Train.class);
                case "bus"    -> context.deserialize(obj, Bus.class);
                default -> throw new JsonParseException("Tipe Transportation tidak dikenal: " + typeEl.getAsString());
            };
        }
    }

    private static class AccommodationAdapter
            implements JsonSerializer<Accommodation>, JsonDeserializer<Accommodation> {

        @Override
        public JsonElement serialize(Accommodation src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject obj = context.serialize(src, src.getClass()).getAsJsonObject();
            obj.addProperty(TYPE_FIELD, src.getClass().getSimpleName());
            return obj;
        }

        @Override
        public Accommodation deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
                throws JsonParseException {
            JsonObject obj = json.getAsJsonObject();
            JsonElement typeEl = obj.get(TYPE_FIELD);
            if (typeEl == null || typeEl.isJsonNull()) {
                throw new JsonParseException("Field 'type' tidak ditemukan pada data Accommodation.");
            }
            String type = typeEl.getAsString().trim().toLowerCase();
            return switch (type) {
                case "hotel"  -> context.deserialize(obj, Hotel.class);
                case "hostel" -> context.deserialize(obj, Hostel.class);
                default -> throw new JsonParseException("Tipe Accommodation tidak dikenal: " + typeEl.getAsString());
            };
        }
    }

    private static class LocalDateTimeAdapter
            implements JsonSerializer<LocalDateTime>, JsonDeserializer<LocalDateTime> {

        private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

        @Override
        public JsonElement serialize(LocalDateTime src, Type typeOfSrc, JsonSerializationContext context) {
            return new JsonPrimitive(FORMATTER.format(src));
        }

        @Override
        public LocalDateTime deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
                throws JsonParseException {
            return LocalDateTime.parse(json.getAsString(), FORMATTER);
        }
    }
}
