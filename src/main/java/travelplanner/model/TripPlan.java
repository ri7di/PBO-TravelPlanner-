package travelplanner.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Rencana perjalanan lengkap milik seorang Traveler.
 * Menerapkan konsep PBO:
 *  - Association : berelasi dengan Traveler, Destination, Transportation, Accommodation.
 *  - Composition : memiliki Budget dan daftar ItineraryDay (siklus hidup terikat TripPlan).
 *  - Constructor : validasi people ≥ 1 dan nights ≥ 1 (BR-09).
 */
public class TripPlan {

    private String id;
    // Association: objek tetap ada meski TripPlan dihapus
    private Traveler traveler;
    private Destination destination;
    private Transportation transportation;
    private Accommodation accommodation;
    // Composition: Budget dan ItineraryDay dimiliki secara utuh oleh TripPlan
    private Budget budget;
    private int people;
    private int nights;
    private boolean roundTrip;
    private List<ItineraryDay> days;
    private PlanStatus status;

    /** Konstruktor default untuk deserialisasi JSON (Gson) dan builder alternatif */
    public TripPlan() {
        this.days = new ArrayList<>();
        this.status = PlanStatus.DRAFT;
    }

    /** Konstruktor lengkap dengan validasi jumlah orang, malam, dan anggaran */
    public TripPlan(String id, Traveler traveler, Destination destination,
                    Transportation transportation, Accommodation accommodation,
                    Budget budget, int people, int nights, boolean roundTrip) {
        if (people < 1) {
            throw new IllegalArgumentException("Jumlah orang minimal 1.");
        }
        if (nights < 1) {
            throw new IllegalArgumentException("Jumlah malam minimal 1.");
        }
        if (budget == null) {
            throw new IllegalArgumentException("Budget tidak boleh null.");
        }
        this.id = id;
        this.traveler = traveler;
        this.destination = destination;
        this.transportation = transportation;
        this.accommodation = accommodation;
        this.budget = budget;
        this.people = people;
        this.nights = nights;
        this.roundTrip = roundTrip;
        this.days = new ArrayList<>();
        this.status = PlanStatus.DRAFT;
    }

    /** Overload konstruktor (Composition): TripPlan langsung membentuk objek Budget sendiri */
    public TripPlan(String id, Traveler traveler, Destination destination,
                    Transportation transportation, Accommodation accommodation,
                    double budgetTotal, int people, int nights, boolean roundTrip) {
        this(id, traveler, destination, transportation, accommodation,
             new Budget(budgetTotal), people, nights, roundTrip);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Traveler getTraveler() { return traveler; }
    public void setTraveler(Traveler traveler) { this.traveler = traveler; }

    public Destination getDestination() { return destination; }
    public void setDestination(Destination destination) { this.destination = destination; }

    public Transportation getTransportation() { return transportation; }
    public void setTransportation(Transportation transportation) { this.transportation = transportation; }

    public Accommodation getAccommodation() { return accommodation; }
    public void setAccommodation(Accommodation accommodation) { this.accommodation = accommodation; }

    public Budget getBudget() { return budget; }
    public void setBudget(Budget budget) { this.budget = budget; }

    public int getPeople() { return people; }
    public void setPeople(int people) { this.people = people; }

    public int getNights() { return nights; }
    public void setNights(int nights) { this.nights = nights; }

    public boolean isRoundTrip() { return roundTrip; }
    public void setRoundTrip(boolean roundTrip) { this.roundTrip = roundTrip; }

    public List<ItineraryDay> getDays() { return days; }
    public void setDays(List<ItineraryDay> days) {
        this.days = (days != null) ? days : new ArrayList<>();
    }

    public PlanStatus getStatus() { return status; }
    public void setStatus(PlanStatus status) { this.status = status; }

    /** Menambahkan hari ke dalam daftar itinerari (Composition) */
    public void addDay(ItineraryDay day) {
        if (day != null) {
            this.days.add(day);
        }
    }
}
