import javax.swing.*;
import java.awt.*;

public class ChangePasswordDialog extends JDialog {
    private JPasswordField currentPasswordField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;

    private boolean saved = false;
    private final Uzytkownik user;

    public ChangePasswordDialog(Window owner, Uzytkownik user) {
        super(owner, "Zmiana hasła", ModalityType.APPLICATION_MODAL);
        this.user = user;

        setLayout(new BorderLayout());
        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));

        panel.add(new JLabel("Aktualne hasło:"));
        currentPasswordField = new JPasswordField();
        panel.add(currentPasswordField);

        panel.add(new JLabel("Nowe hasło:"));
        newPasswordField = new JPasswordField();
        panel.add(newPasswordField);

        panel.add(new JLabel("Potwierdź nowe hasło:"));
        confirmPasswordField = new JPasswordField();
        panel.add(confirmPasswordField);

        add(panel, BorderLayout.CENTER);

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

    private void onSave() {
        String currentPass = new String(currentPasswordField.getPassword());
        String newPass = new String(newPasswordField.getPassword());
        String confirmPass = new String(confirmPasswordField.getPassword());

        if (currentPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Wszystkie pola muszą być wypełnione", "Błąd", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!newPass.equals(confirmPass)) {
            JOptionPane.showMessageDialog(this, "Nowe hasła nie są zgodne", "Błąd", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!user.getPassword().equals(currentPass)) {
            JOptionPane.showMessageDialog(this, "Aktualne hasło jest niepoprawne", "Błąd", JOptionPane.ERROR_MESSAGE);
            return;
        }

        user.setPassword(newPass);


        if (user instanceof Brygadzista) {
            BrygadzistaService.getInstance().update((Brygadzista) user);
        } else {
            UzytkownikService.getInstance().update(user);
        }

        saved = true;
        JOptionPane.showMessageDialog(this, "Hasło zostało zmienione pomyślnie", "Sukces", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }

    private void onCancel() {
        saved = false;
        dispose();
    }

    public boolean isSaved() {
        return saved;
    }
}
