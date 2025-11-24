import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;
import java.util.Optional;

public class PracaHandler implements TopPanelActionHandler {

    private final JFrame parentFrame;
    private final MainPanel mainPanel;
    private final PracaService service;

    public PracaHandler(JFrame parentFrame, MainPanel mainPanel, PracaService service) {
        this.parentFrame = parentFrame;
        this.mainPanel = mainPanel;
        this.service = service;
    }

    @Override
    public void onDodaj() {
        PracaDialog dialog = new PracaDialog(parentFrame, service, null);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            Praca nowa = dialog.getPraca();
            if (nowa != null) {
                DefaultTableModel model = mainPanel.getCurrentTableModel();
                if (model != null) {
                    model.addRow(new Object[]{
                            false,
                            nowa.getId(),
                            nowa.getRodzajPracy() != null ? nowa.getRodzajPracy().toString() : "Brak",
                            nowa.getCzasPracy(),
                            nowa.getOpis(),
                            nowa.getCzyZrealizowane()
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
            JOptionPane.showMessageDialog(parentFrame, "Zaznacz pracę do edycji.");
            return;
        } else if (selectedCount > 1) {
            JOptionPane.showMessageDialog(parentFrame, "Możesz edytować tylko jedną pracę naraz.");
            return;
        }

        int id = (int) model.getValueAt(selectedRow, 1);
        Optional<Praca> pracaOpt = service.findById(id);

        if (pracaOpt.isEmpty()) {
            JOptionPane.showMessageDialog(parentFrame, "Nie znaleziono pracy o ID " + id);
            return;
        }

        Praca praca = pracaOpt.get();

        PracaDialog dialog = new PracaDialog(parentFrame, service, praca);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            model.setValueAt(praca.getRodzajPracy() != null ? praca.getRodzajPracy().toString() : "Brak", selectedRow, 2);
            model.setValueAt(praca.getCzasPracy(), selectedRow, 3);
            model.setValueAt(praca.getOpis(), selectedRow, 4);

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
            JOptionPane.showMessageDialog(parentFrame, "Zaznacz pracę do usunięcia.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(parentFrame,
                "Na pewno usunąć zaznaczone prace?", "Potwierdzenie", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        for (int i = model.getRowCount() - 1; i >= 0; i--) {
            Boolean zaznaczony = (Boolean) model.getValueAt(i, 0);
            if (zaznaczony != null && zaznaczony) {
                int id = (Integer) model.getValueAt(i, 1);
                service.findById(id).ifPresent(service::remove);
                model.removeRow(i);
            }
        }
    }
}
