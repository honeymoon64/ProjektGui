import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


public class PracownicyDzialuDialog extends JDialog {

    private final PracownikService pracownikService = PracownikService.getInstance();
    private final BrygadzistaService bs = BrygadzistaService.getInstance();
    private final UzytkownikService us = UzytkownikService.getInstance();
    private DefaultTableModel model;

    public PracownicyDzialuDialog(JFrame parent, String nazwaDzialu) {
        super(parent, "Pracownicy działu: " + nazwaDzialu, true);
        setLayout(new BorderLayout());

        String[] kolumny = {"Klasa", "ID", "Imię", "Nazwisko", "Data urodzenia"};
        model = new DefaultTableModel(kolumny, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        JTable tabela = new JTable(model);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JButton zamknij = new JButton("Zamknij");
        zamknij.addActionListener(e -> dispose());
        JPanel btnPanel = new JPanel();
        btnPanel.add(zamknij);
        add(btnPanel, BorderLayout.SOUTH);

        setSize(500, 300);
        setLocationRelativeTo(parent);

        zaladujPracownikow(nazwaDzialu);
    }

    private void zaladujPracownikow(String nazwaDzialu) {
        model.setRowCount(0);

        List<Pracownik> pracownicyWDziale = new ArrayList<>();

        pracownicyWDziale.addAll(
                pracownikService.getAll().stream()
                        .filter(p -> p.getDzialPracownikow() != null)
                        .filter(p -> p.getDzialPracownikow().getNazwa().equals(nazwaDzialu))
                        .toList()
        );


        pracownicyWDziale.addAll(
                bs.getAll().stream()
                        .filter(b -> b.getDzialPracownikow() != null)
                        .filter(b -> b.getDzialPracownikow().getNazwa().equals(nazwaDzialu))
                        .toList()
        );


        pracownicyWDziale.addAll(
                us.getAll().stream()
                        .filter(u -> u.getDzialPracownikow() != null)
                        .filter(u -> u.getDzialPracownikow().getNazwa().equals(nazwaDzialu))
                        .toList()
        );


        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");

        for (Pracownik p : pracownicyWDziale) {
            model.addRow(new Object[]{
                    p.getTypPracownika(),
                    p.getId(),
                    p.getImie(),
                    p.getNazwisko(),
                    p.getDataUrodzenia().format(formatter)
            });
        }
    }
}
