import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class BrygadaHandler implements TopPanelActionHandler {

    private final JFrame parentFrame;
    private final MainPanel mainPanel;
    private final BrygadaService service;

    public BrygadaHandler(JFrame parentFrame, MainPanel mainPanel, BrygadaService service) {
        this.parentFrame = parentFrame;
        this.mainPanel = mainPanel;
        this.service = service;
    }

    @Override
    public void onDodaj() {
        BrygadaDialog dialog = new BrygadaDialog(parentFrame, service, null);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            Brygada nowa = dialog.getBrygada();
            if (nowa != null) {
                DefaultTableModel model = mainPanel.getCurrentTableModel();
                if (model != null) {
                    model.addRow(new Object[]{
                            false,
                            nowa.getId(),
                            nowa.getNazwa(),
                            nowa.getBrygadzista() != null ? nowa.getBrygadzista().toString() : "Brak"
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
            JOptionPane.showMessageDialog(parentFrame, "Zaznacz brygadę do edycji.");
            return;
        } else if (selectedCount > 1) {
            JOptionPane.showMessageDialog(parentFrame, "Możesz edytować tylko jedną brygadę naraz.");
            return;
        }

        int id = (int) model.getValueAt(selectedRow, 1);
        Brygada brygada = service.findById(id).orElse(null);

        if (brygada == null) {
            JOptionPane.showMessageDialog(parentFrame, "Nie znaleziono brygady o ID " + id);
            return;
        }

        BrygadaDialog dialog = new BrygadaDialog(parentFrame, service, brygada);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            model.setValueAt(brygada.getNazwa(), selectedRow, 2);
            model.setValueAt(brygada.getBrygadzista() != null ? brygada.getBrygadzista().toString() : "Brak", selectedRow, 3);
        }
    }

    public void onUsun() {
        JTable table = mainPanel.getCurrentTable();
        DefaultTableModel model = mainPanel.getCurrentTableModel();

        if (table == null || model == null) {
            JOptionPane.showMessageDialog(parentFrame, "Brak wyświetlanej tabeli.");
            return;
        }

        List<Integer> idsDoUsuniecia = new ArrayList<>();
        for (int i = 0; i < model.getRowCount(); i++) {
            Boolean zaznaczony = (Boolean) model.getValueAt(i, 0);
            if (zaznaczony != null && zaznaczony) {
                idsDoUsuniecia.add((Integer) model.getValueAt(i, 1));
            }
        }

        if (idsDoUsuniecia.isEmpty()) {
            JOptionPane.showMessageDialog(parentFrame, "Zaznacz brygadę do usunięcia.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(parentFrame,
                "Na pewno usunąć zaznaczone brygady?", "Potwierdzenie", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;


        ZlecenieService zs = ZlecenieService.getInstance();
        List<Zlecenie> wszystkieZlecenia = zs.getAll();

        for (Zlecenie zlecenie : wszystkieZlecenia) {
            if (zlecenie.getBrygada() != null && idsDoUsuniecia.contains(zlecenie.getBrygada().getId())) {
                zlecenie.setBrygada(null);
                zs.update(zlecenie);
            }
        }


        for (int i = model.getRowCount() - 1; i >= 0; i--) {
            Boolean zaznaczony = (Boolean) model.getValueAt(i, 0);
            if (zaznaczony != null && zaznaczony) {
                int id = (Integer) model.getValueAt(i, 1);
                service.findById(id).ifPresent(service::remove);
                model.removeRow(i);
            }
        }

        odswiezTabelaZlecen();
    }

    private void odswiezTabelaZlecen() {
        ZlecenieService zs = ZlecenieService.getInstance();
        List<Zlecenie> wszystkieZlecenia = zs.getAll();

        JScrollPane scroll = mainPanel.getTableMap().get("Zlecenie");
        if (scroll == null) return;

        JTable table = (JTable) scroll.getViewport().getView();
        DefaultTableModel model = (DefaultTableModel) table.getModel();

        model.setRowCount(0);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        for (Zlecenie z : wszystkieZlecenia) {
            model.addRow(new Object[]{
                    false,
                    z.getId(),
                    z.getBrygada() != null ? z.getBrygada().toString() : "Brak",
                    z.getPlan(),
                    z.getDataUtworzenia() != null ? z.getDataUtworzenia().format(fmt) : "",
                    z.getDataRozpoczecia() != null ? z.getDataRozpoczecia().format(fmt) : "",
                    z.getDataZakonczenia() != null ? z.getDataZakonczenia().format(fmt) : ""
            });
        }

        model.fireTableDataChanged();
        if (mainPanel.getCurrentTable() == table) {
            table.repaint();
        }
    }

    @Override
    public void onExtra() {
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
            JOptionPane.showMessageDialog(parentFrame, "Zaznacz jedną brygadę, by wyświetlić pracowników.");
            return;
        }
        if (selectedCount > 1) {
            JOptionPane.showMessageDialog(parentFrame, "Możesz wyświetlić pracowników tylko jednej brygady naraz.");
            return;
        }

        int id = (int) model.getValueAt(selectedRow, 1);
        Brygada brygada = service.findById(id).orElse(null);

        if (brygada == null) {
            JOptionPane.showMessageDialog(parentFrame, "Nie znaleziono brygady.");
            return;
        }

        BrygadaPracownicyDialog dialog = new BrygadaPracownicyDialog(parentFrame, brygada);
        dialog.setVisible(true);


    }
}
