import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;

public class ChatDialog extends JFrame {

    private final DefaultListModel<String> model = new DefaultListModel<>();
    private final JList<String> listaWiadomosci = new JList<>(model);
    private final JTextField poleTekstowe = new JTextField();
    private final JButton przyciskWyslij = new JButton("Wyślij");

    private final WiadomoscService wiadomoscService = WiadomoscService.getInstance();

    public ChatDialog(String loginUzytkownika) {
        setTitle("Czat Firmowy");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        List<Wiadomosc> wiadomosci = wiadomoscService.getAll();
        for (Wiadomosc w : wiadomosci) {
            model.addElement(w.toString());
        }

        listaWiadomosci.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(listaWiadomosci);

        JPanel panelDol = new JPanel(new BorderLayout(5, 5));
        panelDol.add(poleTekstowe, BorderLayout.CENTER);
        panelDol.add(przyciskWyslij, BorderLayout.EAST);

        ActionListener wyslijListener = e -> {
            String tekst = poleTekstowe.getText().trim();
            if (!tekst.isEmpty()) {
                Wiadomosc nowa = new Wiadomosc(loginUzytkownika, tekst);
                wiadomoscService.add(loginUzytkownika, tekst);
                model.addElement(nowa.toString());
                poleTekstowe.setText("");
                listaWiadomosci.ensureIndexIsVisible(model.getSize() - 1);
            }
        };

        przyciskWyslij.addActionListener(wyslijListener);

        poleTekstowe.addActionListener(wyslijListener);

        getContentPane().setLayout(new BorderLayout(10, 10));
        getContentPane().add(scrollPane, BorderLayout.CENTER);
        getContentPane().add(panelDol, BorderLayout.SOUTH);
        if (!model.isEmpty()) {
            SwingUtilities.invokeLater(() -> listaWiadomosci.ensureIndexIsVisible(model.getSize() - 1));
        }
    }
}
