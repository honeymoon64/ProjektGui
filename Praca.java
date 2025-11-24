import java.io.Serializable;

public class Praca implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private Rodzaj rodzajPracy;
    private int czasPracy;
    private String opis;
    private boolean czyZrealizowane;

    public Praca(int id, Rodzaj rodzajPracy, int czasPracy, String opis) {
        this.id = id;
        this.rodzajPracy = rodzajPracy;
        this.czasPracy = czasPracy;
        this.opis = opis;
        this.czyZrealizowane = false;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Rodzaj getRodzajPracy() {
        return rodzajPracy;
    }

    public void setRodzajPracy(Rodzaj rodzajPracy) {
        this.rodzajPracy = rodzajPracy;
    }

    public int getCzasPracy() {
        return czasPracy;
    }

    public void setCzasPracy(int czasPracy) {
        this.czasPracy = czasPracy;
    }

    public String getOpis() {
        return opis;
    }

    public void setOpis(String opis) {
        this.opis = opis;
    }

    public boolean getCzyZrealizowane() {
        return czyZrealizowane;
    }

    public void setCzyZrealizowane(boolean czyZrealizowane) {
        this.czyZrealizowane = czyZrealizowane;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Praca that = (Praca) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return opis;
    }
}
