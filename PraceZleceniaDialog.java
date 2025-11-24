import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Optional;

public class PraceZleceniaDialog extends JDialog {
    private final Zlecenie zlecenie;
    private final DefaultTableModel model;
    private final JTable table;
    private final JComboBox<Praca> comboPrace;
    private final ZlecenieService zlecenieService = ZlecenieService.getInstance();
    private final PracaService pracaService = PracaService.getInstance();

    public PraceZleceniaDialog(Frame owner, Zlecenie zlecenie) {
        super(owner, "Prace zlecenia " + zlecenie.getId(), true);
        this.zlecenie = zlecenie;

        setLayout(new BorderLayout());

        model = new DefaultTableModel(new Object[]{"Usuń", "ID", "Rodzaj", "Czas", "Opis", "Zrealizowane"}, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Boolean.class;
                if (columnIndex == 1) return Integer.class;
                if (columnIndex == 3) return Integer.class;
                return String.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0;
            }
        };

        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel dolPanel = new JPanel(new FlowLayout());
        comboPrace = new JComboBox<>();
        loadWszystkiePraceDoCombo();

        JButton btnDodaj = new JButton("Dodaj pracę");
        JButton btnUsun = new JButton("Usuń zaznaczone");

        dolPanel.add(new JLabel("Dodaj pracę:"));
        dolPanel.add(comboPrace);
        dolPanel.add(btnDodaj);
        dolPanel.add(btnUsun);

        add(dolPanel, BorderLayout.SOUTH);

        btnDodaj.addActionListener(e -> dodajPrace());
        btnUsun.addActionListener(e -> usunPrace());

        setSize(700, 400);
        setLocationRelativeTo(owner);

        loadPraceWZleceniu();
    }

    private void loadPraceWZleceniu() {
        model.setRowCount(0);

        Optional<Zlecenie> optZlecenie = zlecenieService.findById(zlecenie.getId());
        if (optZlecenie.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nie znaleziono zlecenia w bazie.");
            return;
        }
        Zlecenie aktualneZlecenie = optZlecenie.get();

        List<Praca> prace = aktualneZlecenie.getListaPrac();
        for (Praca p : prace) {
            model.addRow(new Object[]{
                    false,
                    p.getId(),
                    p.getRodzajPracy(),
                    p.getCzasPracy(),
                    p.getOpis(),
                    p.getCzyZrealizowane() ? "Tak" : "Nie"
            });
        }
    }

    private void loadWszystkiePraceDoCombo() {
        comboPrace.removeAllItems();

        Optional<Zlecenie> optZlecenie = zlecenieService.findById(zlecenie.getId());
        if (optZlecenie.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nie znaleziono zlecenia w bazie.");
            return;
        }
        Zlecenie aktualneZlecenie = optZlecenie.get();

        List<Praca> praceZlecenia = aktualneZlecenie.getListaPrac();

        pracaService.getAll().stream()

                .filter(p -> !praceZlecenia.contains(p))

                .filter(p -> !p.getCzyZrealizowane())
                .forEach(comboPrace::addItem);
    }


    private void dodajPrace() {
        Praca wybrana = (Praca) comboPrace.getSelectedItem();
        if (wybrana == null) {
            JOptionPane.showMessageDialog(this, "Wybierz pracę do dodania.");
            return;
        }

        Optional<Zlecenie> optZlecenie = zlecenieService.findById(zlecenie.getId());
        if (optZlecenie.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nie znaleziono zlecenia w bazie.");
            return;
        }
        Zlecenie aktualneZlecenie = optZlecenie.get();

        if (aktualneZlecenie.getListaPrac().contains(wybrana)) {
            JOptionPane.showMessageDialog(this, "Ta praca jest już przypisana do zlecenia.");
            return;
        }

        aktualneZlecenie.addPraca(wybrana);
        zlecenieService.update(aktualneZlecenie);
        this.zlecenie.setListaPrac(aktualneZlecenie.getListaPrac());
        loadPraceWZleceniu();
        loadWszystkiePraceDoCombo();
    }

    private void usunPrace() {
        Optional<Zlecenie> optZlecenie = zlecenieService.findById(zlecenie.getId());
        if (optZlecenie.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nie znaleziono zlecenia w bazie.");
            return;
        }
        Zlecenie aktualneZlecenie = optZlecenie.get();

        for (int i = model.getRowCount() - 1; i >= 0; i--) {
            Boolean usun = (Boolean) model.getValueAt(i, 0);
            if (usun != null && usun) {
                int pracaId = (Integer) model.getValueAt(i, 1);

                aktualneZlecenie.removePracaById(pracaId);
            }
        }

        zlecenieService.update(aktualneZlecenie);
        this.zlecenie.setListaPrac(aktualneZlecenie.getListaPrac());
        loadPraceWZleceniu();
        loadWszystkiePraceDoCombo();
    }
}
