import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class MainFrame extends JFrame {
    private static boolean isAdmin = false;
    private LeftPanel leftPanel;
    private TopPanel topPanel;
    private MainPanel mainPanel;
    private static Uzytkownik uzytkownik;

    public MainFrame() {

        setTitle("s33785");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLayout(new BorderLayout());
        topPanel = new TopPanel();
        mainPanel = new MainPanel();

        LeftPanelHandler handler = new LeftPanelHandler(mainPanel, topPanel, this);
        leftPanel = new LeftPanel(handler::handle);


        add(leftPanel, BorderLayout.WEST);
        add(topPanel, BorderLayout.NORTH);

        add(mainPanel, BorderLayout.CENTER);
        topPanel.setStatusText("Dział Pracowników");
        mainPanel.setTable("Dział Pracowników");

        setLocationRelativeTo(null);
        handler.handle(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "Dział Pracowników"));
        DzialService ds=DzialService.getInstance();
        DzialHandler dzialHandler = new DzialHandler(this, mainPanel, ds);
        topPanel.addExtraButton("<html><div style='text-align: center;'>Pracownicy<br>Działu</div></html>", event -> dzialHandler.onExtra());
    }

    public static Uzytkownik getUzytkownik() {
        return uzytkownik;
    }

    public static void setUzytkownik(Uzytkownik u) {
        uzytkownik = u;
    }

    public static void setAdmin(boolean admin) {
        isAdmin = admin;
    }

    public static boolean isAdmin() {
        return isAdmin;
    }

    public TopPanel getTopPanel() {
        return topPanel;
    }

    public MainPanel getMainPanel() {
        return mainPanel;
    }
}
