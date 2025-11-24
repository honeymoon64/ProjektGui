import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Map;

public class MainPanel extends JPanel {


    private TableStorage newTable;

    public MainPanel() {
        setLayout(new BorderLayout());
        newTable = new TableStorage();

        newTable.createDzialPracownikowTable();
        newTable.createBrygadaTable();
        newTable.createBrygadzistaTable();
        newTable.createPracaTable();
        newTable.createPracownikTable();
        newTable.createZlecenieTable();
        newTable.createUzytkownikTable();

        setTable("Dział Pracowników");
    }

    public void setTable(String key) {
        removeAll();
        JScrollPane scrollPane = newTable.getTableMap().get(key);
        if (scrollPane != null) {
            add(scrollPane, BorderLayout.CENTER);
        } else {
            add(new JLabel("Brak tabeli dla: " + key), BorderLayout.CENTER);
        }
        revalidate();
        repaint();
    }

    public JTable getCurrentTable() {
        if (getComponentCount() > 0 && getComponent(0) instanceof JScrollPane scrollPane) {
            return (JTable) scrollPane.getViewport().getView();
        }
        return null;
    }

    public DefaultTableModel getCurrentTableModel() {
        JTable table = getCurrentTable();
        if (table != null) {
            return (DefaultTableModel) table.getModel();
        }
        return null;
    }

    public Map<String, JScrollPane> getTableMap() {
        return newTable.getTableMap();
    }


}