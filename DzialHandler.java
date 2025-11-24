import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.HashSet;
import java.util.ArrayList;

public class DzialHandler implements TopPanelActionHandler {

    private final JFrame parentFrame;
    private final MainPanel mainPanel;
    private final DzialService service;

    public DzialHandler(JFrame parentFrame, MainPanel mainPanel, DzialService service) {
        this.parentFrame = parentFrame;
        this.mainPanel = mainPanel;
        this.service = service;
    }

    @Override
    public void onDodaj() {
        DzialDialog dialog = new DzialDialog(parentFrame, service, null);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            DzialPracownikow nowy = dialog.getDzial();
            if (nowy != null) {
                DefaultTableModel model = mainPanel.getCurrentTableModel();
                if (model != null) {
                    model.addRow(new Object[]{false, nowy.getId(), nowy.getNazwa()});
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
            JOptionPane.showMessageDialog(parentFrame, "Zaznacz dział do edycji.");
            return;
        } else if (selectedCount > 1) {
            JOptionPane.showMessageDialog(parentFrame, "Możesz edytować tylko jeden dział naraz.");
            return;
        }

        int id = (int) model.getValueAt(selectedRow, 1);
        Optional<DzialPracownikow> dzialOpt = service.findById(id);
        if (dzialOpt.isEmpty()) {
            JOptionPane.showMessageDialog(parentFrame, "Nie znaleziono działu o ID " + id);
            return;
        }

        DzialDialog dialog = new DzialDialog(parentFrame, service, dzialOpt.get());
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            model.setValueAt(dzialOpt.get().getNazwa(), selectedRow, 2);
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
        Set<String> nazwyDzialowDoUsuniecia = new HashSet<>();

        for (int i = 0; i < model.getRowCount(); i++) {
            Boolean zaznaczony = (Boolean) model.getValueAt(i, 0);
            if (zaznaczony != null && zaznaczony) {
                idsDoUsuniecia.add((Integer) model.getValueAt(i, 1));
                nazwyDzialowDoUsuniecia.add((String) model.getValueAt(i, 2));
            }
        }

        if (idsDoUsuniecia.isEmpty()) {
            JOptionPane.showMessageDialog(parentFrame, "Zaznacz dział(e) do usunięcia.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(parentFrame,
                "Na pewno usunąć zaznaczone działy?", "Potwierdzenie", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;


        PracownikService ps = PracownikService.getInstance();
        BrygadzistaService bs = BrygadzistaService.getInstance();
        UzytkownikService us = UzytkownikService.getInstance();

        for (String nazwaDzialu : nazwyDzialowDoUsuniecia) {

            List<Pracownik> wszyscyPracownicy = ps.getAll();
            for (Pracownik p : wszyscyPracownicy) {
                if (p.getDzialPracownikow() != null && p.getDzialPracownikow().getNazwa().equals(nazwaDzialu)) {
                    p.nullDzial();
                    ps.update(p);
                }
            }

            List<Brygadzista> wszyscyBrygadzisci = bs.getAll();
            for (Brygadzista b : wszyscyBrygadzisci) {
                if (b.getDzialPracownikow() != null && b.getDzialPracownikow().getNazwa().equals(nazwaDzialu)) {
                    b.nullDzial();
                    bs.update(b);
                }
            }

            List<Uzytkownik> wszyscyUzytkownicy = us.getAll();
            for (Uzytkownik u : wszyscyUzytkownicy) {
                if (u.getDzialPracownikow() != null && u.getDzialPracownikow().getNazwa().equals(nazwaDzialu)) {
                    u.nullDzial();
                    us.update(u);
                }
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

        odswiezDzialyWTabelach(nazwyDzialowDoUsuniecia);
    }


    private void odswiezDzialyWTabelach(Set<String> nazwyUsunietychDzialow) {
        for (String nazwaTabeli : List.of("Pracownik", "Brygadzista", "Użytkownik")) {
            JScrollPane scroll = mainPanel.getTableMap().get(nazwaTabeli);
            if (scroll == null) continue;

            JTable table = (JTable) scroll.getViewport().getView();
            DefaultTableModel model = (DefaultTableModel) table.getModel();

            for (int i = 0; i < model.getRowCount(); i++) {
                String dzial = (String) model.getValueAt(i, 5);
                if (dzial != null && nazwyUsunietychDzialow.contains(dzial)) {
                    model.setValueAt("Brak", i, 5);
                }
            }

            model.fireTableDataChanged();
            if (mainPanel.getCurrentTable() == table) {
                table.repaint();
            }
        }
    }

    @Override
    public void onExtra() {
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
            JOptionPane.showMessageDialog(parentFrame, "Zaznacz dział, aby zobaczyć pracowników.");
            return;
        } else if (selectedCount > 1) {
            JOptionPane.showMessageDialog(parentFrame, "Możesz wybrać tylko jeden dział.");
            return;
        }

        String nazwaDzialu = (String) model.getValueAt(selectedRow, 2);

        PracownicyDzialuDialog dialog = new PracownicyDzialuDialog(parentFrame, nazwaDzialu);
        dialog.setVisible(true);
    }

}
