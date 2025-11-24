import java.util.*;
import java.util.stream.Collectors;

public class DzialService {
    private static DzialService instance;
    private final Database<DzialPracownikow> database;
    private int currentId = 1;

    private DzialService() {
        this.database = new Database<>(DzialPracownikow.class);
        initializeIdCounter();
    }


    public static synchronized DzialService getInstance() {
        if (instance == null) {
            instance = new DzialService();
        }
        return instance;
    }

    private void initializeIdCounter() {
        List<DzialPracownikow> all = database.getAll();
        for (DzialPracownikow d : all) {
            if (d.getId() >= currentId) {
                currentId = d.getId() + 1;
            }
        }
    }

    public DzialPracownikow add(String nazwa) throws NotUniqueNameException {
        if (isNameTaken(nazwa)) {
            throw new NotUniqueNameException("Nazwa działu musi być unikalna.");
        }
        DzialPracownikow d = new DzialPracownikow(currentId++, nazwa);
        database.add(d);
        return d;
    }

    public void remove(DzialPracownikow dzial) {

        for (Pracownik p : dzial.getPracownik()) {
            p.nullDzial();
        }
        dzial.getPracownik().clear();
        database.remove(dzial);
    }

    public List<DzialPracownikow> getAll() {
        return database.getAll();
    }

    public Optional<DzialPracownikow> findById(int id) {
        return database.getAll().stream().filter(d -> d.getId() == id).findFirst();
    }

    public void update(DzialPracownikow updated) throws NotUniqueNameException {
        if (isNameTaken(updated.getNazwa(), updated.getId())) {
            throw new NotUniqueNameException("Nazwa działu musi być unikalna.");
        }
        List<DzialPracownikow> all = new ArrayList<>(database.getAll());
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

    public boolean isNameTaken(String name) {
        return database.getAll().stream()
                .map(DzialPracownikow::getNazwa)
                .collect(Collectors.toSet())
                .contains(name);
    }

    public boolean isNameTaken(String name, int excludeId) {
        return database.getAll().stream()
                .anyMatch(d -> d.getId() != excludeId && d.getNazwa().equalsIgnoreCase(name));
    }
}
