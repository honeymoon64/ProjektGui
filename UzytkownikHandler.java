import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;
import java.util.Optional;

public class UzytkownikHandler implements TopPanelActionHandler {

    private final JFrame parentFrame;
    private final MainPanel mainPanel;
    private final UzytkownikService service;

    public UzytkownikHandler(JFrame parentFrame, MainPanel mainPanel, UzytkownikService service) {
        this.parentFrame = parentFrame;
        this.mainPanel = mainPanel;
        this.service = service;
    }

    @Override
    public void onDodaj() {
        UzytkownikDialog dialog = new UzytkownikDialog(parentFrame, service, null);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            Uzytkownik nowy = dialog.getUzytkownik();
            if (nowy != null) {
                DefaultTableModel model = mainPanel.getCurrentTableModel();
                if (model != null) {
                    model.addRow(new Object[]{
                            false,
                            nowy.getId(),
                            nowy.getImie(),
                            nowy.getNazwisko(),
                            nowy.getDataUrodzenia(),
                            nowy.getDzialPracownikow() != null ? nowy.getDzialPracownikow().getNazwa() : "Brak",
                            nowy.getLogin(),
                            nowy.getInicjal()
                    });
                }
            }
        }
    }

    @Override
    public void onEdytuj() {
        JTable table = mainPanel.getCurrentTable();
        DefaultTableModel model = mainPanel.getCurrentTableModel();

        if (table == null || model == null) {
            JOptionPane.showMessageDialog(parentFrame, "Brak wyświetlanej tabeli.");
            return;
        }

        int selectedCount = 0;
        int selectedRow = -1;

        for (int i = 0; i < model.getRowCount(); i++) {
            Boolean checked = (Boolean) model.getValueAt(i, 0);
            if (checked != null && checked) {
                selectedCount++;
                selectedRow = i;
            }
        }

        if (selectedCount == 0) {
            JOptionPane.showMessageDialog(parentFrame, "Zaznacz użytkownika do edycji.");
            return;
        } else if (selectedCount > 1) {
            JOptionPane.showMessageDialog(parentFrame, "Możesz edytować tylko jednego użytkownika naraz.");
            return;
        }

        int id = (int) model.getValueAt(selectedRow, 1);
        Optional<Uzytkownik> uzytkownikOpt = service.findById(id);

        if (uzytkownikOpt.isEmpty()) {
            JOptionPane.showMessageDialog(parentFrame, "Nie znaleziono użytkownika o ID " + id);
            return;
        }
        if (uzytkownikOpt.get().equals(MainFrame.getUzytkownik())) {
            JOptionPane.showMessageDialog(parentFrame, "Nie możesz edytować sam siebie");
            return;
        }

        Uzytkownik uzytkownik = uzytkownikOpt.get();
        UzytkownikDialog dialog = new UzytkownikDialog(parentFrame, service, uzytkownik);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            model.setValueAt(uzytkownik.getImie(), selectedRow, 2);
            model.setValueAt(uzytkownik.getNazwisko(), selectedRow, 3);
            model.setValueAt(uzytkownik.getDataUrodzenia(), selectedRow, 4);
            model.setValueAt(uzytkownik.getDzialPracownikow() != null ? uzytkownik.getDzialPracownikow().getNazwa() : "Brak", selectedRow, 5);
            model.setValueAt(uzytkownik.getLogin(), selectedRow, 6);
            model.setValueAt(uzytkownik.getInicjal(), selectedRow, 7);
        }
    }

    @Override
    public void onUsun() {
        JTable table = mainPanel.getCurrentTable();
        DefaultTableModel model = mainPanel.getCurrentTableModel();

        if (table == null || model == null) {
            JOptionPane.showMessageDialog(parentFrame, "Brak wyświetlanej tabeli.");
            return;
        }

        List<Integer> idsDoUsuniecia = new java.util.ArrayList<>();

        for (int i = 0; i < model.getRowCount(); i++) {
            Boolean zaznaczony = (Boolean) model.getValueAt(i, 0);
            if (zaznaczony != null && zaznaczony) {
                idsDoUsuniecia.add((Integer) model.getValueAt(i, 1));
            }
        }

        if (idsDoUsuniecia.isEmpty()) {
            JOptionPane.showMessageDialog(parentFrame, "Zaznacz użytkownika do usunięcia.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(parentFrame,
                "Na pewno usunąć zaznaczonych użytkowników?", "Potwierdzenie", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        for (int i = model.getRowCount() - 1; i >= 0; i--) {
            Boolean zaznaczony = (Boolean) model.getValueAt(i, 0);
            if (zaznaczony != null && zaznaczony) {
                int id = (Integer) model.getValueAt(i, 1);
                Optional<Uzytkownik> uzytkownikOpt = service.findById(id);
                if (uzytkownikOpt.isPresent() && uzytkownikOpt.get().equals(MainFrame.getUzytkownik())) {
                    JOptionPane.showMessageDialog(parentFrame, "Nie możesz usuwać sam siebie");
                    return;
                }
                uzytkownikOpt.ifPresent(service::remove);
                model.removeRow(i);
            }
        }
    }

    @Override
    public void onExtra(String action) {
        if ("Zmień hasło".equals(action)) {
            ChangePasswordDialog dialog = new ChangePasswordDialog(parentFrame, MainFrame.getUzytkownik());
            dialog.setVisible(true);

        }
    }
}
