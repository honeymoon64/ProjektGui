import javax.swing.*;
import java.awt.*;

public class PracaDialog extends JDialog {
    private JComboBox<Rodzaj> rodzajCombo;
    private JTextField liczbaField;
    private JTextField opisField;

    private JButton saveButton;
    private JButton cancelButton;

    private Praca praca;
    private boolean saved = false;

    private final PracaService service;

    public PracaDialog(Window owner, PracaService service, Praca praca) {
        super(owner, "Formularz Pracy", ModalityType.APPLICATION_MODAL);
        this.service = service;
        this.praca = praca;

        initComponents();
        loadData();

        pack();
        setLocationRelativeTo(owner);
    }

    private void initComponents() {
        rodzajCombo = new JComboBox<>(Rodzaj.values());
        liczbaField = new JTextField(10);
        opisField = new JTextField(20);


        saveButton = new JButton("Zapisz");
        cancelButton = new JButton("Anuluj");

        saveButton.addActionListener(e -> onSave());
        cancelButton.addActionListener(e -> onCancel());

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Rodzaj pracy:"), gbc);
        gbc.gridx = 1;
        panel.add(rodzajCombo, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Czas pracy (min):"), gbc);
        gbc.gridx = 1;
        panel.add(liczbaField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Opis:"), gbc);
        gbc.gridx = 1;
        panel.add(opisField, gbc);


        JPanel buttonPanel = new JPanel();
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(buttonPanel, gbc);

        add(panel);
    }

    private void loadData() {
        if (praca != null) {
            rodzajCombo.setSelectedItem(praca.getRodzajPracy());
            liczbaField.setText(String.valueOf(praca.getCzasPracy()));
            opisField.setText(praca.getOpis());

        }
    }

    private void onSave() {
        Rodzaj rodzaj = (Rodzaj) rodzajCombo.getSelectedItem();
        String liczbaText = liczbaField.getText().trim();
        String opis = opisField.getText().trim();


        if (opis.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Opis nie może być pusty.", "Błąd", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int liczba;
        try {
            liczba = Integer.parseInt(liczbaText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Czas pracy musi być poprawną liczbą całkowitą.", "Błąd", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (praca == null) {

            praca = service.add(rodzaj, liczba, opis);

            service.update(praca);
        } else {

            praca.setRodzajPracy(rodzaj);
            praca.setCzasPracy(liczba);
            praca.setOpis(opis);

            service.update(praca);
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

    public Praca getPraca() {
        return praca;
    }
}
