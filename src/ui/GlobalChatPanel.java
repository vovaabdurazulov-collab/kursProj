package ui;

import model.User;
import model.ChatMessage;
import service.ChatService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

public class GlobalChatPanel extends JPanel {
    private javax.swing.Timer refreshTimer;
    private javax.swing.Timer statusRefreshTimer;
    private final User user;
    private final ChatService chatService = new ChatService();


    private final Color BACKGROUND = new Color(20, 25, 40);
    private final Color CARD = new Color(35, 44, 65);
    private final Color BLUE = new Color(65, 120, 230);
    private final Color TEXT = Color.WHITE;
    private final Color SECONDARY = new Color(150, 170, 200);

    private JPanel messagesPanel;
    private JScrollPane scrollPane;

    private JTextField messageField;
    private JButton sendButton;

    private int lastMessageId = 0;
    private boolean loading = false;
    private boolean initialized = false;

    private final SimpleDateFormat timeFormat =
            new SimpleDateFormat("dd.MM.yyyy HH:mm");

    public GlobalChatPanel(User user) {

        System.out.println("GLOBAL CHAT CONSTRUCTOR ВЫЗВАН");


        this.user = user;

        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND);

        setBorder(new EmptyBorder(20, 25, 20, 25));

        createInterface();

        refreshTimer = new javax.swing.Timer(
                2500,
                e -> loadNewMessages()
        );
        statusRefreshTimer = new javax.swing.Timer(
                10000,
                e -> refreshMessagesForStatus()
        );

    }

    private void createInterface() {

        // Заголовок
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(BACKGROUND);

        JLabel title = new JLabel("Глобальный чат");

        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
                "Общайтесь с другими пользователями"
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(SECONDARY);

        header.add(title);
        header.add(Box.createVerticalStrut(7));
        header.add(subtitle);

        // Панель сообщений
        messagesPanel = new JPanel();

        messagesPanel.setLayout(
                new BoxLayout(messagesPanel, BoxLayout.Y_AXIS)
        );

        messagesPanel.setBackground(BACKGROUND);
        messagesPanel.setBorder(
                new EmptyBorder(10, 5, 10, 5)
        );

        scrollPane = new JScrollPane(messagesPanel);

        scrollPane.setBorder(null);
        scrollPane.setBackground(BACKGROUND);

        scrollPane.getViewport().setBackground(BACKGROUND);

        scrollPane.getVerticalScrollBar().setUnitIncrement(18);

        // Нижняя панель
        JPanel bottom = new JPanel(new BorderLayout(10, 0));
        bottom.setBackground(BACKGROUND);
        bottom.setBorder(new EmptyBorder(10, 0, 0, 0));

        messageField = new JTextField();

        messageField.setFont(new Font("Arial", Font.PLAIN, 14));
        messageField.setBackground(CARD);
        messageField.setForeground(TEXT);
        messageField.setCaretColor(TEXT);

        messageField.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(55, 70, 100)
                        ),
                        new EmptyBorder(10, 12, 10, 12)
                )
        );

        messageField.setToolTipText("Введите сообщение");

        sendButton = new JButton("Отправить");

        sendButton.setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        sendButton.setBackground(BLUE);
        sendButton.setForeground(Color.WHITE);
        sendButton.setFocusPainted(false);
        sendButton.setBorderPainted(false);
        sendButton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        sendButton.setPreferredSize(
                new Dimension(120, 42)
        );

        sendButton.addActionListener(e -> sendMessage());

        messageField.addActionListener(e -> sendMessage());

        bottom.add(messageField, BorderLayout.CENTER);
        bottom.add(sendButton, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    // Первоначальная загрузка
    private void loadInitialMessages() {
        System.out.println("НАЧАЛО ЗАГРУЗКИ СООБЩЕНИЙ");
        if (loading) {
            return;
        }

        loading = true;

                SwingWorker<List<ChatMessage>, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected List<ChatMessage> doInBackground() {
                        return chatService.getRecentMessages(user);
                    }

                    @Override
                    protected void done() {

                        loading = false;

                        try {
                            List<ChatMessage> messages = get();

                            messagesPanel.removeAll();

                            lastMessageId = 0;

                            for (ChatMessage message : messages) {
                                addMessageToPanel(message);
                            }

                            messagesPanel.revalidate();
                            messagesPanel.repaint();

                            scrollToBottom();

                        } catch (Exception e) {
                            e.printStackTrace();

                            JOptionPane.showMessageDialog(
                                    GlobalChatPanel.this,
                                    "Не удалось загрузить сообщения.",
                                    "Ошибка",
                                    JOptionPane.ERROR_MESSAGE
                            );
                        }
                    }
                };

        worker.execute();
    }

    // Автоматическое получение новых сообщений
    private void loadNewMessages() {

        if (loading) {
            return;
        }

        loading = true;

        SwingWorker<List<ChatMessage>, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected List<ChatMessage> doInBackground() {
                        return chatService.getMessagesAfter(
                                user,
                                lastMessageId
                        );
                    }

                    @Override
                    protected void done() {

                        loading = false;

                        try {
                            List<ChatMessage> messages = get();

                            if (!messages.isEmpty()) {

                                for (ChatMessage message : messages) {
                                    addMessageToPanel(message);
                                }

                                messagesPanel.revalidate();
                                messagesPanel.repaint();

                                scrollToBottom();
                            }

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                };

        worker.execute();
    }

    // Добавление сообщения на экран
    private void addMessageToPanel(ChatMessage message) {

        JPanel messageCard = new JPanel(new BorderLayout(5, 7));

        messageCard.setBackground(CARD);

        messageCard.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(55, 70, 100)
                        ),
                        new EmptyBorder(12, 15, 12, 15)
                )
        );

        // Имя пользователя
        // Имя пользователя
        JLabel usernameLabel = new JLabel(message.getUsername());

        usernameLabel.setForeground(new Color(100, 160, 255));
        usernameLabel.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        usernameLabel.addMouseListener(new java.awt.event.MouseAdapter() {

            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {

                Window window = SwingUtilities.getWindowAncestor(
                        GlobalChatPanel.this
                );

                UserProfileDialog dialog = new UserProfileDialog(
                        window,
                        message.getUserId()
                );

                dialog.setVisible(true);
            }
        });

