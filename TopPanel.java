import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

public class TopPanel extends JPanel {

    private JButton btnDodaj, btnEdytuj, btnUsun;
    private JLabel statusLabel;
    private JLabel welcomeLabel;
    private TopPanelActionHandler currentHandler;
    private final List<JButton> extraButtons = new ArrayList<>();
    private final JPanel buttonsPanel;

    public TopPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(200, 220, 240));
        setBorder(BorderFactory.createEmptyBorder(0, 20, 5, 20));

        buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonsPanel.setBackground(Color.WHITE);
        buttonsPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));
        buttonsPanel.setPreferredSize(new Dimension(1, 40));

        btnDodaj = createButton("Dodaj", e -> {
            if (currentHandler != null) currentHandler.onDodaj();
        });
        btnEdytuj = createButton("Edytuj", e -> {
            if (currentHandler != null) currentHandler.onEdytuj();
        });
        btnUsun = createButton("Usuń", e -> {
            if (currentHandler != null) currentHandler.onUsun();
        });

        buttonsPanel.add(btnDodaj);
        buttonsPanel.add(btnEdytuj);
        buttonsPanel.add(btnUsun);

        JPanel labelsPanel = new JPanel(new BorderLayout());
        labelsPanel.setBackground(new Color(200, 220, 240));
        labelsPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));
        statusLabel = new JLabel("");
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusLabel.setFont(new Font("Verdana", Font.BOLD, 20));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 50, 0, 5));
        statusLabel.setBackground(new Color(200, 220, 240));
        statusLabel.setOpaque(true);
        labelsPanel.add(statusLabel, BorderLayout.CENTER);

        welcomeLabel = new JLabel("Witaj, Admin!");
        welcomeLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        welcomeLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.BLACK),
                BorderFactory.createEmptyBorder(2, 5, 2, 5)
        ));
        welcomeLabel.setFont(welcomeLabel.getFont().deriveFont(Font.BOLD, 15f));
        welcomeLabel.setBackground(new Color(220, 220, 220));
        welcomeLabel.setOpaque(true);
        labelsPanel.add(welcomeLabel, BorderLayout.EAST);


        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.setBackground(new Color(200, 220, 240));
        buttonsPanel.setBackground(new Color(200, 220, 240));

        topContainer.add(labelsPanel, BorderLayout.NORTH);
        topContainer.add(buttonsPanel, BorderLayout.SOUTH);


        add(topContainer, BorderLayout.NORTH);

    }

    private JButton createButton(String text, ActionListener listener) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(100, 35));
        button.setBackground(new Color(144, 238, 144));
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        button.setOpaque(true);
        button.setActionCommand(text);
        button.addActionListener(listener);
        return button;
    }


    public void addExtraButton(String text, ActionListener listener) {
        JButton button = createButton(text, listener);
        extraButtons.add(button);
        buttonsPanel.add(button);
        revalidate();
        repaint();
    }

    public void clearExtraButtons() {
        for (JButton button : extraButtons) {
            buttonsPanel.remove(button);
        }
        extraButtons.clear();
        revalidate();
        repaint();
    }

    public void setHandler(TopPanelActionHandler handler) {
        this.currentHandler = handler;

    }

    public void setStatusText(String text) {
        statusLabel.setText(text);
    }

    public void setWelcomeText(String initials) {
        welcomeLabel.setText("Witaj, " + initials + "!");
    }
}
