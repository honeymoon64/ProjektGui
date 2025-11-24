import java.io.*;
import java.util.*;

public class Database<T extends Serializable> {
    private List<T> data = new ArrayList<>();
    private final String fileName;
    private final Class<T> type;

    public Database(Class<T> type) {
        this.type = type;
        this.fileName = type.getSimpleName() + ".bin";
        load();
    }

    public void add(T obj) {
        data.add(obj);
        save();
    }

    public void remove(T obj) {
        data.remove(obj);
        save();
    }

    public List<T> getAll() {
        return Collections.unmodifiableList(data);
    }

    public void replaceAll(List<T> newData) {
        data = new ArrayList<>(newData);
        save();
    }

    public void clear() {
        data.clear();
        save();
    }

    private void save() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileName))) {
            oos.writeObject(data);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    private void load() {
        File file = new File(fileName);
        if (!file.exists()) return;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = ois.readObject();
            if (obj instanceof List<?>) {
                data = (List<T>) obj;
            }
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
}
