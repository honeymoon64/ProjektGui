import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class ZlecenieHandler implements TopPanelActionHandler {

    private final JFrame parentFrame;
    private final MainPanel mainPanel;
    private final ZlecenieService service;

    public ZlecenieHandler(JFrame parentFrame, MainPanel mainPanel, ZlecenieService service) {
        this.parentFrame = parentFrame;
        this.mainPanel = mainPanel;
        this.service = service;
    }

    @Override
    public void onDodaj() {
        ZlecenieDialog dialog = new ZlecenieDialog(parentFrame, service, null);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            BrygadzistaService bs = BrygadzistaService.getInstance();
            Zlecenie nowy = dialog.getZlecenie();
            if (nowy != null) {
                Brygadzista brygadzista = nowy.getBrygada().getBrygadzista();
                if (brygadzista != null) {
                    bs.findById(brygadzista.getId()).ifPresent(b -> {
                        b.addZlecenie(nowy);
                        bs.update(b);
                    });
                }
                DefaultTableModel model = mainPanel.getCurrentTableModel();
                if (model != null) {
                    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
                    model.addRow(new Object[]{
                            false,
                            nowy.getId(),
                            nowy.getBrygada(),
                            nowy.getPlan(),
                            nowy.getDataUtworzenia() != null ? nowy.getDataUtworzenia().format(fmt) : "",
                            nowy.getDataRozpoczecia() != null ? nowy.getDataRozpoczecia().format(fmt) : "",
                            nowy.getDataZakonczenia() != null ? nowy.getDataZakonczenia().format(fmt) : ""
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
            JOptionPane.showMessageDialog(parentFrame, "Zaznacz zlecenie do edycji.");
            return;
        } else if (selectedCount > 1) {
            JOptionPane.showMessageDialog(parentFrame, "Możesz edytować tylko jedno zlecenie naraz.");
            return;
        }

        int id = (int) model.getValueAt(selectedRow, 1);
        Optional<Zlecenie> zlecenieOpt = service.findById(id);

        if (zlecenieOpt.isEmpty()) {
            JOptionPane.showMessageDialog(parentFrame, "Nie znaleziono zlecenia o ID " + id);
            return;
        }

        Zlecenie zlecenie = zlecenieOpt.get();
        ZlecenieDialog dialog = new ZlecenieDialog(parentFrame, service, zlecenie);
        dialog.setVisible(true);

        if (dialog.isSaved()) {

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
            model.setValueAt(zlecenie.getBrygada(), selectedRow, 2);
            model.setValueAt(zlecenie.getPlan(), selectedRow, 3);
            model.setValueAt(zlecenie.getDataUtworzenia() != null ? zlecenie.getDataUtworzenia().format(fmt) : "", selectedRow, 4);
            model.setValueAt(zlecenie.getDataRozpoczecia() != null ? zlecenie.getDataRozpoczecia().format(fmt) : "", selectedRow, 5);
            model.setValueAt(zlecenie.getDataZakonczenia() != null ? zlecenie.getDataZakonczenia().format(fmt) : "", selectedRow, 6);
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
            JOptionPane.showMessageDialog(parentFrame, "Zaznacz zlecenie do usunięcia.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(parentFrame,
                "Na pewno usunąć zaznaczone zlecenia?", "Potwierdzenie", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;


        for (int i = model.getRowCount() - 1; i >= 0; i--) {
            Boolean zaznaczony = (Boolean) model.getValueAt(i, 0);
            if (zaznaczony != null && zaznaczony) {
                int id = (Integer) model.getValueAt(i, 1);
                service.findById(id).ifPresent(zlecenie -> {
                    service.remove(zlecenie);

                    Brygada brygada = zlecenie.getBrygada();
                    if (brygada != null) {
                        Brygadzista brygadzista = brygada.getBrygadzista();
                        if (brygadzista != null) {
                            brygadzista.getZlecenieList().remove(zlecenie);
                        }
                    }
                });
                model.removeRow(i);
            }
        }
    }

    @Override
    public void onExtra(String action) {
        switch (action) {
            case "Pokaż Prace":
                pokazPrace();
                break;
            case "Zakończ Zlecenie":
                zakonczZlecenie();
                break;
            case "Rozpocznij Zlecenie":
                rozpocznijZlecenie();
                break;
            default:
                JOptionPane.showMessageDialog(parentFrame, "Nieznana akcja: " + action);
        }
    }

    private void pokazPrace() {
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
            JOptionPane.showMessageDialog(parentFrame, "Zaznacz jedno zlecenie.");
            return;
        }
        if (selectedCount > 1) {
            JOptionPane.showMessageDialog(parentFrame, "Możesz wybrać tylko jedno zlecenie.");
            return;
        }

        int id = (Integer) model.getValueAt(selectedRow, 1);
        Optional<Zlecenie> zlecenieOpt = service.findById(id);
        if (zlecenieOpt.isEmpty()) {
            JOptionPane.showMessageDialog(parentFrame, "Nie znaleziono zlecenia.");
            return;
        }
        Zlecenie zlecenie = zlecenieOpt.get();

        new PraceZleceniaDialog(parentFrame, zlecenie).setVisible(true);
    }

    public void zakonczZlecenie() {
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
            JOptionPane.showMessageDialog(parentFrame, "Zaznacz jedno zlecenie do zakończenia.");
            return;
        }
        if (selectedCount > 1) {
            JOptionPane.showMessageDialog(parentFrame, "Możesz zakończyć tylko jedno zlecenie na raz.");
            return;
        }

        int id = (Integer) model.getValueAt(selectedRow, 1);
        Optional<Zlecenie> zlecenieOpt = service.findById(id);
        if (zlecenieOpt.isEmpty()) {
            JOptionPane.showMessageDialog(parentFrame, "Nie znaleziono zlecenia.");
            return;
        }
        Zlecenie zlecenie = zlecenieOpt.get();
        if (zlecenie.getPlan().equals(Plan.Zakończone)) {
            JOptionPane.showMessageDialog(parentFrame, "Zlecenie zostało już zakończone.");
            return;
        }
        if (zlecenie.getBrygada() == null) {
            JOptionPane.showMessageDialog(parentFrame, "Nie możesz zakończyć zlecenia bez brygady");
            return;
        }
        if (zlecenie.getBrygada().getBrygadzista() == null) {
            JOptionPane.showMessageDialog(parentFrame, "Nie możesz rozpocząć zlecenia z brygadzistą bez brygady!");
            return;
        }
        if (zlecenie.getDataRozpoczecia() == null || !zlecenie.getPlan().equals(Plan.Realizowane)) {
            JOptionPane.showMessageDialog(parentFrame, "Nie możesz zakończyć nierozpoczętego zlecenia.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(parentFrame,
                "Na pewno zakończyć to zlecenie?", "Potwierdzenie", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        zlecenie.setDataZakonczenia(LocalDateTime.now());
        zlecenie.setPlan(Plan.Zakończone);
        PracaService pss = PracaService.getInstance();
        for (Praca praca : zlecenie.getListaPrac()) {
            praca.setCzyZrealizowane(true);
            pss.update(praca);
        }
        service.update(zlecenie);
        BrygadzistaService brygadzistaService = BrygadzistaService.getInstance();
        Optional<Brygadzista> optBrygadzista = brygadzistaService.findById(
                zlecenie.getBrygada().getBrygadzista().getId()
        );

        if (optBrygadzista.isPresent()) {
            Brygadzista brygadzistaZBazy = optBrygadzista.get();
            brygadzistaZBazy.getZlecenieList().removeIf(z -> z.getId() == zlecenie.getId());
            brygadzistaService.update(brygadzistaZBazy);
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        model.setValueAt(zlecenie.getPlan(), selectedRow, 3);
        model.setValueAt(zlecenie.getDataZakonczenia().format(formatter), selectedRow, 6);
        model.fireTableDataChanged();

        JScrollPane pracaScroll = mainPanel.getTableMap().get("Praca");
        if (pracaScroll != null) {
            JTable pracaTable = (JTable) pracaScroll.getViewport().getView();
            DefaultTableModel pracaModel = (DefaultTableModel) pracaTable.getModel();

            for (int i = 0; i < pracaModel.getRowCount(); i++) {
                int pracaId = (int) pracaModel.getValueAt(i, 1);
                for (Praca praca : zlecenie.getListaPrac()) {
                    if (praca.getId() == pracaId) {
                        pracaModel.setValueAt(true, i, 5);
                    }
                }
            }
            pracaModel.fireTableDataChanged();

            if (mainPanel.getCurrentTable() == pracaTable) {
                pracaTable.repaint();
            }
        }

        JOptionPane.showMessageDialog(parentFrame, "Zlecenie zostało zakończone.");
    }

    public void rozpocznijZlecenie() {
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
            JOptionPane.showMessageDialog(parentFrame, "Zaznacz jedno zlecenie do rozpoczęcia.");
            return;
        }
        if (selectedCount > 1) {
            JOptionPane.showMessageDialog(parentFrame, "Możesz rozpocząć tylko jedno zlecenie na raz.");
            return;
        }

        int id = (Integer) model.getValueAt(selectedRow, 1);
        Optional<Zlecenie> zlecenieOpt = service.findById(id);
        if (zlecenieOpt.isEmpty()) {
            JOptionPane.showMessageDialog(parentFrame, "Nie znaleziono zlecenia.");
            return;
        }
        Zlecenie zlecenie = zlecenieOpt.get();
        if (zlecenie.getPlan().equals(Plan.Realizowane)) {
            JOptionPane.showMessageDialog(parentFrame, "Zlecenie jest już realizowane.");
            return;
        }
        if (zlecenie.getPlan().equals(Plan.Zakończone)) {
            JOptionPane.showMessageDialog(parentFrame, "Zlecenie zostało już zakończone.");
            return;
        }
        if (zlecenie.getListaPrac().isEmpty()) {
            JOptionPane.showMessageDialog(parentFrame, "Zlecenie nie ma przypisanych prac.");
            return;
        }
        if (zlecenie.getBrygada() == null) {
            JOptionPane.showMessageDialog(parentFrame, "Nie możesz rozpocząć zlecenia bez brygady");
            return;
        }
        if (zlecenie.getBrygada().getBrygadzista() == null) {
            JOptionPane.showMessageDialog(parentFrame, "Nie możesz rozpocząć zlecenia z brygadzistą bez brygady!");
            return;
        }


        int confirm = JOptionPane.showConfirmDialog(parentFrame,
                "Na pewno rozpocząć to zlecenie?", "Potwierdzenie", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        zlecenie.setDataRozpoczecia(LocalDateTime.now());
        zlecenie.setPlan(Plan.Realizowane);
        service.update(zlecenie);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        model.setValueAt(zlecenie.getPlan(), selectedRow, 3);
        model.setValueAt(zlecenie.getDataRozpoczecia().format(formatter), selectedRow, 5);
        model.fireTableDataChanged();

        JOptionPane.showMessageDialog(parentFrame, "Zlecenie zostało rozpoczęte.");
    }

}
