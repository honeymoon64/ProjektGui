import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ZlecenieService {
    private static ZlecenieService instance;
    private final Database<Zlecenie> database;
    private int currentId = 1;

    private ZlecenieService() {
        this.database = new Database<>(Zlecenie.class);
        initializeIdCounter();
    }

    public static synchronized ZlecenieService getInstance() {
        if (instance == null) {
            instance = new ZlecenieService();
        }
        return instance;
    }

    private void initializeIdCounter() {
        List<Zlecenie> all = database.getAll();
        for (Zlecenie z : all) {
            if (z.getId() >= currentId) {
                currentId = z.getId() + 1;
            }
        }
    }

    public Zlecenie add(Brygada brygada, Plan plan, LocalDateTime date) {
        Zlecenie zlecenie = new Zlecenie(currentId++, brygada, plan, date);
        database.add(zlecenie);
        return zlecenie;
    }

    public void remove(Zlecenie zlecenie) {
        database.remove(zlecenie);
    }

    public List<Zlecenie> getAll() {
        return database.getAll();
    }

    public Optional<Zlecenie> findById(int id) {
        return database.getAll().stream()
                .filter(z -> z.getId() == id)
                .findFirst();
    }

    public void update(Zlecenie updated) {
        List<Zlecenie> all = new ArrayList<>(database.getAll());

        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getId() == updated.getId()) {
                Zlecenie original = all.get(i);


                if (updated.getListaPrac() == null || updated.getListaPrac().isEmpty()) {
                    updated.getListaPrac().clear();
                    updated.getListaPrac().addAll(original.getListaPrac());
                }

                all.set(i, updated);
                break;
            }
        }

        database.replaceAll(all);
    }

    public void clearAll() {
        database.clear();
        currentId = 1;
    }
}
