package ui;

import model.User;
import service.UserStatusService;
import ui.game.GamePanel;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private final User user;
    private final UserStatusService statusService =
            new UserStatusService();

    private Timer heartbeatTimer;


    private final Color BACKGROUND = new Color(20, 25, 40);
    private final Color SIDEBAR = new Color(27, 34, 52);
    private final Color BLUE = new Color(65, 120, 230);

    private JPanel contentPanel;

    private JLabel profileLabel;

    public MainFrame(User user) {

        this.user = user;

        statusService.setOnline(user);
        startHeartbeat();

        setTitle("Programming Reference");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new java.awt.event.WindowAdapter() {

            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                logout();
            }
        });


        createInterface();
    }

    private void createInterface() {

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND);

        // Верхняя панель
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(SIDEBAR);
        header.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        JLabel title = new JLabel("PROGRAMMING REFERENCE");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(Color.WHITE);

        profileLabel = new JLabel(
                user.getUsername() + "  |  " + user.getRole()
        );

        profileLabel.setFont(new Font("Arial", Font.BOLD, 14));
        profileLabel.setForeground(new Color(120, 180, 255));

        header.add(title, BorderLayout.WEST);
        header.add(profileLabel, BorderLayout.EAST);

        // Боковая панель
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBackground(SIDEBAR);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(
                BorderFactory.createEmptyBorder(25, 15, 20, 15)
        );

        JLabel menuTitle = new JLabel("МЕНЮ");
        menuTitle.setForeground(Color.GRAY);
        menuTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(menuTitle);
        sidebar.add(Box.createVerticalStrut(20));

        addRoleButtons(sidebar);

        sidebar.add(Box.createVerticalGlue());

        JButton logoutButton = createButton("Выйти из аккаунта");

        logoutButton.addActionListener(e -> {

            if (heartbeatTimer != null) {
                heartbeatTimer.stop();
            }

            statusService.setOffline(user);

            dispose();

            new LoginFrame().setVisible(true);
        });

        sidebar.add(logoutButton);

        // Центральная область
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(BACKGROUND);

        showWelcome();

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(sidebar, BorderLayout.WEST);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        setContentPane(mainPanel);
    }

    private void addRoleButtons(JPanel sidebar) {

        switch (user.getRole()) {

            case "ADMIN":

                addMenuButton(sidebar, "Главная", this::showWelcome);

                addMenuButton(sidebar, "Пользователи",
                        this::showUserManagement);

                addMenuButton(sidebar, "Справочник",
                        this::showLanguageManagement);
                addMenuButton(sidebar, "Глобальный чат",
                        this::showGlobalChat);
                addMenuButton(sidebar, "Личные сообщения",
                        this::showPrivateChats);
                addMenuButton(sidebar, "Мой аккаунт",
                        this::showAccountSettings);

                break;

            case "EDITOR":

                addMenuButton(sidebar, "Главная", this::showWelcome);

                addMenuButton(sidebar, "Справочник",
                        this::showLanguageManagement);
                addMenuButton(sidebar, "Глобальный чат",
                        this::showGlobalChat);
                addMenuButton(sidebar, "Личные сообщения",
                        this::showPrivateChats);
                addMenuButton(sidebar, "Мой аккаунт",
                        this::showAccountSettings);


                break;

            case "USER":

                addMenuButton(sidebar, "Главная", this::showWelcome);

                addMenuButton(sidebar, "Справочник",
                        this::showLanguageManagement);
                addMenuButton(sidebar, "Глобальный чат",
                        this::showGlobalChat);
                addMenuButton(sidebar, "Личные сообщения",
                        this::showPrivateChats);

                addMenuButton(sidebar, "Мой аккаунт",
                        this::showAccountSettings);
                break;

            default:

                JOptionPane.showMessageDialog(
                        this, "Неизвестная роль пользователя!"
                );
        }
    }

    private void addMenuButton(
            JPanel sidebar,
            String text,
            Runnable action) {

        JButton button = createButton(text);

        button.addActionListener(e -> action.run());

        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(10));
    }

    private JButton createButton(String text) {

        JButton button = new JButton(text) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                Color color = getBackground();

                if (getModel().isPressed()) {
                    color = new Color(35, 90, 180);
                } else if (getModel().isRollover()) {
                    color = new Color(65, 120, 200);
                }

                g2.setColor(color);

                g2.fillRoundRect(
                        0, 0,
                        getWidth(),
                        getHeight(),
                        18, 18
                );

                g2.dispose();

                super.paintComponent(g);
            }
        };

        button.setMaximumSize(new Dimension(210, 45));
        button.setPreferredSize(new Dimension(210, 45));

        button.setBackground(new Color(40, 50, 75));
        button.setForeground(Color.WHITE);

        button.setFont(new Font("Arial", Font.BOLD, 13));

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);

        button.setBorder(
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        );

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        button.setRolloverEnabled(true);

        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        return button;
    }


    private void showWelcome() {

        contentPanel.removeAll();

        contentPanel.add(
                new NewsPanel(user),
                BorderLayout.CENTER
        );

        contentPanel.revalidate();
        contentPanel.repaint();
    }


    private void showMessage(String message) {

        JOptionPane.showMessageDialog(
                this,
                message + "\nЭтот раздел будет реализован на следующем этапе.",
                "Programming Reference",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void showUserManagement() {

        contentPanel.removeAll();

        contentPanel.add(
                new UserManagementPanel(user),
                BorderLayout.CENTER
        );

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showLanguageManagement() {

        contentPanel.removeAll();

        contentPanel.add(
                new LanguageManagementPanel(user),
                BorderLayout.CENTER
        );

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showGlobalChat() {

        contentPanel.removeAll();

        contentPanel.add(
                new GlobalChatPanel(user),
                BorderLayout.CENTER
        );

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void startHeartbeat() {

        heartbeatTimer = new Timer(30000, e -> {
            statusService.updateActivity(user);
        });

        heartbeatTimer.start();
    }

    private void showPrivateChats() {

        contentPanel.removeAll();

        contentPanel.add(
                new PrivateChatPanel(user),
                BorderLayout.CENTER
        );

        contentPanel.revalidate();
        contentPanel.repaint();
    }


    private void showAccountSettings() {

        contentPanel.removeAll();

        contentPanel.add(
                new AccountSettingsPanel(user, this::refreshProfile),
                BorderLayout.CENTER
        );

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void refreshProfile() {

        profileLabel.setText(
                user.getUsername() + "  |  " + user.getRole()
        );

        profileLabel.revalidate();
        profileLabel.repaint();
    }

    private void showGame() {

        contentPanel.removeAll();

        contentPanel.add(
                new GamePanel(user),
                BorderLayout.CENTER
        );

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void logout() {

        if (heartbeatTimer != null) {
            heartbeatTimer.stop();
        }

        statusService.setOffline(user);

        dispose();
        System.exit(0);


    }
}