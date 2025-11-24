import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class LeftPanel extends JPanel {

    public LeftPanel(ActionListener listener) {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(180, 0));
        setBackground(new Color(200, 220, 240));
        JPanel innerPanel = new JPanel();
        innerPanel.setLayout(new BoxLayout(innerPanel, BoxLayout.Y_AXIS));
        innerPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
        innerPanel.setBackground(Color.WHITE);

        JButton btnChat = createButton("Chat", listener);
        btnChat.setBackground(new Color(47, 79, 79));
        btnChat.setForeground(Color.WHITE);
        btnChat.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        innerPanel.add(btnChat);
        innerPanel.add(Box.createVerticalStrut(10));
        innerPanel.add(createButton("Dział Pracowników", listener));
        innerPanel.add(Box.createVerticalStrut(10));
        innerPanel.add(createButton("Brygada", listener));
        innerPanel.add(Box.createVerticalStrut(10));
        innerPanel.add(createButton("Brygadzista", listener));
        innerPanel.add(Box.createVerticalStrut(10));
        innerPanel.add(createButton("Pracownik", listener));
        innerPanel.add(Box.createVerticalStrut(10));
        innerPanel.add(createButton("Praca", listener));
        innerPanel.add(Box.createVerticalStrut(10));
        innerPanel.add(createButton("Użytkownik", listener));
        innerPanel.add(Box.createVerticalStrut(10));
        innerPanel.add(createButton("Zlecenie", listener));

        innerPanel.add(Box.createVerticalGlue());

        innerPanel.add(Box.createVerticalStrut(20));
        JButton btnWyloguj = createButton("Wyloguj", listener);
        btnWyloguj.setBackground(Color.RED);
        btnWyloguj.setForeground(Color.BLACK);
        innerPanel.add(btnWyloguj);
        innerPanel.setBackground(new Color(200, 220, 240));
        add(innerPanel, BorderLayout.CENTER);
    }

    private JButton createButton(String text, ActionListener listener) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setFocusPainted(false);
        button.setActionCommand(text);
        button.addActionListener(listener);

        button.setBackground(new Color(30, 144, 255));
        button.setForeground(Color.BLACK);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));

        Dimension buttonSize = new Dimension(140, 40);
        button.setPreferredSize(buttonSize);
        button.setMaximumSize(buttonSize);
        button.setMinimumSize(buttonSize);


        return button;
    }
}