// Индикатор онлайн
        JLabel statusDot = new JLabel("●");

        statusDot.setFont(
                new Font("Arial", Font.BOLD, 12)
        );

        statusDot.setForeground(
                message.isOnline()
                        ? new Color(46, 204, 113)
                        : Color.GRAY
        );

        statusDot.setToolTipText(
                message.isOnline() ? "Онлайн" : "Не в сети"
        );

// Панель имени и статуса
        JPanel userInfo = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 7, 0)
        );

        userInfo.setOpaque(false);

        userInfo.add(statusDot);
        userInfo.add(usernameLabel);

        // Время
        JLabel time = new JLabel(
                message.getCreatedAt() == null
                        ? ""
                        : timeFormat.format(message.getCreatedAt())
        );

        time.setFont(
                new Font("Arial", Font.PLAIN, 11)
        );

        time.setForeground(SECONDARY);

        JPanel messageHeader = new JPanel(new BorderLayout());

        messageHeader.setOpaque(false);

        messageHeader.add(userInfo, BorderLayout.WEST);

// Правая часть заголовка
        JPanel rightPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );

        rightPanel.setOpaque(false);

        rightPanel.add(time);

// Кнопка удаления только для администратора
        if ("ADMIN".equalsIgnoreCase(user.getRole())) {

            JButton deleteButton = new JButton("Удалить");

            deleteButton.setFont(
                    new Font("Arial", Font.BOLD, 11)
            );

            deleteButton.setForeground(new Color(255, 100, 100));
            deleteButton.setBackground(CARD);
            deleteButton.setFocusPainted(false);
            deleteButton.setBorderPainted(false);
            deleteButton.setContentAreaFilled(false);

            deleteButton.setCursor(
                    new Cursor(Cursor.HAND_CURSOR)
            );

            deleteButton.addActionListener(e -> {

                int result = JOptionPane.showConfirmDialog(
                        GlobalChatPanel.this,
                        "Вы действительно хотите удалить это сообщение?",
                        "Удаление сообщения",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                );

                if (result == JOptionPane.YES_OPTION) {
                    deleteChatMessage(message.getId());
                }
            });

            rightPanel.add(deleteButton);
        }

        messageHeader.add(rightPanel, BorderLayout.EAST);

        // Текст сообщения
        JTextArea text = new JTextArea(
                message.getMessage()
        );

        text.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        text.setForeground(TEXT);
        text.setBackground(CARD);

        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setEditable(false);
        text.setFocusable(false);

        text.setBorder(null);


        JPanel contentPanel = new JPanel(new BorderLayout());

        contentPanel.setBackground(CARD);

        contentPanel.add(text, BorderLayout.CENTER);

        messageCard.add(messageHeader, BorderLayout.NORTH);
        messageCard.add(contentPanel, BorderLayout.CENTER);

        messageCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        messageCard.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE)
        );

        // Имя пользователя


        messagesPanel.add(messageCard);

        messagesPanel.add(Box.createVerticalStrut(10));

        lastMessageId = Math.max(
                lastMessageId,
                message.getId()
        );
    }

    // Отправка сообщения
    private void sendMessage() {




        System.out.println("КНОПКА ОТПРАВКИ НАЖАТА!");

        String message = messageField.getText().trim();

        System.out.println("Текст: " + message);

        if (message.isEmpty()) {
            return;
        }

        if (message.length() > 2000) {

            JOptionPane.showMessageDialog(
                    this,
                    "Сообщение не должно превышать 2000 символов!",
                    "Предупреждение",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }


        sendButton.setEnabled(false);
        messageField.setEnabled(false);

        SwingWorker<Boolean, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected Boolean doInBackground() {
                        return chatService.sendMessage(user, message);
                    }

                    @Override
                    protected void done() {

                        sendButton.setEnabled(true);
                        messageField.setEnabled(true);

                        try {
                            if (get()) {
                                messageField.setText("");
                                messageField.requestFocus();
                                loadNewMessages();
                            } else {
                                JOptionPane.showMessageDialog(
                                        GlobalChatPanel.this,
                                        "Не удалось отправить сообщение.",
                                        "Ошибка",
                                        JOptionPane.ERROR_MESSAGE
                                );
                            }

                        } catch (Exception e) {
                            e.printStackTrace();

                            JOptionPane.showMessageDialog(
                                    GlobalChatPanel.this,
                                    "Ошибка отправки сообщения.",
                                    "Ошибка",
                                    JOptionPane.ERROR_MESSAGE
                            );
                        }
                    }
                };

        worker.execute();
    }

    // Прокрутка к последнему сообщению
    private void scrollToBottom() {

        SwingUtilities.invokeLater(() -> {

            JScrollBar vertical =
                    scrollPane.getVerticalScrollBar();

            vertical.setValue(
                    vertical.getMaximum()
            );
        });
    }

    @Override
    public void addNotify() {
        super.addNotify();

        System.out.println("GLOBAL CHAT ДОБАВЛЕН НА ЭКРАН");

        statusRefreshTimer.start();

        if (!initialized) {
            initialized = true;
            loadInitialMessages();
        }

        refreshTimer.start();
    }

    @Override
    public void removeNotify() {

        if (refreshTimer != null) {
            refreshTimer.stop();
        }

        if (statusRefreshTimer != null) {
            statusRefreshTimer.stop();
        }

        super.removeNotify();
    }
    private void refreshMessagesForStatus() {

        if (loading) {
            return;
        }

        loading = true;

        SwingWorker<List<ChatMessage>, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected List<ChatMessage> doInBackground() {
                        return chatService.getRecentMessages(user);
                    }

                    @Override
                    protected void done() {

                        loading = false;

                        try {
                            List<ChatMessage> messages = get();

                            messagesPanel.removeAll();
                            lastMessageId = 0;

                            for (ChatMessage message : messages) {
                                addMessageToPanel(message);
                            }

                            messagesPanel.revalidate();
                            messagesPanel.repaint();

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                };

        worker.execute();
    }

    private void deleteChatMessage(int messageId) {

        SwingWorker<Boolean, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected Boolean doInBackground() {

                        return chatService.deleteMessage(
                                user,
                                messageId
                        );
                    }

                    @Override
                    protected void done() {

                        try {

                            if (get()) {

                                // Обновляем сообщения после удаления
                                refreshMessagesForStatus();

                            } else {

                                JOptionPane.showMessageDialog(
                                        GlobalChatPanel.this,
                                        "Не удалось удалить сообщение.",
                                        "Ошибка",
                                        JOptionPane.ERROR_MESSAGE
                                );
                            }

                        } catch (Exception e) {

                            e.printStackTrace();

                            JOptionPane.showMessageDialog(
                                    GlobalChatPanel.this,
                                    "Ошибка при удалении сообщения!",
                                    "Ошибка",
                                    JOptionPane.ERROR_MESSAGE
                            );
                        }
                    }
                };

        worker.execute();
    }

}