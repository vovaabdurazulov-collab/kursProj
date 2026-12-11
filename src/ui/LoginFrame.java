package ui;

import model.User;
import service.AuthService;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField loginField;
    private JPasswordField passwordField;

    private final AuthService authService = new AuthService();

    private final Color BACKGROUND = new Color(20, 25, 40);
    private final Color PANEL = new Color(30, 38, 60);
    private final Color BLUE = new Color(65, 120, 230);

    public LoginFrame() {

        setTitle("Авторизация");
        setSize(450, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel main = new JPanel();
        main.setBackground(BACKGROUND);
        main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
        main.setBorder(
                BorderFactory.createEmptyBorder(35, 45, 35, 45)
        );

        JLabel title = new JLabel("Добро пожаловать!");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Войдите в свой аккаунт");
        subtitle.setForeground(Color.LIGHT_GRAY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        loginField = new JTextField();
        passwordField = new JPasswordField();

        styleField(loginField, "Логин");
        styleField(passwordField, "Пароль");

        JButton loginButton = new JButton("ВОЙТИ");
        styleButton(loginButton);

        JButton registerButton =
                new JButton("Создать аккаунт");

        registerButton.setForeground(Color.WHITE);
        registerButton.setBackground(PANEL);
        registerButton.setFocusPainted(false);
        registerButton.setBorderPainted(false);
        registerButton.setMaximumSize(new Dimension(350, 42));
        registerButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        loginButton.addActionListener(e -> login());

        registerButton.addActionListener(e -> {
            new RegisterFrame().setVisible(true);
            dispose();
        });

        main.add(title);
        main.add(Box.createVerticalStrut(10));
        main.add(subtitle);
        main.add(Box.createVerticalStrut(35));
        main.add(loginField);
        main.add(Box.createVerticalStrut(15));
        main.add(passwordField);
        main.add(Box.createVerticalStrut(25));
        main.add(loginButton);
        main.add(Box.createVerticalStrut(12));
        main.add(registerButton);

        add(main);
    }

    private void styleField(JTextField field, String name) {

        field.setMaximumSize(new Dimension(350, 48));
        field.setBackground(PANEL);
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setFont(new Font("Arial", Font.PLAIN, 16));
        field.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(
                        new Color(70, 85, 115)
                ),
                name,
                0, 0,
                new Font("Arial", Font.PLAIN, 12),
                Color.LIGHT_GRAY
        ));
        field.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    private void styleButton(JButton button) {

        button.setMaximumSize(new Dimension(350, 48));
        button.setBackground(BLUE);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 15));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    private void login() {

        String login = loginField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (login.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Заполните все поля!"
            );
            return;
        }

        try {
            User user = authService.login(login, password);

            if (user != null) {

                /*JOptionPane.showMessageDialog(
                        this, "Авторизация успешна!"
                );
                */
                new MainFrame(user).setVisible(true);
                dispose();

            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Неверный логин или пароль!",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Ошибка базы данных: " + ex.getMessage()
            );
        } finally {
            passwordField.setText("");
        }
    }
}