import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;
import java.util.Optional;

public class PracownikHandler implements TopPanelActionHandler {

    private final JFrame parentFrame;
    private final MainPanel mainPanel;
    private final PracownikService service;

    public PracownikHandler(JFrame parentFrame, MainPanel mainPanel, PracownikService service) {
        this.parentFrame = parentFrame;
        this.mainPanel = mainPanel;
        this.service = service;
    }

    @Override
    public void onDodaj() {
        PracownikDialog dialog = new PracownikDialog(parentFrame, service, null);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            Pracownik nowy = dialog.getPracownik();
            if (nowy != null) {
                DefaultTableModel model = mainPanel.getCurrentTableModel();
                if (model != null) {
                    model.addRow(new Object[]{
                            false,
                            nowy.getId(),
                            nowy.getImie(),
                            nowy.getNazwisko(),
                            nowy.getDataUrodzenia(),
                            nowy.getDzialPracownikow() != null ? nowy.getDzialPracownikow().getNazwa() : "Brak"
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
            JOptionPane.showMessageDialog(parentFrame, "Zaznacz pracownika do edycji.");
            return;
        } else if (selectedCount > 1) {
            JOptionPane.showMessageDialog(parentFrame, "Możesz edytować tylko jednego pracownika naraz.");
            return;
        }

        int id = (int) model.getValueAt(selectedRow, 1);
        Pracownik pracownik = service.findById(id).orElse(null);

        if (pracownik == null) {
            JOptionPane.showMessageDialog(parentFrame, "Nie znaleziono pracownika o ID " + id);
            return;
        }

        PracownikDialog dialog = new PracownikDialog(parentFrame, service, pracownik);
        dialog.setVisible(true);

        if (dialog.isSaved()) {

            model.setValueAt(pracownik.getImie(), selectedRow, 2);
            model.setValueAt(pracownik.getNazwisko(), selectedRow, 3);
            model.setValueAt(pracownik.getDataUrodzenia(), selectedRow, 4);
            model.setValueAt(pracownik.getDzialPracownikow() != null ? pracownik.getDzialPracownikow().getNazwa() : "Brak", selectedRow, 5);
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
            JOptionPane.showMessageDialog(parentFrame, "Zaznacz pracownika do usunięcia.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(parentFrame,
                "Na pewno usunąć zaznaczonych pracowników?", "Potwierdzenie", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        for (int i = model.getRowCount() - 1; i >= 0; i--) {
            Boolean zaznaczony = (Boolean) model.getValueAt(i, 0);
            if (zaznaczony != null && zaznaczony) {
                int id = (Integer) model.getValueAt(i, 1);
                Optional<Pracownik> pracownikOpt = service.findById(id);
                pracownikOpt.ifPresent(service::remove);
                model.removeRow(i);
            }
        }
    }
}
