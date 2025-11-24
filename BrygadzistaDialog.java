import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;

public class BrygadzistaDialog extends JDialog {
    private JTextField imieField;
    private JTextField nazwiskoField;
    private JComboBox<Integer> comboDzien;
    private JComboBox<String> comboMiesiac;
    private JComboBox<Integer> comboRok;
    private JComboBox<DzialPracownikow> dzialComboBox;
    private JTextField loginField;
    private JPasswordField passwordField;

    private boolean saved = false;
    private Brygadzista brygadzista;
    private final BrygadzistaService service;

    public BrygadzistaDialog(Window owner, BrygadzistaService service, Brygadzista brygadzista) {
        super(owner, "Formularz Brygadzisty", ModalityType.APPLICATION_MODAL);
        this.service = service;
        this.brygadzista = brygadzista;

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

        panel.add(new JLabel("Login:"));
        loginField = new JTextField();
        panel.add(loginField);

        panel.add(new JLabel("Hasło:"));
        passwordField = new JPasswordField();
        panel.add(passwordField);

        add(panel, BorderLayout.CENTER);


        if (brygadzista != null) {
            imieField.setText(brygadzista.getImie());
            nazwiskoField.setText(brygadzista.getNazwisko());

            if (brygadzista.getDataUrodzenia() != null) {
                LocalDate data = brygadzista.getDataUrodzenia();
                comboRok.setSelectedItem(data.getYear());
                comboMiesiac.setSelectedIndex(data.getMonthValue() - 1);
                updateDays();
                comboDzien.setSelectedItem(data.getDayOfMonth());
            } else {
                updateDays();
            }

            dzialComboBox.setSelectedItem(brygadzista.getDzialPracownikow());
            loginField.setText(brygadzista.getLogin());
            passwordField.setText("");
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
        for (int i = 1; i <= daysInMonth; i++) {
            comboDzien.addItem(i);
        }
    }

    private void onSave() {
        String imie = imieField.getText().trim();
        String nazwisko = nazwiskoField.getText().trim();
        String login = loginField.getText().trim();
        String password = new String(passwordField.getPassword());
        DzialPracownikow dzial = (DzialPracownikow) dzialComboBox.getSelectedItem();

        if (imie.isEmpty() || nazwisko.isEmpty() || login.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Imię, nazwisko i login są wymagane", "Błąd", JOptionPane.ERROR_MESSAGE);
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

        if (brygadzista == null) {
            if (password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Hasło jest wymagane dla nowego brygadzisty", "Błąd", JOptionPane.ERROR_MESSAGE);
                return;
            }

            brygadzista = service.add(imie, nazwisko, data, dzial, login, password);
        } else {
            brygadzista.setImie(imie);
            brygadzista.setNazwisko(nazwisko);
            brygadzista.setDataUrodzenia(data);


            if (brygadzista.getDzialPracownikow() != null && brygadzista.getDzialPracownikow() != dzial) {
                brygadzista.getDzialPracownikow().getPracownik().remove(brygadzista);
            }
            brygadzista.setDzialPracownikow(dzial);
            if (dzial != null && !dzial.getPracownik().contains(brygadzista)) {
                dzial.getPracownik().add(brygadzista);
            }

            brygadzista.setLogin(login);

            if (!password.isEmpty()) {
                brygadzista.setPassword(password);
            }

            service.update(brygadzista);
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

    public Brygadzista getBrygadzista() {
        return brygadzista;
    }


}
