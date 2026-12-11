package ui;

import service.AuthService;

import javax.swing.*;
import java.awt.*;

public class RegisterFrame extends JFrame {

    private JTextField usernameField;
    private JTextField loginField;
    private JPasswordField passwordField;
    private JPasswordField confirmField;

    private final AuthService authService = new AuthService();

    private final Color BACKGROUND = new Color(20, 25, 40);
    private final Color PANEL = new Color(30, 38, 60);
    private final Color BLUE = new Color(65, 120, 230);

    public RegisterFrame() {

        setTitle("Регистрация");
        setSize(450, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel main = new JPanel();
        main.setBackground(BACKGROUND);
        main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
        main.setBorder(
                BorderFactory.createEmptyBorder(30, 45, 30, 45)
        );

        JLabel title = new JLabel("Создать аккаунт");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        usernameField = new JTextField();
        loginField = new JTextField();
        passwordField = new JPasswordField();
        confirmField = new JPasswordField();

        styleField(usernameField, "Ваше имя");
        styleField(loginField, "Логин");
        styleField(passwordField, "Пароль");
        styleField(confirmField, "Повторите пароль");

        JButton registerButton = new JButton("ЗАРЕГИСТРИРОВАТЬСЯ");
        styleButton(registerButton);

        JButton backButton = new JButton("Назад ко входу");
        backButton.setForeground(Color.WHITE);
        backButton.setBackground(PANEL);
        backButton.setFocusPainted(false);
        backButton.setBorderPainted(false);
        backButton.setMaximumSize(new Dimension(350, 42));
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        registerButton.addActionListener(e -> register());

        backButton.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        main.add(title);
        main.add(Box.createVerticalStrut(30));
        main.add(usernameField);
        main.add(Box.createVerticalStrut(13));
        main.add(loginField);
        main.add(Box.createVerticalStrut(13));
        main.add(passwordField);
        main.add(Box.createVerticalStrut(13));
        main.add(confirmField);
        main.add(Box.createVerticalStrut(25));
        main.add(registerButton);
        main.add(Box.createVerticalStrut(12));
        main.add(backButton);

        add(main);
    }

    private void styleField(JTextField field, String name) {

        field.setMaximumSize(new Dimension(350, 48));
        field.setBackground(PANEL);
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setFont(new Font("Arial", Font.PLAIN, 15));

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
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    private void register() {

        String username = usernameField.getText().trim();
        String login = loginField.getText().trim();

        String password =
                new String(passwordField.getPassword());

        String confirm =
                new String(confirmField.getPassword());

        if (username.isEmpty() || login.isEmpty() ||
                password.isEmpty() || confirm.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this, "Заполните все поля!"
            );
            return;
        }

        if (!password.equals(confirm)) {
            JOptionPane.showMessageDialog(
                    this, "Пароли не совпадают!"
            );
            return;
        }

        try {

            boolean success = authService.register(
                    username, login, password
            );

            if (success) {

                JOptionPane.showMessageDialog(
                        this,
                        "Регистрация успешно завершена!"
                );

                new LoginFrame().setVisible(true);
                dispose();

            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Проверьте данные. Логин может быть занят, " +
                                "либо пароль или логин не соответствуют требованиям."
                );
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Ошибка: " + ex.getMessage()
            );
        } finally {
            passwordField.setText("");
            confirmField.setText("");
        }
    }
}