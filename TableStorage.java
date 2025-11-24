import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class TableStorage {

    private Map<String, JScrollPane> tableMap = new java.util.HashMap<>();
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public Map<String, JScrollPane> getTableMap() {
        return tableMap;
    }

    private void centerTableText(JTable table) {
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        for (int i = 0; i < table.getColumnCount(); i++) {
            Class<?> colClass = table.getColumnClass(i);
            if (colClass == Boolean.class) {

                table.getColumnModel().getColumn(i).setCellRenderer(table.getDefaultRenderer(Boolean.class));
            } else {

                table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }
    }

    public void createBrygadaTable() {
        String[] columns = {"Wybierz", "ID", "Nazwa", "Brygadzista"};

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public Class<?> getColumnClass(int col) {
                if (col == 0) return Boolean.class;
                if (col == 1) return Integer.class;
                return String.class;
            }

            @Override
            public boolean isCellEditable(int row, int col) {
                return col == 0;
            }
        };
        BrygadaService bss = BrygadaService.getInstance();
        for (Brygada b : bss.getAll()) {
            Object[] row = new Object[4];
            row[0] = false;
            row[1] = b.getId();
            row[2] = b.getNazwa();
            row[3] = b.getBrygadzista() != null ? b.getBrygadzista().toString() : "Brak";
            model.addRow(row);
        }

        JTable table = new JTable(model);
        centerTableText(table);
        table.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(table);
        tableMap.put("Brygada", scrollPane);
    }

    public void createBrygadzistaTable() {
        String[] columns = {"Wybierz", "ID", "Imię", "Nazwisko", "Data urodzenia", "Dział", "Login", "Inicjał"};

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public Class<?> getColumnClass(int col) {
                if (col == 0) return Boolean.class;
                if (col == 1) return Integer.class;
                return String.class;
            }

            @Override
            public boolean isCellEditable(int row, int col) {
                return col == 0;
            }
        };
        BrygadzistaService bs = BrygadzistaService.getInstance();
        List<Brygadzista> brList = bs.getAll();
        for (Brygadzista b : brList) {
            Object[] row = new Object[8];
            row[0] = false;
            row[1] = b.getId();
            row[2] = b.getImie();
            row[3] = b.getNazwisko();
            row[4] = b.getDataUrodzenia() != null ? b.getDataUrodzenia().format(dateFormatter) : "Brak";
            row[5] = b.getDzialPracownikow() != null ? b.getDzialPracownikow().getNazwa() : "Brak";
            row[6] = b.getLogin();
            row[7] = b.getInicjal();
            model.addRow(row);
        }

        JTable table = new JTable(model);
        centerTableText(table);
        table.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(table);
        tableMap.put("Brygadzista", scrollPane);
    }

    public void createDzialPracownikowTable() {
        String[] columns = {"Wybierz", "ID", "Nazwa"};

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public Class<?> getColumnClass(int col) {
                if (col == 0) return Boolean.class;
                if (col == 1) return Integer.class;
                return String.class;
            }

            @Override
            public boolean isCellEditable(int row, int col) {
                return col == 0;
            }
        };
        DzialService ds = DzialService.getInstance();
        for (DzialPracownikow d : ds.getAll()) {
            Object[] row = new Object[3];
            row[0] = false;
            row[1] = d.getId();
            row[2] = d.getNazwa();
            model.addRow(row);
        }

        JTable table = new JTable(model);
        centerTableText(table);
        table.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(table);
        tableMap.put("Dział Pracowników", scrollPane);
    }

    public void createPracaTable() {
        String[] columns = {"Wybierz", "ID", "Rodzaj pracy", "Czas pracy", "Opis", "Czy zrealizowane"};

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public Class<?> getColumnClass(int col) {
                if (col == 0) return Boolean.class;
                if (col == 1) return Integer.class;
                if (col == 5) return Boolean.class;
                if (col == 3) return Integer.class;
                return String.class;
            }

            @Override
            public boolean isCellEditable(int row, int col) {
                return col == 0;
            }
        };
        PracaService pss = PracaService.getInstance();
        for (Praca p : pss.getAll()) {
            Object[] row = new Object[6];
            row[0] = false;
            row[1] = p.getId();
            row[2] = p.getRodzajPracy() != null ? p.getRodzajPracy().toString() : "Brak";
            row[3] = p.getCzasPracy();
            row[4] = p.getOpis();
            row[5] = p.getCzyZrealizowane();
            model.addRow(row);
        }

        JTable table = new JTable(model);
        centerTableText(table);
        table.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(table);
        tableMap.put("Praca", scrollPane);
    }

    public void createPracownikTable() {
        String[] columns = {"Wybierz", "ID", "Imię", "Nazwisko", "Data urodzenia", "Dział"};

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public Class<?> getColumnClass(int col) {
                if (col == 0) return Boolean.class;
                if (col == 1) return Integer.class;
                return String.class;
            }

            @Override
            public boolean isCellEditable(int row, int col) {
                return col == 0;
            }
        };
        PracownikService ps = PracownikService.getInstance();
        List<Pracownik> pracownikList = ps.getAll();
        for (Pracownik p : pracownikList) {
            Object[] row = new Object[6];
            row[0] = false;
            row[1] = p.getId();
            row[2] = p.getImie();
            row[3] = p.getNazwisko();
            row[4] = p.getDataUrodzenia() != null ? p.getDataUrodzenia().format(dateFormatter) : "Brak";
            row[5] = p.getDzialPracownikow() != null ? p.getDzialPracownikow().getNazwa() : "Brak";
            model.addRow(row);
        }

        JTable table = new JTable(model);
        centerTableText(table);
        table.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(table);
        tableMap.put("Pracownik", scrollPane);
    }

    public void createUzytkownikTable() {
        String[] columns = {"Wybierz", "ID", "Imię", "Nazwisko", "Data urodzenia", "Dział", "Login", "Inicjał"};

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public Class<?> getColumnClass(int col) {
                if (col == 0) return Boolean.class;
                if (col == 1) return Integer.class;
                return String.class;
            }

            @Override
            public boolean isCellEditable(int row, int col) {
                return col == 0;
            }
        };
        UzytkownikService us = UzytkownikService.getInstance();
        List<Uzytkownik> uzList = us.getAll();
        for (Uzytkownik u : uzList) {
            Object[] row = new Object[8];
            row[0] = false;
            row[1] = u.getId();
            row[2] = u.getImie();
            row[3] = u.getNazwisko();
            row[4] = u.getDataUrodzenia() != null ? u.getDataUrodzenia().format(dateFormatter) : "Brak";
            row[5] = u.getDzialPracownikow() != null ? u.getDzialPracownikow().getNazwa() : "Brak";
            row[6] = u.getLogin();
            row[7] = u.getInicjal();
            model.addRow(row);
        }

        JTable table = new JTable(model);
        centerTableText(table);
        table.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(table);
        tableMap.put("Użytkownik", scrollPane);
    }

    public void createZlecenieTable() {
        String[] columns = {"Wybierz", "ID", "Brygada", "Plan", "Data utworzenia", "Data realizacji", "Data zakończenia"};

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public Class<?> getColumnClass(int col) {
                if (col == 0) return Boolean.class;
                if (col == 1) return Integer.class;
                return String.class;
            }

            @Override
            public boolean isCellEditable(int row, int col) {
                return col == 0;
            }
        };
        ZlecenieService zs = ZlecenieService.getInstance();
        for (Zlecenie z : zs.getAll()) {
            Object[] row = new Object[7];
            row[0] = false;
            row[1] = z.getId();
            row[2] = z.getBrygada() != null ? z.getBrygada().getNazwa() : "Brak";
            row[3] = z.getPlan() != null ? z.getPlan().toString() : "Brak";
            row[4] = z.getDataUtworzenia() != null ? z.getDataUtworzenia().format(dateTimeFormatter) : "Brak";
            row[5] = z.getDataRozpoczecia() != null ? z.getDataRozpoczecia().format(dateTimeFormatter) : "Brak";
            row[6] = z.getDataZakonczenia() != null ? z.getDataZakonczenia().format(dateTimeFormatter) : "Brak";
            model.addRow(row);
        }

        JTable table = new JTable(model);
        centerTableText(table);
        table.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(table);
        tableMap.put("Zlecenie", scrollPane);
    }
}
