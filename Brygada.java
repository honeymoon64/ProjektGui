import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Brygada implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String nazwa;
    private Brygadzista brygadzista;
    private List<Pracownik> listaPracownik;


    public Brygada(int id, String nazwa, Brygadzista brygadzista) {
        this.id = id;
        this.nazwa = nazwa;
        this.brygadzista = brygadzista;
        this.listaPracownik = new ArrayList<>();
        if (brygadzista != null) {
            this.brygadzista.addBrygada(nazwa);
        }
    }

    public int getId() {
        return id;
    }

    public String getNazwa() {
        return nazwa;
    }

    public void setNazwa(String nazwa) {
        this.nazwa = nazwa;
    }

    public Brygadzista getBrygadzista() {
        return brygadzista;
    }

    public void setBrygadzista(Brygadzista brygadzista) {
        this.brygadzista = brygadzista;
        if (brygadzista != null) {
            brygadzista.addBrygada(nazwa);
        }
    }

    public List<Pracownik> getListaPracownik() {
        return listaPracownik;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Brygada that = (Brygada) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }


    @Override
    public String toString() {
        return nazwa;
    }
}
