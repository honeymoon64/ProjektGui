import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PracownikService {
    private static PracownikService instance;
    private final Database<Pracownik> database;
    private int currentId = 1;

    private PracownikService() {
        this.database = new Database<>(Pracownik.class);
        initializeIdCounter();
    }


    public static synchronized PracownikService getInstance() {
        if (instance == null) {
            instance = new PracownikService();
        }
        return instance;
    }

    private void initializeIdCounter() {
        List<Pracownik> all = database.getAll();
        for (Pracownik p : all) {
            if (p.getId() >= currentId) {
                currentId = p.getId() + 1;
            }
        }
    }

    public Pracownik add(String imie, String nazwisko, LocalDate dataUrodzenia, DzialPracownikow dzial) {
        Pracownik p = new Pracownik(currentId++, imie, nazwisko, dataUrodzenia, dzial);
        database.add(p);
        return p;
    }

    public void remove(Pracownik pracownik) {
        database.remove(pracownik);
    }

    public List<Pracownik> getAll() {
        return database.getAll();
    }

    public Optional<Pracownik> findById(int id) {
        return database.getAll().stream().filter(p -> p.getId() == id).findFirst();
    }

    public void update(Pracownik updated) {
        List<Pracownik> all = new ArrayList<>(database.getAll());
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
