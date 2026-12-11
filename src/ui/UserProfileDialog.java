
package ui;

import model.User;
import service.UserProfileService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class UserProfileDialog extends JDialog {

    private final UserProfileService service = new UserProfileService();
    private final int userId;

    private final Color BACKGROUND = new Color(17, 24, 39);
    private final Color PANEL = new Color(30, 41, 59);
    private final Color BLUE = new Color(59, 130, 246);
    private final Color TEXT = new Color(241, 245, 249);
    private final Color MUTED = new Color(148, 163, 184);
    private final Color GREEN = new Color(34, 197, 94);
    private final Color RED = new Color(239, 68, 68);

    public UserProfileDialog(Window owner, int userId) {

        super(owner, "Профиль пользователя",
                ModalityType.APPLICATION_MODAL);

        this.userId = userId;

        setSize(460, 510);
        setMinimumSize(new Dimension(460, 510));
        setLocationRelativeTo(owner);
        setResizable(false);

        createInterface();
        loadProfile();
    }

    private void createInterface() {

        JPanel main = new JPanel();
        main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
        main.setBackground(BACKGROUND);
        main.setBorder(new EmptyBorder(25, 30, 25, 30));

        // Заголовок
        JLabel title = new JLabel("Профиль пользователя");
        title.setFont(new Font("Segoe UI", Font.BOLD, 23));
        title.setForeground(TEXT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Информация об аккаунте");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        main.add(title);
        main.add(Box.createVerticalStrut(7));
        main.add(subtitle);
        main.add(Box.createVerticalStrut(25));

        setContentPane(main);
    }

    private void loadProfile() {

        try {

            User user = service.getUser(userId);

            if (user == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Пользователь не найден.",
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE
                );
                dispose();
                return;
            }

            JPanel main = (JPanel) getContentPane();

            // Карточка профиля
            JPanel card = new JPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBackground(PANEL);
            card.setBorder(new EmptyBorder(20, 22, 20, 22));
            card.setAlignmentX(Component.CENTER_ALIGNMENT);

            // Аватар с первой буквой имени
            String username = user.getUsername();

            JLabel avatar = new JLabel(
                    username == null || username.isEmpty()
                            ? "?"
                            : username.substring(0, 1).toUpperCase()
            );

            avatar.setFont(new Font("Segoe UI", Font.BOLD, 30));
            avatar.setForeground(Color.WHITE);
            avatar.setHorizontalAlignment(SwingConstants.CENTER);
            avatar.setOpaque(true);
            avatar.setBackground(BLUE);
            avatar.setPreferredSize(new Dimension(65, 65));
            avatar.setMinimumSize(new Dimension(65, 65));
            avatar.setMaximumSize(new Dimension(65, 65));
            avatar.setAlignmentX(Component.CENTER_ALIGNMENT);

            card.add(avatar);
            card.add(Box.createVerticalStrut(12));

            // Имя пользователя
            JLabel name = new JLabel(username);
            name.setFont(new Font("Segoe UI", Font.BOLD, 19));
            name.setForeground(TEXT);
            name.setAlignmentX(Component.CENTER_ALIGNMENT);

            card.add(name);
            card.add(Box.createVerticalStrut(5));

            JLabel role = new JLabel(user.getRole().toString());
            role.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            role.setForeground(MUTED);
            role.setAlignmentX(Component.CENTER_ALIGNMENT);

            card.add(role);
            card.add(Box.createVerticalStrut(22));

            addSeparator(card);

            // Информация
            addInfo(card, "ЛОГИН", user.getLogin());

            addSeparator(card);

            addInfo(
                    card,
                    "АККАУНТ",
                    user.isActive() ? "Активен" : "Заблокирован",
                    user.isActive() ? GREEN : RED
            );

            addSeparator(card);

            boolean online = service.isOnline(userId);

            addInfo(
                    card,
                    "СТАТУС",
                    online ? "● В сети" : "● Не в сети",
                    online ? GREEN : MUTED
            );

            addSeparator(card);

            addInfo(
                    card,
                    "СООБЩЕНИЯ",
                    String.valueOf(service.getMessageCount(userId))
            );

            main.add(card);
            main.add(Box.createVerticalStrut(22));

            // Кнопка закрытия
            JButton close = new JButton("Закрыть");

            close.setFont(new Font("Segoe UI", Font.BOLD, 14));
            close.setForeground(Color.WHITE);
            close.setBackground(BLUE);
            close.setFocusPainted(false);
            close.setBorderPainted(false);
            close.setCursor(new Cursor(Cursor.HAND_CURSOR));
            close.setAlignmentX(Component.CENTER_ALIGNMENT);
            close.setPreferredSize(new Dimension(150, 42));
            close.setMaximumSize(new Dimension(150, 42));

            close.addActionListener(e -> dispose());

            close.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    close.setBackground(new Color(37, 99, 235));
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    close.setBackground(BLUE);
                }
            });

            main.add(close);

            revalidate();
            repaint();

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Ошибка загрузки профиля: " + ex.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void addInfo(JPanel panel, String title, String value) {
        addInfo(panel, title, value, TEXT);
    }

    private void addInfo(
            JPanel panel,
            String title,
            String value,
            Color valueColor
    ) {

        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(PANEL);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        titleLabel.setForeground(MUTED);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        valueLabel.setForeground(valueColor);

        row.add(titleLabel, BorderLayout.WEST);
        row.add(valueLabel, BorderLayout.EAST);

        panel.add(row);
    }

    private void addSeparator(JPanel panel) {

        JPanel separator = new JPanel();
        separator.setBackground(new Color(51, 65, 85));
        separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        separator.setPreferredSize(new Dimension(1, 1));

        panel.add(Box.createVerticalStrut(10));
        panel.add(separator);
        panel.add(Box.createVerticalStrut(10));
    }
}
