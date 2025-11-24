import javax.swing.*;
import java.awt.*;
import java.util.List;

public class BrygadaDialog extends JDialog {
    private JTextField nazwaField;
    private JComboBox<Brygadzista> brygadzistaCombo;
    private boolean saved = false;
    private Brygada brygada;
    private final BrygadaService service;
    private final BrygadzistaService bs = BrygadzistaService.getInstance();

    public BrygadaDialog(Window owner, BrygadaService service, Brygada brygada) {
        super(owner, "Formularz Brygady", ModalityType.APPLICATION_MODAL);
        this.service = service;
        this.brygada = brygada;

        initComponents();
        loadData();

        pack();
        setLocationRelativeTo(owner);
    }

    private void initComponents() {
        nazwaField = new JTextField(20);
        List<Brygadzista> brygadzisci = bs.getAll();
        brygadzistaCombo = new JComboBox<>(brygadzisci.toArray(new Brygadzista[0]));

        JButton saveButton = new JButton("Zapisz");
        JButton cancelButton = new JButton("Anuluj");

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Nazwa brygady:"), gbc);

        gbc.gridx = 1;
        panel.add(nazwaField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Brygadzista:"), gbc);

        gbc.gridx = 1;
        panel.add(brygadzistaCombo, gbc);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(buttonPanel, gbc);

        add(panel);

        saveButton.addActionListener(e -> onSave());
        cancelButton.addActionListener(e -> onCancel());
    }

    private void loadData() {
        if (brygada != null) {
            nazwaField.setText(brygada.getNazwa());
            brygadzistaCombo.setSelectedItem(brygada.getBrygadzista());
        }
    }

    private void onSave() {
        String nazwa = nazwaField.getText().trim();
        Brygadzista brygadzista = (Brygadzista) brygadzistaCombo.getSelectedItem();

        if (nazwa.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nazwa brygady nie może być pusta.", "Błąd", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (brygadzista == null) {
            JOptionPane.showMessageDialog(this, "Wybierz brygadzistę.", "Błąd", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (brygada == null) {
            brygada = service.add(nazwa, brygadzista);
            bs.update(brygadzista);
        } else {

            brygada.setNazwa(nazwa);
            brygada.setBrygadzista(brygadzista);
            service.update(brygada);
            bs.update(brygadzista);
        }

        saved = true;
        dispose();
    }

    private void onCancel() {
        saved = false;
        dispose();
    }

    public boolean isSaved() {
        return saved;
    }

    public Brygada getBrygada() {
        return brygada;
    }
}
