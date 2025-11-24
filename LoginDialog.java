import javax.swing.*;
import java.awt.*;
import java.util.List;

public class LoginDialog extends JDialog {

    private boolean succeeded;
    private JTextField tfLogin;
    private JPasswordField pfPassword;

    private Uzytkownik loggedUser;
    private boolean isAdmin = false;

    public LoginDialog(Frame parent) {
        super(parent, "Logowanie", true);

        JPanel panel = new JPanel(new GridLayout(3, 2));
        panel.add(new JLabel("Login:"));
        tfLogin = new JTextField(20);
        panel.add(tfLogin);

        panel.add(new JLabel("Hasło:"));
        pfPassword = new JPasswordField(20);
        panel.add(pfPassword);

        JButton btnLogin = new JButton("Zaloguj");
        JButton btnCancel = new JButton("Anuluj");

        btnLogin.addActionListener(e -> {
            if (authenticate(getLogin(), getPassword())) {
                succeeded = true;
                dispose();
            } else {
                JOptionPane.showMessageDialog(LoginDialog.this,
                        "Nieprawidłowy login lub hasło",
                        "Błąd",
                        JOptionPane.ERROR_MESSAGE);
                tfLogin.setText("");
                pfPassword.setText("");
                succeeded = false;
            }
        });

        btnCancel.addActionListener(e -> {
            succeeded = false;
            dispose();
        });

        JPanel buttons = new JPanel();
        buttons.add(btnLogin);
        buttons.add(btnCancel);

        getContentPane().add(panel, BorderLayout.CENTER);
        getContentPane().add(buttons, BorderLayout.PAGE_END);
        pack();
        setResizable(false);
        setLocationRelativeTo(parent);
    }

    public String getLogin() {
        return tfLogin.getText().trim();
    }

    public String getPassword() {
        return new String(pfPassword.getPassword());
    }

    public boolean isSucceeded() {
        return succeeded;
    }

    public boolean isAdmin() {
        return isAdmin;
    }


    private boolean authenticate(String login, String password) {
        if ("admin".equals(login) && "admin".equals(password)) {
            isAdmin = true;
            loggedUser = null;
            return true;
        }
        UzytkownikService us = UzytkownikService.getInstance();
        List<Uzytkownik> uzList = us.getAll();
        for (Uzytkownik u : uzList) {
            if (login.equals(u.getLogin()) && password.equals(u.getPassword())) {
                loggedUser = u;
                return true;
            }
        }
        BrygadzistaService bs = BrygadzistaService.getInstance();
        List<Brygadzista> brList = bs.getAll();
        for (Brygadzista b : brList) {
            if (login.equals(b.getLogin()) && password.equals(b.getPassword())) {
                loggedUser = b;
                return true;
            }
        }

        return false;
    }

    public Uzytkownik getLoggedUser() {
        return this.loggedUser;
    }
}
