import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class DzialPracownikow implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String nazwa;
    private final List<Pracownik> pracownicy = new ArrayList<>();

    public DzialPracownikow(int id, String nazwa) {
        this.id = id;
        this.nazwa = nazwa;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNazwa() {
        return nazwa;
    }

    public void setNazwa(String nazwa) {
        this.nazwa = nazwa;
    }

    public List<Pracownik> getPracownik() {
        return pracownicy;
    }

    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DzialPracownikow that = (DzialPracownikow) o;
        return this.id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nazwa;
    }
}
