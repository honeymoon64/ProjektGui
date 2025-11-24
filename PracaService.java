import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PracaService {
    private static PracaService instance;
    private final Database<Praca> database;
    private int currentId = 1;

    private PracaService() {
        this.database = new Database<>(Praca.class);
        initializeIdCounter();
    }

    public static synchronized PracaService getInstance() {
        if (instance == null) {
            instance = new PracaService();
        }
        return instance;
    }

    private void initializeIdCounter() {
        List<Praca> all = database.getAll();
        for (Praca p : all) {
            if (p.getId() >= currentId) {
                currentId = p.getId() + 1;
            }
        }
    }

    public Praca add(Rodzaj rodzajPracy, int czasPracy, String opis) {
        Praca p = new Praca(currentId++, rodzajPracy, czasPracy, opis);
        database.add(p);
        return p;
    }

    public void remove(Praca praca) {
        database.remove(praca);
    }

    public List<Praca> getAll() {
        return database.getAll();
    }

    public Optional<Praca> findById(int id) {
        return database.getAll().stream().filter(p -> p.getId() == id).findFirst();
    }

    public void update(Praca updated) {
        List<Praca> all = new ArrayList<>(database.getAll());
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
