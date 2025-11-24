import java.io.Serializable;
import java.time.LocalDate;

public class Uzytkownik extends Pracownik implements Serializable {
    private static final long serialVersionUID = 1L;
    private String login;
    private String password;
    private String inicjal;

    public Uzytkownik(int id, String imie, String nazwisko, LocalDate dataUrodzenia, DzialPracownikow dzialPracownikow, String login, String password) {
        super(id, imie, nazwisko, dataUrodzenia, dzialPracownikow);
        this.login = login;
        this.password = password;
        this.inicjal = createInicjal(imie, nazwisko);
    }

    private String createInicjal(String imie, String nazwisko) {
        if (imie == null || imie.isEmpty() || nazwisko == null || nazwisko.isEmpty()) {
            return "brak";
        }
        return (imie.charAt(0) + "" + nazwisko.charAt(0)).toUpperCase();
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getInicjal() {
        return inicjal;
    }

    @Override
    public void setImie(String imie) {
        super.setImie(imie);
        this.inicjal = createInicjal(imie, getNazwisko());
    }

    @Override
    public void setNazwisko(String nazwisko) {
        super.setNazwisko(nazwisko);
        this.inicjal = createInicjal(getImie(), nazwisko);
    }

    public String getTypPracownika() {
        return "Użytkownik";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Uzytkownik that = (Uzytkownik) o;
        return getId() == that.getId();
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(getId());
    }
}
