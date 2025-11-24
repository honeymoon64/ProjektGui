import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BrygadzistaHandler implements TopPanelActionHandler {

    private final JFrame parentFrame;
    private final MainPanel mainPanel;
    private final BrygadzistaService service;

    public BrygadzistaHandler(JFrame parentFrame, MainPanel mainPanel, BrygadzistaService service) {
        this.parentFrame = parentFrame;
        this.mainPanel = mainPanel;
        this.service = service;
    }

    @Override
    public void onDodaj() {
        BrygadzistaDialog dialog = new BrygadzistaDialog(parentFrame, service, null);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            Brygadzista nowy = dialog.getBrygadzista();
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
            JOptionPane.showMessageDialog(parentFrame, "Zaznacz brygadzistę do edycji.");
            return;
        } else if (selectedCount > 1) {
            JOptionPane.showMessageDialog(parentFrame, "Możesz edytować tylko jednego brygadzistę naraz.");
            return;
        }

        int id = (int) model.getValueAt(selectedRow, 1);
        Optional<Brygadzista> brygadzistaOpt = service.findById(id);

        if (brygadzistaOpt.isEmpty()) {
            JOptionPane.showMessageDialog(parentFrame, "Nie znaleziono brygadzisty o ID " + id);
            return;
        }
        if (brygadzistaOpt.get().equals(MainFrame.getUzytkownik())) {
            JOptionPane.showMessageDialog(parentFrame, "Nie możesz edytować sam siebie");
            return;
        }

        Brygadzista brygadzista = brygadzistaOpt.get();

        BrygadzistaDialog dialog = new BrygadzistaDialog(parentFrame, service, brygadzista);
        dialog.setVisible(true);

        if (dialog.isSaved()) {

            model.setValueAt(brygadzista.getImie(), selectedRow, 2);
            model.setValueAt(brygadzista.getNazwisko(), selectedRow, 3);
            model.setValueAt(brygadzista.getDataUrodzenia(), selectedRow, 4);
            model.setValueAt(brygadzista.getDzialPracownikow() != null ? brygadzista.getDzialPracownikow().getNazwa() : "Brak", selectedRow, 5);
            model.setValueAt(brygadzista.getLogin(), selectedRow, 6);
            model.setValueAt(brygadzista.getInicjal(), selectedRow, 7);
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

        List<Integer> idsDoUsuniecia = new ArrayList<>();

        for (int i = 0; i < model.getRowCount(); i++) {
            Boolean zaznaczony = (Boolean) model.getValueAt(i, 0);
            if (zaznaczony != null && zaznaczony) {
                int id = (Integer) model.getValueAt(i, 1);
                idsDoUsuniecia.add(id);
            }
        }

        if (idsDoUsuniecia.isEmpty()) {
            JOptionPane.showMessageDialog(parentFrame, "Zaznacz brygadzistę do usunięcia.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(parentFrame,
                "Na pewno usunąć zaznaczonych brygadzistów?", "Potwierdzenie", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;


        BrygadaService brygadaService = BrygadaService.getInstance();
        List<Brygada> wszystkieBrygady = brygadaService.getAll();

        for (Brygada brygada : wszystkieBrygady) {
            if (brygada.getBrygadzista() != null && idsDoUsuniecia.contains(brygada.getBrygadzista().getId())) {
                brygada.setBrygadzista(null);
                brygadaService.update(brygada);
            }
        }

        for (int i = model.getRowCount() - 1; i >= 0; i--) {
            Boolean zaznaczony = (Boolean) model.getValueAt(i, 0);
            if (zaznaczony != null && zaznaczony) {
                int id = (Integer) model.getValueAt(i, 1);
                Optional<Brygadzista> brygadzistaOpt = service.findById(id);
                if (brygadzistaOpt.isPresent() && brygadzistaOpt.get().equals(MainFrame.getUzytkownik())) {
                    JOptionPane.showMessageDialog(parentFrame, "Nie możesz usuwać sam siebie");
                    return;
                }
                brygadzistaOpt.ifPresent(service::remove);
                model.removeRow(i);
            }
        }

        odswiezTabelaBrygad();
    }


    private void odswiezTabelaBrygad() {
        BrygadaService brygadaService = BrygadaService.getInstance();
        List<Brygada> brygady = brygadaService.getAll();

        JScrollPane scroll = mainPanel.getTableMap().get("Brygada");
        if (scroll == null) return;

        JTable table = (JTable) scroll.getViewport().getView();
        DefaultTableModel model = (DefaultTableModel) table.getModel();

        model.setRowCount(0);

        for (Brygada b : brygady) {
            model.addRow(new Object[]{
                    false,
                    b.getId(),
                    b.getNazwa(),
                    b.getBrygadzista() != null ? b.getBrygadzista().getImie() + " " + b.getBrygadzista().getNazwisko() : "Brak"
            });
        }

        model.fireTableDataChanged();
        if (mainPanel.getCurrentTable() == table) {
            table.repaint();
        }
    }


    public void onExtra(String action) {
        switch (action) {
            case "Zmień hasło":
                zmienHaslo();
                break;
            case "Zlecenia":
                zlecaniaBrygadzidsta();
                break;
            case "Brygady":
                historiaBrygad();
                break;
            default:
                JOptionPane.showMessageDialog(parentFrame, "Nieznana akcja: " + action);
        }
    }

    private void zmienHaslo() {

        ChangePasswordDialog dialog = new ChangePasswordDialog(parentFrame, MainFrame.getUzytkownik());
        dialog.setVisible(true);

    }

    private void zlecaniaBrygadzidsta() {
        BrygadzistaZleceniaDialog dialog = new BrygadzistaZleceniaDialog(parentFrame, (Brygadzista) MainFrame.getUzytkownik());
        dialog.setVisible(true);

    }

    private void historiaBrygad() {
        DefaultTableModel model = mainPanel.getCurrentTableModel();
        JTable table = mainPanel.getCurrentTable();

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
            JOptionPane.showMessageDialog(parentFrame, "Zaznacz brygadzistę, aby zobaczyć historię brygad.");
            return;
        } else if (selectedCount > 1) {
            JOptionPane.showMessageDialog(parentFrame, "Możesz wybrać tylko jednego brygadzistę.");
            return;
        }


        Integer brygadzistaId = (Integer) model.getValueAt(selectedRow, 1);

        BrygadzistaService brygadzistaService = BrygadzistaService.getInstance();
        brygadzistaService.findById(brygadzistaId).ifPresent(brygadzista -> {
            HistoriaBrygadDialog dialog = new HistoriaBrygadDialog(parentFrame, brygadzista);
            dialog.setVisible(true);
        });
    }
}


