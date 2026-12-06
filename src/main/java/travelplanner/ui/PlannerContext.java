package travelplanner.ui;

import travelplanner.model.Accommodation;
import travelplanner.model.Destination;
import travelplanner.model.Transportation;
import travelplanner.model.Traveler;
import travelplanner.model.TripPlan;
import travelplanner.repository.PlanRepository;
import travelplanner.service.TravelPlanner;

import java.util.ArrayList;
import java.util.List;

/**
 * Konteks state bersama untuk seluruh tab UI JavaFX.
 * Mengoordinasikan TravelPlanner, PlanRepository, katalog awal, rencana aktif,
 * serta notifikasi refresh ke seluruh layar saat data berubah.
 */
public class PlannerContext {

    private final TravelPlanner planner;
    private final PlanRepository repository;
    private final PlanRepository.CatalogData catalogData;
    private final List<Runnable> refreshListeners;
    private TripPlan activePlan;

    public PlannerContext(TravelPlanner planner, PlanRepository repository,
                          PlanRepository.CatalogData catalogData) {
        this.planner = planner;
        this.repository = repository;
        this.catalogData = catalogData;
        this.refreshListeners = new ArrayList<>();
        loadInitialData();
    }

    /** Memuat katalog destinasi, transportasi, akomodasi, dan rencana awal */
    private void loadInitialData() {
        for (Destination d : catalogData.getDestinations()) {
            planner.addDestination(d);
        }
        for (Transportation t : catalogData.getTransportations()) {
            planner.addTransportation(t);
        }
        for (Accommodation a : catalogData.getAccommodations()) {
            planner.addAccommodation(a);
        }
        List<TripPlan> savedPlans = repository.loadPlans();
        planner.getPlans().addAll(savedPlans);
        if (!planner.getPlans().isEmpty()) {
            this.activePlan = planner.getPlans().get(0);
        }
    }

    /** Menyimpan daftar rencana terkini ke JSON melalui PlanRepository */
    public void saveAllPlans() {
        repository.savePlans(planner.getPlans());
    }

    /** Mendaftarkan listener refresh yang dipanggil tiap kali state rencana berubah */
    public void addRefreshListener(Runnable listener) {
        if (listener != null) {
            refreshListeners.add(listener);
        }
    }

    /** Memicu pembaruan tampilan seluruh tab yang terdaftar */
    public void notifyRefresh() {
        for (Runnable listener : refreshListeners) {
            listener.run();
        }
    }

    public TravelPlanner getPlanner() { return planner; }
    public PlanRepository getRepository() { return repository; }
    public PlanRepository.CatalogData getCatalogData() { return catalogData; }

    public TripPlan getActivePlan() { return activePlan; }
    public void setActivePlan(TripPlan activePlan) {
        this.activePlan = activePlan;
        notifyRefresh();
    }

    public Traveler getDefaultTraveler() {
        if (catalogData.getTravelers() != null && !catalogData.getTravelers().isEmpty()) {
            return catalogData.getTravelers().get(0);
        }
        return new Traveler("T1", "Traveler");
    }
}
