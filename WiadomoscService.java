import java.util.List;

public class WiadomoscService {
    private static WiadomoscService instance;

    private final Database<Wiadomosc> database;

    private WiadomoscService() {
        this.database = new Database<>(Wiadomosc.class);
    }

    public static synchronized WiadomoscService getInstance() {
        if (instance == null) {
            instance = new WiadomoscService();
        }
        return instance;
    }

    public void add(String autor, String tresc) {
        Wiadomosc w = new Wiadomosc(autor, tresc);
        database.add(w);
    }

    public List<Wiadomosc> getAll() {
        return database.getAll();
    }

    public void clear() {
        database.clear();
    }
}
