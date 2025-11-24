import javax.swing.*;

public class s33785 {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(false);
            new LoginManager(frame).start();
        });
    }
}
