import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UzytkownikService {

    private static UzytkownikService instance;

    private final Database<Uzytkownik> database;
    private int currentId = 1;

    private UzytkownikService() {
        this.database = new Database<>(Uzytkownik.class);
        initializeIdCounter();
    }

    public static synchronized UzytkownikService getInstance() {
        if (instance == null) {
            instance = new UzytkownikService();
        }
        return instance;
    }

    private void initializeIdCounter() {
        List<Uzytkownik> all = database.getAll();
        for (Uzytkownik u : all) {
            if (u.getId() >= currentId) {
                currentId = u.getId() + 1;
            }
        }
    }

    public Uzytkownik add(String imie, String nazwisko, LocalDate dataUrodzenia, DzialPracownikow dzial, String login, String password) {
        Uzytkownik uzytkownik = new Uzytkownik(currentId++, imie, nazwisko, dataUrodzenia, dzial, login, password);
        database.add(uzytkownik);
        return uzytkownik;
    }

    public void remove(Uzytkownik uzytkownik) {
        database.remove(uzytkownik);
    }

    public List<Uzytkownik> getAll() {
        return database.getAll();
    }

    public Optional<Uzytkownik> findById(int id) {
        return database.getAll().stream().filter(u -> u.getId() == id).findFirst();
    }

    public void update(Uzytkownik updated) {
        List<Uzytkownik> all = new ArrayList<>(database.getAll());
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
