import java.awt.*;
import java.awt.event.ActionEvent;

public class LoginManager {
    private MainFrame frame;

    public LoginManager(MainFrame frame) {
        this.frame = frame;
    }

    public void start() {
        LoginDialog dialog = new LoginDialog(frame);
        dialog.setVisible(true);

        if (dialog.isSucceeded()) {


            if (dialog.isAdmin()) {
                MainFrame.setAdmin(true);
                MainFrame.setUzytkownik(null);
            } else {
                MainFrame.setAdmin(false);
                MainFrame.setUzytkownik(dialog.getLoggedUser());
                if (dialog.getLoggedUser() instanceof Brygadzista brygadzista) {
                    BrygadzistaZleceniaDialog dialogZlecen = new BrygadzistaZleceniaDialog(frame, brygadzista);
                    dialogZlecen.setModalityType(Dialog.ModalityType.MODELESS);
                    dialogZlecen.setVisible(true);
                }
            }

            resetFrameUI();

            frame.setVisible(true);
        } else {

            System.exit(0);
        }
    }

    private void resetFrameUI() {

        if (MainFrame.isAdmin()) {
            frame.getTopPanel().setWelcomeText("Admin");


            LeftPanelHandler handler = new LeftPanelHandler(frame.getMainPanel(), frame.getTopPanel(), frame);
            handler.handle(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "Dział Pracowników"));
            frame.getMainPanel().setTable("Dział Pracowników");

        } else {
            Uzytkownik user = MainFrame.getUzytkownik();
            LeftPanelHandler handler = new LeftPanelHandler(frame.getMainPanel(), frame.getTopPanel(), frame);
            if (user instanceof Brygadzista) {
                frame.getMainPanel().setTable("Brygadzista");
                handler.handle(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "Brygadzista"));
            } else {
                frame.getMainPanel().setTable("Użytkownik");
                handler.handle(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "Użytkownik"));
            }

            if (user != null) {
                frame.getTopPanel().setWelcomeText(user.getInicjal());
            } else {
                frame.getTopPanel().setWelcomeText("");
            }
        }
    }

}
