import javax.swing.*;
import java.awt.*;
import java.util.List;

public class HistoriaBrygadDialog extends JDialog {

    private final Brygadzista brygadzista;

    public HistoriaBrygadDialog(Window owner, Brygadzista brygadzista) {
        super(owner, "Historia brygad brygadzisty: " + brygadzista.getImie() + " " + brygadzista.getNazwisko(),
                ModalityType.APPLICATION_MODAL);

        this.brygadzista = brygadzista;

        setLayout(new BorderLayout(10, 10));

        initComponents();

        pack();
        setLocationRelativeTo(owner);
    }

    private void initComponents() {

        DefaultListModel<String> model = new DefaultListModel<>();
        List<String> historia = brygadzista.getBrygadaList();

        if (historia.isEmpty()) {
            model.addElement("Brak historii brygad.");
        } else {
            for (String nazwaBrygady : historia) {
                model.addElement(nazwaBrygady);
            }
        }

        JList<String> listaBrygad = new JList<>(model);
        listaBrygad.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(listaBrygad);
        scrollPane.setPreferredSize(new Dimension(300, 200));

        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton btnZamknij = new JButton("Zamknij");
        btnZamknij.addActionListener(e -> dispose());
        buttonPanel.add(btnZamknij);

        add(buttonPanel, BorderLayout.SOUTH);
    }
}
