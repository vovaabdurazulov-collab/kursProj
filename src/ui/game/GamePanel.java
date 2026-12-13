
package ui.game;

import model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;


public class GamePanel extends JPanel {

    private final User user;

    private final CardLayout cardLayout;
    private final JPanel screens;

    private final List<BasePanel> panels = new ArrayList<>();

    public GamePanel(User user) {
        this.user = user;

        setLayout(new BorderLayout());
        setBackground(new Color(10, 16, 29));

        // Боковое меню
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(new Color(16, 26, 44));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(25, 15, 20, 15));

        JLabel logo = new JLabel("GALAXY");
        logo.setFont(new Font("Arial", Font.BOLD, 27));
        logo.setForeground(new Color(65, 200, 255));

        JLabel subtitle = new JLabel("COMMAND CENTER");
        subtitle.setFont(new Font("Arial", Font.BOLD, 10));
        subtitle.setForeground(Color.GRAY);

        sidebar.add(logo);
        sidebar.add(subtitle);
        sidebar.add(Box.createVerticalStrut(40));

        // Центральная область
        cardLayout = new CardLayout();
        screens = new JPanel(cardLayout);
        screens.setBackground(new Color(13, 20, 35));

        JPanel base = createDashboard();

        BuildingsPanel buildings = new BuildingsPanel(user.getId());
        ResearchPanel research = new ResearchPanel(user.getId());

        panels.add(buildings);
        panels.add(research);

        screens.add(base, "BASE");
        screens.add(buildings, "BUILDINGS");
        screens.add(research, "RESEARCH");

        add(sidebar, BorderLayout.WEST);
        add(screens, BorderLayout.CENTER);

        addMenuButton(sidebar, "⌂  ГЛАВНАЯ БАЗА", "BASE");
        addMenuButton(sidebar, "⚒  СТРОИТЕЛЬСТВО", "BUILDINGS");
        addMenuButton(sidebar, "⌘  ИССЛЕДОВАНИЯ", "RESEARCH");

        sidebar.add(Box.createVerticalGlue());

        JLabel player = new JLabel("КОМАНДИР");
        player.setForeground(Color.GRAY);

        JLabel username = new JLabel(user.getUsername());
        username.setForeground(Color.WHITE);
        username.setFont(new Font("Arial", Font.BOLD, 15));

        sidebar.add(player);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(username);

        showScreen("BASE");
    }

    private void addMenuButton(
            JPanel sidebar,
            String text,
            String screen
    ) {
        JButton button = new JButton(text);

        button.setMaximumSize(new Dimension(190, 45));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.setBackground(new Color(58, 93, 142));
        button.setForeground(new Color(10, 10, 10));
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        button.addActionListener(e -> showScreen(screen));

        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(10));
    }

    private void showScreen(String screen) {
        cardLayout.show(screens, screen);

        for (BasePanel panel : panels) {
            if (panel == screens.getComponent(1)
                    && "BUILDINGS".equals(screen)) {
                panel.startPanel();
            } else if (panel == screens.getComponent(2)
                    && "RESEARCH".equals(screen)) {
                panel.startPanel();
            } else {
                panel.stopPanel();
            }
        }
    }

    private JPanel createDashboard() {
        JPanel dashboard = new JPanel(new BorderLayout(20, 20));
        dashboard.setBackground(new Color(13, 20, 35));
        dashboard.setBorder(new EmptyBorder(30, 30, 30, 30));

        JLabel title = new JLabel("ОРБИТАЛЬНАЯ КОЛОНИЯ");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 27));

        JLabel welcome = new JLabel(
                "Добро пожаловать, командир " + user.getUsername()
        );
        welcome.setForeground(new Color(130, 165, 200));

        JPanel heading = new JPanel(new GridLayout(2, 1, 5, 5));
        heading.setOpaque(false);
        heading.add(title);
        heading.add(welcome);

        dashboard.add(heading, BorderLayout.NORTH);

        JPanel sectors = new JPanel(new GridLayout(3, 3, 15, 15));
        sectors.setOpaque(false);

        String[] names = {
                "ГЛАВНЫЙ СЕРВЕР",
                "ЭНЕРГОСТАНЦИЯ",
                "ЦЕНТР ДАННЫХ",
                "МЕТАЛЛУРГИЧЕСКИЙ ЗАВОД",
                "ЛАБОРАТОРИЯ",
                "ОБОРОННАЯ БАШНЯ",
                "ОРБИТАЛЬНЫЙ ДОК",
                "СПУТНИКОВЫЙ УЗЕЛ",
                "СВОБОДНЫЙ СЕКТОР"
        };

        String[] icons = {
                "⌂", "⚡", "◈",
                "◆", "⌘", "🛡",
                "🚀", "🛰", "+"
        };

        for (int i = 0; i < names.length; i++) {
            JPanel tile = new JPanel(new BorderLayout(5, 10));
            tile.setBackground(new Color(26, 40, 62));
            tile.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(
                            new Color(48, 75, 105), 1
                    ),
                    new EmptyBorder(15, 15, 15, 15)
            ));

            JLabel icon = new JLabel(icons[i], SwingConstants.CENTER);
            icon.setForeground(new Color(65, 200, 255));
            icon.setFont(new Font("Arial", Font.BOLD, 36));

            JLabel name = new JLabel(names[i], SwingConstants.CENTER);
            name.setForeground(Color.WHITE);
            name.setFont(new Font("Arial", Font.BOLD, 11));

            tile.add(icon, BorderLayout.CENTER);
            tile.add(name, BorderLayout.SOUTH);

            sectors.add(tile);
        }

        dashboard.add(sectors, BorderLayout.CENTER);

        return dashboard;
    }

    public void stopGame() {
        for (BasePanel panel : panels) {
            panel.stopPanel();
        }
    }
}
