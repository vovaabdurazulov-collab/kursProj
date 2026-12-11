package ui.game;

import model.User;

import javax.swing.*;
import java.awt.*;

public class GamePanel extends JPanel {

    private final User user;

    public GamePanel(User user) {

        this.user = user;

        setLayout(new BorderLayout());
        setBackground(new Color(20, 25, 40));

        JLabel title = new JLabel(
                "ИГРОВОЙ МИР",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(Color.WHITE);

        add(title, BorderLayout.NORTH);

        JLabel welcome = new JLabel(
                "Добро пожаловать в игру, " + user.getUsername() + "!",
                SwingConstants.CENTER
        );

        welcome.setFont(new Font("Arial", Font.PLAIN, 18));
        welcome.setForeground(Color.WHITE);

        add(welcome, BorderLayout.CENTER);
    }
}