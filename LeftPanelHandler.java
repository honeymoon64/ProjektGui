import javax.swing.*;
import java.awt.event.ActionEvent;

public class LeftPanelHandler {
    private final MainPanel mainPanel;
    private final TopPanel topPanel;
    private final JFrame frame;

    public LeftPanelHandler(MainPanel mainPanel, TopPanel topPanel, JFrame frame) {
        this.mainPanel = mainPanel;
        this.topPanel = topPanel;
        this.frame = frame;
    }

    public void handle(ActionEvent e) {
        topPanel.clearExtraButtons();
        String command = e.getActionCommand();
        switch (command) {
            case "Chat" -> {
                DzialService ds = DzialService.getInstance();
                DzialHandler dzialHandler = new DzialHandler(frame, mainPanel, ds);
                ChatDialog chatDialog;
                if (MainFrame.isAdmin()) chatDialog = new ChatDialog("admin");
                else chatDialog = new ChatDialog(MainFrame.getUzytkownik().getLogin());
                chatDialog.setVisible(true);
                topPanel.addExtraButton("<html><div style='text-align: center;'>Pracownicy<br>Działu</div></html>", event -> dzialHandler.onExtra());

            }
            case "Brygada" -> {
                BrygadaService bss = BrygadaService.getInstance();
                topPanel.setStatusText("BRYGADA");
                mainPanel.setTable("Brygada");
                BrygadaHandler brygadaHandler = new BrygadaHandler(frame, mainPanel, bss);
                topPanel.setHandler(brygadaHandler);
                topPanel.addExtraButton("<html><div style='text-align: center;'>Pracownicy<br>Brygady</div></html>", event -> brygadaHandler.onExtra());
            }
            case "Brygadzista" -> {
                BrygadzistaService bs = BrygadzistaService.getInstance();
                topPanel.setStatusText("BRYGADZISTA");
                mainPanel.setTable("Brygadzista");
                BrygadzistaHandler brygadzistaHandler = new BrygadzistaHandler(frame, mainPanel, bs);
                topPanel.setHandler(brygadzistaHandler);
                topPanel.addExtraButton("Historia Brygad", event -> brygadzistaHandler.onExtra("Brygady"));
                if (!(MainFrame.isAdmin()) && (MainFrame.getUzytkownik() instanceof Brygadzista)) {
                    topPanel.addExtraButton("Zmień hasło", event -> brygadzistaHandler.onExtra("Zmień hasło"));
                    topPanel.addExtraButton("Zlecenia", event -> brygadzistaHandler.onExtra("Zlecenia"));
                }
            }
            case "Dział Pracowników" -> {
                DzialService ds = DzialService.getInstance();
                topPanel.setStatusText("DZIAŁ PRACOWNIKÓW");
                mainPanel.setTable("Dział Pracowników");
                DzialHandler dzialHandler = new DzialHandler(frame, mainPanel, ds);
                topPanel.setHandler(dzialHandler);
                topPanel.addExtraButton("<html><div style='text-align: center;'>Pracownicy<br>Działu</div></html>", event -> dzialHandler.onExtra());
            }
            case "Praca" -> {
                PracaService pss = PracaService.getInstance();
                topPanel.setStatusText("PRACA");
                mainPanel.setTable("Praca");
                topPanel.setHandler(new PracaHandler(frame, mainPanel, pss));
            }
            case "Pracownik" -> {
                PracownikService pracownikService = PracownikService.getInstance();
                topPanel.setStatusText("PRACOWNIK");
                mainPanel.setTable("Pracownik");
                topPanel.setHandler(new PracownikHandler(frame, mainPanel, pracownikService));
            }
            case "Użytkownik" -> {
                UzytkownikService us = UzytkownikService.getInstance();
                topPanel.setStatusText("UŻYTKOWNIK");
                mainPanel.setTable("Użytkownik");
                UzytkownikHandler uzytkownikHandler = new UzytkownikHandler(frame, mainPanel, us);
                topPanel.setHandler(uzytkownikHandler);
                if (!(MainFrame.isAdmin()) && !(MainFrame.getUzytkownik() instanceof Brygadzista))
                    topPanel.addExtraButton("Zmień hasło", event -> uzytkownikHandler.onExtra("Zmień hasło"));
            }
            case "Zlecenie" -> {
                ZlecenieService zs = ZlecenieService.getInstance();
                topPanel.setStatusText("ZLECENIE");
                mainPanel.setTable("Zlecenie");
                ZlecenieHandler zlecenieHandler = new ZlecenieHandler(frame, mainPanel, zs);
                topPanel.setHandler(zlecenieHandler);

                topPanel.addExtraButton("Prace", event -> zlecenieHandler.onExtra("Pokaż Prace"));
                topPanel.addExtraButton("<html><div style='text-align: center;'>Zakończ<br>Zlecenie</div></html>", event -> zlecenieHandler.onExtra("Zakończ Zlecenie"));
                topPanel.addExtraButton("<html><div style='text-align: center;'>Rozpocznij<br>Zlecenie</div></html>", event -> zlecenieHandler.onExtra("Rozpocznij Zlecenie"));

            }
            case "Wyloguj" -> {
                frame.setVisible(false);
                LoginManager loginManager = new LoginManager((MainFrame) frame);
                loginManager.start();
            }
        }
    }
}
