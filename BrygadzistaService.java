import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BrygadzistaService {

    private static BrygadzistaService instance;

    private final Database<Brygadzista> database;
    private int currentId = 1;


    private BrygadzistaService() {
        this.database = new Database<>(Brygadzista.class);
        initializeIdCounter();
    }


    public static synchronized BrygadzistaService getInstance() {
        if (instance == null) {
            instance = new BrygadzistaService();
        }
        return instance;
    }

    private void initializeIdCounter() {
        List<Brygadzista> all = database.getAll();
        for (Brygadzista b : all) {
            if (b.getId() >= currentId) {
                currentId = b.getId() + 1;
            }
        }
    }

    public List<Brygadzista> getAll() {
        return database.getAll();
    }

    public Optional<Brygadzista> findById(int id) {
        return database.getAll().stream()
                .filter(b -> b.getId() == id)
                .findFirst();
    }

    public Brygadzista add(String imie, String nazwisko, LocalDate dataUrodzenia, DzialPracownikow dzial, String login, String haslo) {
        Brygadzista b = new Brygadzista(currentId++, imie, nazwisko, dataUrodzenia, dzial, login, haslo);
        database.add(b);
        return b;
    }

    public void update(Brygadzista updated) {
        List<Brygadzista> all = new ArrayList<>(database.getAll());
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getId() == updated.getId()) {
                Brygadzista existing = all.get(i);

                existing.setImie(updated.getImie());
                existing.setNazwisko(updated.getNazwisko());
                existing.setDataUrodzenia(updated.getDataUrodzenia());
                existing.setDzialPracownikow(updated.getDzialPracownikow());
                existing.setLogin(updated.getLogin());
                existing.setPassword(updated.getPassword());
                existing.setZlecenieList(updated.getZlecenieList());


                all.set(i, existing);
                break;
            }
        }
        database.replaceAll(all);
    }

    public void remove(Brygadzista brygadzista) {
        database.remove(brygadzista);
    }

    public void clear() {
        database.clear();
        currentId = 1;
    }
}
