import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;
import java.util.Optional;

public class BrygadaPracownicyDialog extends JDialog {
    private final Brygada brygada;
    private final DefaultTableModel model;
    private final JTable table;
    private final JComboBox<Pracownik> comboPracownicy;
    private final BrygadaService brygadaService = BrygadaService.getInstance();

    public BrygadaPracownicyDialog(Frame owner, Brygada brygada) {
        super(owner, "Pracownicy brygady: " + brygada.getNazwa(), true);
        this.brygada = brygada;

        setLayout(new BorderLayout());

        model = new DefaultTableModel(new Object[]{"Usuń", "ID", "Klasa", "Imię", "Nazwisko"}, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Boolean.class;
                if (columnIndex == 1) return Integer.class;
                return String.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0;
            }
        };
        table = new JTable(model);
        loadPracownicyWBrygadzie();

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel dolPanel = new JPanel(new FlowLayout());
        comboPracownicy = new JComboBox<>();
        loadWszyscyPracownicyDoCombo();

        JButton btnDodaj = new JButton("Dodaj");
        JButton btnUsun = new JButton("Usuń zaznaczonych");

        dolPanel.add(new JLabel("Dodaj pracownika:"));
        dolPanel.add(comboPracownicy);
        dolPanel.add(btnDodaj);
        dolPanel.add(btnUsun);

        add(dolPanel, BorderLayout.SOUTH);

        btnDodaj.addActionListener(e -> dodajPracownika());
        btnUsun.addActionListener(e -> usunPracownikow());

        setSize(500, 350);
        setLocationRelativeTo(owner);
    }

    private void loadPracownicyWBrygadzie() {
        model.setRowCount(0);

        Optional<Brygada> optBrygada = brygadaService.findById(brygada.getId());
        if (optBrygada.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nie można znaleźć brygady w bazie.");
            return;
        }
        Brygada aktualnaBrygada = optBrygada.get();
        List<Pracownik> pracownicy = aktualnaBrygada.getListaPracownik();
        for (Pracownik p : pracownicy) {
            model.addRow(new Object[]{false, p.getId(), p.getTypPracownika(), p.getImie(), p.getNazwisko()});
        }
    }

    private void loadWszyscyPracownicyDoCombo() {
        comboPracownicy.removeAllItems();

        PracownikService pracownikService = PracownikService.getInstance();
        BrygadzistaService brygadzistaService = BrygadzistaService.getInstance();

        List<Pracownik> wszyscy = pracownikService.getAll();
        List<Brygadzista> wszyscyBrygadzisci = brygadzistaService.getAll();

        for (Pracownik p : wszyscy) {
            comboPracownicy.addItem(p);
        }
        for (Brygadzista b : wszyscyBrygadzisci) {
            comboPracownicy.addItem(b);
        }
    }

    private void dodajPracownika() {
        Pracownik wybrany = (Pracownik) comboPracownicy.getSelectedItem();
        if (wybrany == null) {
            JOptionPane.showMessageDialog(this, "Wybierz pracownika do dodania.");
            return;
        }

        Optional<Brygada> optBrygada = brygadaService.findById(brygada.getId());
        if (optBrygada.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nie można znaleźć brygady w bazie.");
            return;
        }

        Brygada aktualnaBrygada = optBrygada.get();
        List<Pracownik> lista = aktualnaBrygada.getListaPracownik();

        if (lista.contains(wybrany)) {
            JOptionPane.showMessageDialog(this, "Pracownik jest już w brygadzie.");
            return;
        }

        if (wybrany.equals(aktualnaBrygada.getBrygadzista())) {
            JOptionPane.showMessageDialog(this, "Nie możesz dodać aktualnego brygadzisty tej brygady.");
            return;
        }

        lista.add(wybrany);
        brygadaService.update(aktualnaBrygada);
        loadPracownicyWBrygadzie();
    }

    private void usunPracownikow() {
        Optional<Brygada> optBrygada = brygadaService.findById(brygada.getId());
        if (optBrygada.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nie można znaleźć brygady w bazie.");
            return;
        }

        Brygada aktualnaBrygada = optBrygada.get();
        List<Pracownik> lista = aktualnaBrygada.getListaPracownik();

        for (int i = model.getRowCount() - 1; i >= 0; i--) {
            Boolean zaznaczony = (Boolean) model.getValueAt(i, 0);
            if (zaznaczony != null && zaznaczony) {
                int pracId = (Integer) model.getValueAt(i, 1);
                lista.stream()
                        .filter(p -> p.getId() == pracId)
                        .findFirst()
                        .ifPresent(lista::remove);
            }
        }

        brygadaService.update(aktualnaBrygada);
        loadPracownicyWBrygadzie();
    }
}
