package ui;

import model.User;
import service.AdminService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;
import java.awt.*;
import java.util.List;

public class UserManagementPanel extends JPanel {

    private final User actor;
    private final AdminService adminService = new AdminService();

    private JTable table;
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField searchField;

    private final Color BACKGROUND = new Color(20, 25, 40);
    private final Color BLUE = new Color(65, 120, 230);

    public UserManagementPanel(User actor) {

        this.actor = actor;

        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND);

        setBorder(BorderFactory.createEmptyBorder(
                25, 25, 25, 25
        ));

        createInterface();
        loadUsers();
    }

    private void createInterface() {

        // Заголовок
        JLabel title = new JLabel("Управление пользователями");

        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(Color.WHITE);

        // Поиск
        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(250, 38));

        searchField.setToolTipText("Поиск по имени или логину");

        JPanel topPanel = new JPanel(new BorderLayout(15, 10));
        topPanel.setOpaque(false);

        topPanel.add(title, BorderLayout.WEST);
        topPanel.add(searchField, BorderLayout.EAST);

        // Таблица
        String[] columns = {
                "ID",
                "Имя пользователя",
                "Логин",
                "Роль",
                "Статус"
        };

        model = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        // Шапка таблицы
        JTableHeader header = table.getTableHeader();

        header.setOpaque(true);
        header.setBackground(new Color(20, 25, 40));
        header.setForeground(Color.WHITE);

        header.setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        header.setPreferredSize(
                new Dimension(0, 40)
        );

        header.setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column) {

                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column
                );

                label.setOpaque(true);
                label.setBackground(new Color(20, 25, 40));
                label.setForeground(Color.WHITE);
                label.setFont(new Font("Arial", Font.BOLD, 14));
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

                return label;
            }
        });
        table.setRowHeight(38);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        table.setBackground(new Color(30, 38, 60));
        table.setForeground(Color.WHITE);
        table.setSelectionBackground(BLUE);
        table.setGridColor(new Color(55, 65, 85));

        // Шапка таблицы
        table.getTableHeader().setBackground(Color.BLACK);
        table.getTableHeader().setForeground(Color.WHITE);

        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        table.getTableHeader().setPreferredSize(
                new Dimension(0, 40)
        );

        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(table);

        scrollPane.getViewport().setBackground(BACKGROUND);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        // Кнопки
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        buttons.setOpaque(false);

        JButton addButton = createButton("Добавить");
        JButton roleButton = createButton("Изменить роль");
        JButton blockButton = createButton("Блокировка");
        JButton deleteButton = createButton("Удалить");
        JButton refreshButton = createButton("Обновить");

        buttons.add(addButton);
        buttons.add(roleButton);
        buttons.add(blockButton);
        buttons.add(deleteButton);
        buttons.add(refreshButton);

        addButton.addActionListener(e -> addUser());
        roleButton.addActionListener(e -> changeRole());
        blockButton.addActionListener(e -> changeStatus());
        deleteButton.addActionListener(e -> deleteUser());
        refreshButton.addActionListener(e -> loadUsers());

        // Фильтрация таблицы
        searchField.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {

                    public void insertUpdate(
                            javax.swing.event.DocumentEvent e) {
                        search();
                    }

                    public void removeUpdate(
                            javax.swing.event.DocumentEvent e) {
                        search();
                    }

                    public void changedUpdate(
                            javax.swing.event.DocumentEvent e) {
                        search();
                    }
                });

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(BLUE);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);

        return button;
    }

    // Загрузка пользователей
    private void loadUsers() {

        try {

            List<User> users =
                    adminService.getAllUsers(actor);

            model.setRowCount(0);

            for (User user : users) {

                model.addRow(new Object[]{
                        user.getId(),
                        user.getUsername(),
                        user.getLogin(),
                        user.getRole(),
                        user.isActive() ? "Активен" : "Заблокирован"
                });
            }

        } catch (Exception ex) {

            showError(ex);
        }
    }

    // Получение ID выбранного пользователя
    private int getSelectedId() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Сначала выберите пользователя!"
            );

            return -1;
        }

        int modelRow = table.convertRowIndexToModel(row);

        return (int) model.getValueAt(modelRow, 0);
    }

    // Добавление пользователя
    private void addUser() {

        JTextField username = new JTextField();
        JTextField login = new JTextField();
        JPasswordField password = new JPasswordField();

        Object[] fields = {
                "Имя пользователя:", username,
                "Логин:", login,
                "Пароль:", password
        };

        int result = JOptionPane.showConfirmDialog(
                this,
                fields,
                "Добавление пользователя",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            boolean success = adminService.createUser(
                    actor,
                    username.getText(),
                    login.getText(),
                    new String(password.getPassword())
            );

            if (success) {

                JOptionPane.showMessageDialog(
                        this,
                        "Пользователь успешно создан!"
                );

                loadUsers();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Не удалось создать пользователя. " +
                                "Проверьте логин и пароль."
                );
            }

        } catch (Exception ex) {

            showError(ex);
        } finally {
            password.setText("");
        }
    }

    // Изменение роли
    private void changeRole() {

        int id = getSelectedId();

        if (id == -1) return;

        String[] roles = {
                "ADMIN", "EDITOR", "USER"
        };

        String role = (String) JOptionPane.showInputDialog(
                this,
                "Выберите новую роль:",
                "Изменение роли",
                JOptionPane.QUESTION_MESSAGE,
                null,
                roles,
                "USER"
        );

        if (role == null) return;

        try {

            adminService.changeRole(actor, id, role);

            JOptionPane.showMessageDialog(
                    this,
                    "Роль успешно изменена!"
            );

            loadUsers();

        } catch (Exception ex) {

            showError(ex);
        }
    }

    // Блокировка и разблокировка
    private void changeStatus() {

        int id = getSelectedId();

        if (id == -1) return;

        int row = table.convertRowIndexToModel(
                table.getSelectedRow()
        );

        String status = (String) model.getValueAt(row, 4);

        boolean newStatus = status.equals("Заблокирован");

        try {

            adminService.changeStatus(
                    actor, id, newStatus
            );

            JOptionPane.showMessageDialog(
                    this,
                    newStatus
                            ? "Аккаунт разблокирован!"
                            : "Аккаунт заблокирован!"
            );

            loadUsers();

        } catch (Exception ex) {

            showError(ex);
        }
    }

    // Удаление
    private void deleteUser() {

        int id = getSelectedId();

        if (id == -1) return;

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Вы действительно хотите удалить пользователя?",
                "Подтверждение удаления",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            adminService.deleteUser(actor, id);

            JOptionPane.showMessageDialog(
                    this,
                    "Пользователь удалён!"
            );

            loadUsers();

        } catch (Exception ex) {

            showError(ex);
        }
    }

    // Поиск
    private void search() {

        String query = searchField.getText().trim();

        if (query.isEmpty()) {

            sorter.setRowFilter(null);

        } else {

            sorter.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" + java.util.regex.Pattern.quote(query),
                            1, 2
                    )
            );
        }
    }

    private void showError(Exception ex) {

        JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Ошибка",
                JOptionPane.ERROR_MESSAGE
        );
    }
}