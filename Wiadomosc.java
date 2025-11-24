import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Wiadomosc implements Serializable {
    private static final long serialVersionUID = 1L;
    private String autor;
    private String tresc;
    private LocalDateTime data;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public Wiadomosc(String autor, String tresc) {
        this.autor = autor;
        this.tresc = tresc;
        this.data = LocalDateTime.now();
    }

    public String getAutor() {
        return autor;
    }

    public String getTresc() {
        return tresc;
    }

    public LocalDateTime getData() {
        return data;
    }

    @Override
    public String toString() {
        return "[" + data.format(FORMATTER) + "] " + autor + ": " + tresc;
    }
}
