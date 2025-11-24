import java.io.Serializable;
import java.time.LocalDate;

public class Pracownik implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String imie;
    private String nazwisko;
    private LocalDate dataUrodzenia;
    private DzialPracownikow dzialPracownikow;

    public Pracownik(int id, String imie, String nazwisko, LocalDate dataUrodzenia, DzialPracownikow dzialPracownikow) {
        this.id = id;
        this.imie = imie;
        this.nazwisko = nazwisko;
        this.dataUrodzenia = dataUrodzenia;
        this.dzialPracownikow = dzialPracownikow;

        if (this.dzialPracownikow != null) {
            dzialPracownikow.getPracownik().add(this);
        }
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getImie() {
        return imie;
    }

    public void setImie(String imie) {
        this.imie = imie;
    }

    public String getNazwisko() {
        return nazwisko;
    }

    public void setNazwisko(String nazwisko) {
        this.nazwisko = nazwisko;
    }

    public LocalDate getDataUrodzenia() {
        return dataUrodzenia;
    }

    public void setDataUrodzenia(LocalDate dataUrodzenia) {
        this.dataUrodzenia = dataUrodzenia;
    }

    public DzialPracownikow getDzialPracownikow() {
        return dzialPracownikow;
    }

    public void setDzialPracownikow(DzialPracownikow dzialPracownikow) {
        this.dzialPracownikow = dzialPracownikow;
    }

    public void nullDzial() {
        this.dzialPracownikow = null;
    }

    public String getTypPracownika() {
        return "Pracownik";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Pracownik that = (Pracownik) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    public String toString() {
        return this.imie + " " + this.nazwisko;
    }
}
