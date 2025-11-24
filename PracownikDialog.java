import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;

public class PracownikDialog extends JDialog {
    private JTextField imieField;
    private JTextField nazwiskoField;
    private JComboBox<Integer> comboDzien;
    private JComboBox<String> comboMiesiac;
    private JComboBox<Integer> comboRok;
    private JComboBox<DzialPracownikow> dzialComboBox;

    private boolean saved = false;
    private Pracownik pracownik;
    private final PracownikService service;

    public PracownikDialog(Window owner, PracownikService service, Pracownik pracownik) {
        super(owner, "Formularz Pracownika", ModalityType.APPLICATION_MODAL);
        this.service = service;
        this.pracownik = pracownik;

        setLayout(new BorderLayout());
        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));

        panel.add(new JLabel("Imię:"));
        imieField = new JTextField();
        panel.add(imieField);

        panel.add(new JLabel("Nazwisko:"));
        nazwiskoField = new JTextField();
        panel.add(nazwiskoField);

        panel.add(new JLabel("Data urodzenia:"));
        JPanel dataPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        comboDzien = new JComboBox<>();
        comboMiesiac = new JComboBox<>(new String[]{
                "Styczeń", "Luty", "Marzec", "Kwiecień", "Maj", "Czerwiec",
                "Lipiec", "Sierpień", "Wrzesień", "Październik", "Listopad", "Grudzień"
        });
        comboRok = new JComboBox<>();
        for (int y = 1950; y <= 2025; y++) comboRok.addItem(y);
        comboMiesiac.addActionListener(e -> updateDays());
        comboRok.addActionListener(e -> updateDays());
        dataPanel.add(comboDzien);
        dataPanel.add(comboMiesiac);
        dataPanel.add(comboRok);
        panel.add(dataPanel);

        panel.add(new JLabel("Dział:"));
        dzialComboBox = new JComboBox<>();
        DzialService ds = DzialService.getInstance();
        for (DzialPracownikow d : ds.getAll()) {
            dzialComboBox.addItem(d);
        }
        panel.add(dzialComboBox);

        add(panel, BorderLayout.CENTER);


        if (pracownik != null) {
            imieField.setText(pracownik.getImie());
            nazwiskoField.setText(pracownik.getNazwisko());
            if (pracownik.getDataUrodzenia() != null) {
                LocalDate data = pracownik.getDataUrodzenia();
                comboRok.setSelectedItem(data.getYear());
                comboMiesiac.setSelectedIndex(data.getMonthValue() - 1);
                updateDays();
                comboDzien.setSelectedItem(data.getDayOfMonth());
            } else {
                updateDays();
            }
            dzialComboBox.setSelectedItem(pracownik.getDzialPracownikow());
        } else {
            updateDays();
        }

        JPanel buttonPanel = new JPanel();
        JButton btnSave = new JButton("Zapisz");
        JButton btnCancel = new JButton("Anuluj");
        btnSave.addActionListener(e -> onSave());
        btnCancel.addActionListener(e -> onCancel());
        buttonPanel.add(btnSave);
        buttonPanel.add(btnCancel);
        add(buttonPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(owner);
    }

    private void updateDays() {
        Integer year = (Integer) comboRok.getSelectedItem();
        int month = comboMiesiac.getSelectedIndex() + 1;
        if (year == null) return;
        comboDzien.removeAllItems();
        int daysInMonth = YearMonth.of(year, month).lengthOfMonth();
        for (int i = 1; i <= daysInMonth; i++) comboDzien.addItem(i);
    }

    private void onSave() {
        String imie = imieField.getText().trim();
        String nazwisko = nazwiskoField.getText().trim();
        DzialPracownikow dzial = (DzialPracownikow) dzialComboBox.getSelectedItem();

        if (imie.isEmpty() || nazwisko.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Imię i nazwisko są wymagane", "Błąd", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Integer dzien = (Integer) comboDzien.getSelectedItem();
        Integer rok = (Integer) comboRok.getSelectedItem();
        int miesiac = comboMiesiac.getSelectedIndex() + 1;

        LocalDate data;
        try {
            if (dzien == null || rok == null) throw new IllegalArgumentException("Brak daty");
            data = LocalDate.of(rok, miesiac, dzien);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Niepoprawna data!", "Błąd", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (pracownik == null) {

            pracownik = service.add(imie, nazwisko, data, dzial);
        } else {

            pracownik.setImie(imie);
            pracownik.setNazwisko(nazwisko);
            pracownik.setDataUrodzenia(data);


            if (pracownik.getDzialPracownikow() != null && pracownik.getDzialPracownikow() != dzial) {
                pracownik.getDzialPracownikow().getPracownik().remove(pracownik);
            }
            pracownik.setDzialPracownikow(dzial);
            if (dzial != null && !dzial.getPracownik().contains(pracownik)) {
                dzial.getPracownik().add(pracownik);
            }


            service.update(pracownik);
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

    public Pracownik getPracownik() {
        return pracownik;
    }
}
