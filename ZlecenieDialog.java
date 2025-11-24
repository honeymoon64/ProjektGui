import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;

public class ZlecenieDialog extends JDialog {
    private JComboBox<Brygada> brygadaCombo;
    private JComboBox<Plan> planCombo;
    private JComboBox<Integer> comboDzien, comboMiesiac, comboRok, comboGodzina, comboMinuta;
    private JButton saveButton;
    private JButton cancelButton;

    private boolean saved = false;
    private Zlecenie zlecenie;
    private final ZlecenieService service;

    public ZlecenieDialog(Window owner, ZlecenieService service, Zlecenie zlecenie) {
        super(owner, "Formularz Zlecenia", ModalityType.APPLICATION_MODAL);
        this.service = service;
        this.zlecenie = zlecenie;

        initComponents();
        setupPlanCombo();
        loadData();
        setupListeners();

        pack();
        setLocationRelativeTo(owner);
    }

    private void initComponents() {
        BrygadaService bss = BrygadaService.getInstance();
        brygadaCombo = new JComboBox<>(bss.getAll().toArray(new Brygada[0]));
        planCombo = new JComboBox<>();

        comboDzien = new JComboBox<>();
        comboMiesiac = new JComboBox<>();
        comboRok = new JComboBox<>();
        comboGodzina = new JComboBox<>();
        comboMinuta = new JComboBox<>();

        for (int i = 1; i <= 31; i++) comboDzien.addItem(i);
        for (int i = 1; i <= 12; i++) comboMiesiac.addItem(i);
        for (int i = 2025; i <= 2030; i++) comboRok.addItem(i);
        for (int i = 0; i < 24; i++) comboGodzina.addItem(i);
        for (int i = 0; i < 60; i++) comboMinuta.addItem(i);

        saveButton = new JButton("Zapisz");
        cancelButton = new JButton("Anuluj");

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Brygada:"), gbc);
        gbc.gridx = 1;
        panel.add(brygadaCombo, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Plan:"), gbc);
        gbc.gridx = 1;
        panel.add(planCombo, gbc);


        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Data realizacji:"), gbc);

        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        datePanel.add(comboDzien);
        datePanel.add(new JLabel("/"));
        datePanel.add(comboMiesiac);
        datePanel.add(new JLabel("/"));
        datePanel.add(comboRok);
        datePanel.add(new JLabel("  "));
        datePanel.add(comboGodzina);
        datePanel.add(new JLabel(":"));
        datePanel.add(comboMinuta);

        gbc.gridx = 1;
        panel.add(datePanel, gbc);


        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        panel.add(buttonPanel, gbc);

        add(panel);
    }

    private void setupPlanCombo() {
        if (zlecenie == null) {
            planCombo.setModel(new DefaultComboBoxModel<>(new Plan[]{
                    Plan.Planowane,
                    Plan.Nieplanowane
            }));
        } else {
            planCombo.setModel(new DefaultComboBoxModel<>(new Plan[]{zlecenie.getPlan()}));
            planCombo.setSelectedItem(zlecenie.getPlan());
        }
    }

    private void loadData() {
        if (zlecenie != null) {
            brygadaCombo.setSelectedItem(zlecenie.getBrygada());
            planCombo.setSelectedItem(zlecenie.getPlan());

            LocalDateTime data = zlecenie.getDataRozpoczecia();
            if (data != null) {
                comboDzien.setSelectedItem(data.getDayOfMonth());
                comboMiesiac.setSelectedItem(data.getMonthValue());
                comboRok.setSelectedItem(data.getYear());
                comboGodzina.setSelectedItem(data.getHour());
                comboMinuta.setSelectedItem(data.getMinute());
            }
        }
    }

    private void setupListeners() {
        saveButton.addActionListener(e -> {
            Brygada brygada = (Brygada) brygadaCombo.getSelectedItem();
            Plan wybranyPlan = (Plan) planCombo.getSelectedItem();

            if (brygada == null || wybranyPlan == null) {
                JOptionPane.showMessageDialog(this, "Wypełnij wszystkie pola.", "Błąd", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int dzien = (int) comboDzien.getSelectedItem();
            int miesiac = (int) comboMiesiac.getSelectedItem();
            int rok = (int) comboRok.getSelectedItem();
            int godzina = (int) comboGodzina.getSelectedItem();
            int minuta = (int) comboMinuta.getSelectedItem();

            LocalDateTime dataRozpoczecia;
            try {
                dataRozpoczecia = LocalDateTime.of(rok, miesiac, dzien, godzina, minuta);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Niepoprawna data!", "Błąd", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (zlecenie == null) {

                zlecenie = service.add(brygada, wybranyPlan, dataRozpoczecia);
            } else {

                zlecenie.setBrygada(brygada);
                zlecenie.setPlan(wybranyPlan);
            }

            zlecenie.setDataRozpoczecia(dataRozpoczecia);


            service.update(zlecenie);

            saved = true;
            dispose();
        });

        cancelButton.addActionListener(e -> {
            saved = false;
            dispose();
        });
    }

    public boolean isSaved() {
        return saved;
    }

    public Zlecenie getZlecenie() {
        return zlecenie;
    }
}
