import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class BrygadzistaZleceniaDialog extends JDialog {
    private JTable tabela;
    private DefaultTableModel model;
    private Brygadzista brygadzista;


    private final ZlecenieService zlecenieService = ZlecenieService.getInstance();


    public BrygadzistaZleceniaDialog(Window owner, Brygadzista brygadzista) {
        super(owner, "Lista niezakończonych zleceń", ModalityType.APPLICATION_MODAL);
        this.brygadzista = brygadzista;

        setLayout(new BorderLayout());

        String[] kolumny = {"ID", "Data realizacji", "Data rozpoczęcia", "Plan"};
        model = new DefaultTableModel(kolumny, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabela = new JTable(model);
        JScrollPane scroll = new JScrollPane(tabela);
        add(scroll, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton btnClose = new JButton("Zamknij");
        btnClose.addActionListener(e -> dispose());
        buttonPanel.add(btnClose);
        add(buttonPanel, BorderLayout.SOUTH);

        zaladujZlecenia();

        setSize(600, 400);
        setLocationRelativeTo(owner);
        setModalityType(ModalityType.MODELESS);
    }

    private void zaladujZlecenia() {
        model.setRowCount(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");


        List<Zlecenie> wszystkieZlecenia = zlecenieService.getAll();

        List<Zlecenie> niezakonczone = wszystkieZlecenia.stream()
                .filter(z -> z.getDataZakonczenia() == null)
                .filter(z -> z.getBrygada() != null
                        && z.getBrygada().getBrygadzista() != null
                        && z.getBrygada().getBrygadzista().getId() == brygadzista.getId())
                .toList();


        for (Zlecenie z : niezakonczone) {
            model.addRow(new Object[]{
                    z.getId(),
                    z.getDataUtworzenia().format(formatter),
                    z.getDataRozpoczecia() != null ? z.getDataRozpoczecia().format(formatter) : "Nie rozpoczęte",
                    z.getPlan() != null ? z.getPlan().toString() : "Brak planu"
            });
        }
    }

}
