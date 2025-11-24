import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Zlecenie implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private List<Praca> listaPrac;
    private Brygada brygada;
    private Plan plan;
    private LocalDateTime dataUtworzenia;
    private LocalDateTime dataRozpoczecia;
    private LocalDateTime dataZakonczenia;

    public Zlecenie(int id, Brygada brygada, Plan plan, LocalDateTime dataRozpoczecia) {
        this.id = id;
        this.brygada = brygada;
        this.plan = plan;
        this.dataUtworzenia = LocalDateTime.now();
        this.listaPrac = new ArrayList<>();
        this.dataRozpoczecia = dataRozpoczecia;
        this.dataZakonczenia = null;

    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public List<Praca> getListaPrac() {
        return listaPrac;
    }

    public void addPraca(Praca p) {
        if (!listaPrac.contains(p)) {
            listaPrac.add(p);
        }
    }

    public void removePracaById(int pracaId) {
        listaPrac.removeIf(p -> p.getId() == pracaId);
    }

    public Brygada getBrygada() {
        return brygada;
    }

    public void setBrygada(Brygada brygada) {
        this.brygada = brygada;
    }

    public Plan getPlan() {
        return plan;
    }

    public void setPlan(Plan plan) {
        this.plan = plan;
    }

    public LocalDateTime getDataUtworzenia() {
        return dataUtworzenia;
    }

    public LocalDateTime getDataRozpoczecia() {
        return dataRozpoczecia;
    }

    public void setDataRozpoczecia(LocalDateTime dataRozpoczecia) {
        this.dataRozpoczecia = dataRozpoczecia;
    }

    public void setListaPrac(List<Praca> listaPrac) {
        this.listaPrac = listaPrac;
    }

    public LocalDateTime getDataZakonczenia() {
        return dataZakonczenia;
    }

    public void setDataZakonczenia(LocalDateTime dataZakonczenia) {
        this.dataZakonczenia = dataZakonczenia;
        if (this.brygada != null && this.brygada.getBrygadzista() != null) {
            this.brygada.getBrygadzista().getZlecenieList().remove(this);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Zlecenie that = (Zlecenie) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return "Zlecenie #" + id;
    }
}
