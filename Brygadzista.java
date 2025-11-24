import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Brygadzista extends Uzytkownik implements Serializable {
    private static final long serialVersionUID = 1L;
    private List<String> brygadaList = new ArrayList<>();
    private List<Zlecenie> zlecenieList = new ArrayList<>();

    public Brygadzista(int id, String imie, String nazwisko, LocalDate dataUrodzenia, DzialPracownikow dzialPracownikow, String login, String password) {
        super(id, imie, nazwisko, dataUrodzenia, dzialPracownikow, login, password);
    }

    public List<String> getBrygadaList() {
        return brygadaList;
    }

    public void addBrygada(String brygada) {
        if (!brygadaList.contains(brygada)) {
            brygadaList.add(brygada);
        }
    }

    public List<Zlecenie> getZlecenieList() {
        return zlecenieList;
    }

    public void setZlecenieList(List<Zlecenie> zlecenieList) {
        this.zlecenieList = zlecenieList;
    }

    public void addZlecenie(Zlecenie zlecenie) {
        zlecenieList.add(zlecenie);
    }

    public String getTypPracownika() {
        return "Brygadzista";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Brygadzista that = (Brygadzista) o;
        return getId() == that.getId();
    }


}
