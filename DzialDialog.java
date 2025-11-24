import javax.swing.*;
import java.awt.*;

public class DzialDialog extends JDialog {
    private JTextField nazwaField;
    private JButton saveButton;
    private JButton cancelButton;

    private DzialPracownikow dzial;
    private boolean saved = false;
    private final DzialService service;

    public DzialDialog(Frame parent, DzialService service, DzialPracownikow dzial) {
        super(parent, true);
        this.service = service;
        this.dzial = dzial;

        setTitle(dzial == null ? "Dodaj Dział Pracowników" : "Edytuj Dział Pracowników");
        initComponents();
        pack();
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        JLabel nazwaLabel = new JLabel("Nazwa działu:");
        nazwaField = new JTextField(20);

        if (dzial != null) {
            nazwaField.setText(dzial.getNazwa());
        }

        saveButton = new JButton("Zapisz");
        cancelButton = new JButton("Anuluj");

        saveButton.addActionListener(e -> onSave());
        cancelButton.addActionListener(e -> onCancel());

        JPanel inputPanel = new JPanel(new GridLayout(1, 2, 5, 5));
        inputPanel.add(nazwaLabel);
        inputPanel.add(nazwaField);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        setLayout(new BorderLayout(10, 10));
        add(inputPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void onSave() {
        String nazwa = nazwaField.getText().trim();

        if (nazwa.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nazwa działu nie może być pusta", "Błąd", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            if (dzial == null) {

                dzial = service.add(nazwa);
            } else {
                if (service.isNameTaken(nazwa, dzial.getId())) {
                    throw new NotUniqueNameException("Nazwa działu musi być unikalna.");
                }

                if (!dzial.getNazwa().equals(nazwa)) {
                    dzial.setNazwa(nazwa);
                    service.update(dzial);
                }
            }
            saved = true;
            dispose();
        } catch (NotUniqueNameException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Błąd unikalności", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onCancel() {
        saved = false;
        dispose();
    }

    public boolean isSaved() {
        return saved;
    }

    public DzialPracownikow getDzial() {
        return dzial;
    }
}
