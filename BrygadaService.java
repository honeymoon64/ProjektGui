import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BrygadaService {
    private static BrygadaService instance;
    private final Database<Brygada> database;
    private int currentId = 1;

    private BrygadaService() {
        this.database = new Database<>(Brygada.class);
        initializeIdCounter();
    }


    public static synchronized BrygadaService getInstance() {
        if (instance == null) {
            instance = new BrygadaService();
        }
        return instance;
    }


    private void initializeIdCounter() {
        List<Brygada> all = database.getAll();
        for (Brygada b : all) {
            if (b.getId() >= currentId) {
                currentId = b.getId() + 1;
            }
        }
    }

    public Brygada add(String nazwa, Brygadzista brygadzista) {
        Brygada brygada = new Brygada(currentId++, nazwa, brygadzista);

        database.add(brygada);
        return brygada;
    }

    public void remove(Brygada brygada) {
        database.remove(brygada);
    }

    public List<Brygada> getAll() {
        return database.getAll();
    }

    public Optional<Brygada> findById(int id) {
        return database.getAll().stream()
                .filter(b -> b.getId() == id)
                .findFirst();
    }

    public void update(Brygada updated) {
        List<Brygada> all = new ArrayList<>(database.getAll());
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getId() == updated.getId()) {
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
