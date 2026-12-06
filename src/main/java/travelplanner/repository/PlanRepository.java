package travelplanner.repository;

import travelplanner.exception.DataAccessException;
import travelplanner.model.Accommodation;
import travelplanner.model.Destination;
import travelplanner.model.Transportation;
import travelplanner.model.Traveler;
import travelplanner.model.TripPlan;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Kontrak (interface) persistensi data rencana perjalanan dan katalog.
 * Menerapkan konsep PBO: Abstraction & Polymorphism — kode layanan dan UI
 * bergantung pada interface ini sehingga implementasi penyimpanan dapat ditukar
 * antara JSON (JsonPlanRepository) dan MySQL JDBC (MySqlPlanRepository).
 */
public interface PlanRepository {

    /** Menyimpan satu rencana perjalanan beserta seluruh hari dan aktivitas itinerarinya */
    void savePlan(TripPlan plan) throws DataAccessException;

    /** Menyimpan seluruh daftar rencana perjalanan */
    void savePlans(List<TripPlan> plans) throws DataAccessException;

    /** Memuat seluruh daftar rencana perjalanan */
    List<TripPlan> loadPlans() throws DataAccessException;

    /** Mencari satu rencana perjalanan berdasarkan ID */
    Optional<TripPlan> findById(String planId) throws DataAccessException;

    /** Menghapus rencana perjalanan berdasarkan ID */
    void deletePlan(String planId) throws DataAccessException;

    /** Memuat data katalog destinasi, transportasi, akomodasi, traveler, dan rencana awal */
    CatalogData loadCatalog() throws DataAccessException;

    /**
     * DTO penampung seluruh isi katalog (destinasi, transportasi, akomodasi, traveler, rencana).
     */
    class CatalogData {
        private List<Destination> destinations = new ArrayList<>();
        private List<Transportation> transportations = new ArrayList<>();
        private List<Accommodation> accommodations = new ArrayList<>();
        private List<Traveler> travelers = new ArrayList<>();
        private List<TripPlan> plans = new ArrayList<>();

        public List<Destination> getDestinations() { return destinations; }
        public void setDestinations(List<Destination> destinations) { this.destinations = destinations; }

        public List<Transportation> getTransportations() { return transportations; }
        public void setTransportations(List<Transportation> transportations) { this.transportations = transportations; }

        public List<Accommodation> getAccommodations() { return accommodations; }
        public void setAccommodations(List<Accommodation> accommodations) { this.accommodations = accommodations; }

        public List<Traveler> getTravelers() { return travelers; }
        public void setTravelers(List<Traveler> travelers) { this.travelers = travelers; }

        public List<TripPlan> getPlans() { return plans; }
        public void setPlans(List<TripPlan> plans) { this.plans = plans; }
    }
}
