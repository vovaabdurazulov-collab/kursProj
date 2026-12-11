
package ui;

import model.User;
import service.AccountService;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class AccountSettingsPanel extends JPanel {

    private final User user;
    private final Runnable onAccountUpdated;
    private final AccountService accountService = new AccountService();

    private final Color BACKGROUND = new Color(20, 25, 40);
    private final Color SIDEBAR = new Color(27, 34, 52);
    private final Color BLUE = new Color(65, 120, 230);

    private JTextField usernameField;
    private JTextField loginField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;

    public AccountSettingsPanel(User user, Runnable onAccountUpdated) {

        this.user = user;
        this.onAccountUpdated = onAccountUpdated;

        setLayout(new BorderLayout());
        setBackground(BACKGROUND);

        createInterface();
    }

    private void createInterface() {

        JPanel main = new JPanel();
        main.setBackground(BACKGROUND);
        main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));

        main.setPreferredSize(new Dimension(500, 620));
        main.setMaximumSize(new Dimension(500, 620));

        main.setBorder(
                BorderFactory.createEmptyBorder(35, 40, 30, 40)
        );

        JLabel title = new JLabel("Настройки аккаунта");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel description = new JLabel(
                "Изменение личных данных и пароля"
        );
        description.setForeground(Color.GRAY);
        description.setFont(new Font("Arial", Font.PLAIN, 14));
        description.setAlignmentX(Component.CENTER_ALIGNMENT);

        main.add(title);
        main.add(Box.createVerticalStrut(10));
        main.add(description);
        main.add(Box.createVerticalStrut(30));

        // Имя пользователя
        addLabel(main, "Имя пользователя");

        usernameField = new JTextField(user.getUsername());
        styleField(usernameField);
        main.add(usernameField);

        main.add(Box.createVerticalStrut(18));

        // Логин
        addLabel(main, "Логин");

        loginField = new JTextField(user.getLogin());
        styleField(loginField);
        main.add(loginField);

        main.add(Box.createVerticalStrut(18));

        // Роль
        addLabel(main, "Ваша роль");

        JTextField roleField = new JTextField(user.getRole());
        roleField.setEditable(false);
        styleField(roleField);
        main.add(roleField);

        main.add(Box.createVerticalStrut(25));

        // Новый пароль
        addLabel(main, "Новый пароль");

        passwordField = new JPasswordField();
        styleField(passwordField);
        main.add(passwordField);

        main.add(Box.createVerticalStrut(18));

        // Подтверждение пароля
        addLabel(main, "Подтверждение нового пароля");

        confirmPasswordField = new JPasswordField();
        styleField(confirmPasswordField);
        main.add(confirmPasswordField);

        main.add(Box.createVerticalStrut(8));

        JLabel hint = new JLabel(
                "Оставьте оба поля пароля пустыми, если не хотите его менять."
        );
        hint.setForeground(Color.GRAY);
        hint.setFont(new Font("Arial", Font.PLAIN, 11));
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);

        main.add(hint);
        main.add(Box.createVerticalStrut(25));

        JButton saveButton = new JButton("СОХРАНИТЬ ИЗМЕНЕНИЯ");

        saveButton.setBackground(BLUE);
        saveButton.setForeground(Color.WHITE);
        saveButton.setFont(new Font("Arial", Font.BOLD, 14));
        saveButton.setFocusPainted(false);
        saveButton.setBorderPainted(false);

        saveButton.setPreferredSize(new Dimension(250, 45));
        saveButton.setMaximumSize(new Dimension(250, 45));
        saveButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        saveButton.addActionListener(e -> saveChanges());

        main.add(saveButton);

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.anchor = GridBagConstraints.CENTER;

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(BACKGROUND);

        wrapper.add(main, gbc);

        JScrollPane scrollPane = new JScrollPane(wrapper);

        scrollPane.setBorder(null);
        scrollPane.setBackground(BACKGROUND);
        scrollPane.getViewport().setBackground(BACKGROUND);

        scrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);
    }

    private void addLabel(JPanel panel, String text) {

        JLabel label = new JLabel(text);

        label.setForeground(Color.WHITE);
        label.setFont(new Font("Arial", Font.BOLD, 13));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(label);
        panel.add(Box.createVerticalStrut(8));
    }

    private void styleField(JTextField field) {

        field.setMaximumSize(new Dimension(450, 42));
        field.setPreferredSize(new Dimension(450, 42));

        field.setBackground(SIDEBAR);
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);

        field.setFont(new Font("Arial", Font.PLAIN, 14));

        field.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(60, 75, 105)
                        ),
                        BorderFactory.createEmptyBorder(
                                8, 12, 8, 12
                        )
                )
        );
    }

    private void saveChanges() {

        String username = usernameField.getText().trim();
        String login = loginField.getText().trim();

        String password = new String(
                passwordField.getPassword()
        );

        String confirmPassword = new String(
                confirmPasswordField.getPassword()
        );

        if (username.isEmpty() || login.isEmpty()) {

            showError("Заполните имя пользователя и логин!");
            return;
        }

        if (!password.equals(confirmPassword)) {

            showError("Пароли не совпадают!");
            return;
        }

        if (!password.isEmpty() && password.length() < 8) {

            showError("Пароль должен содержать минимум 8 символов!");
            return;
        }

        try {

            boolean success = accountService.updateAccount(
                    user,
                    username,
                    login,
                    password
            );

            if (success) {

                JOptionPane.showMessageDialog(
                        this,
                        "Данные аккаунта успешно обновлены!",
                        "Успешно",
                        JOptionPane.INFORMATION_MESSAGE
                );

                passwordField.setText("");
                confirmPasswordField.setText("");

                if (onAccountUpdated != null) {
                    onAccountUpdated.run();
                }

            } else {

                showError(
                        "Не удалось обновить данные. " +
                                "Возможно, логин уже занят или данные некорректны."
                );
            }

        } catch (SQLException ex) {

            showError(
                    "Ошибка базы данных: " + ex.getMessage()
            );
        }
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Ошибка",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
