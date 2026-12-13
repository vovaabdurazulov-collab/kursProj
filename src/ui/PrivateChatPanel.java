
package ui;

import model.User;
import model.PrivateMessage;
import service.PrivateChatService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.util.ArrayList;

public class PrivateChatPanel extends JPanel {

    private final User user;
    private int conversationRequestId = 0;
    private final PrivateChatService chatService =
            new PrivateChatService();
    private String lastMessagesState = "";
    private final Color BACKGROUND =
            new Color(20, 25, 40);

    private final Color SIDEBAR =
            new Color(27, 34, 52);

    private final Color CARD =
            new Color(35, 44, 65);

    private final Color BLUE =
            new Color(65, 120, 230);

    private final Color TEXT = Color.WHITE;

    private DefaultListModel<User> usersModel;

    private JList<User> usersList;

    private JTextField searchField;

    // Полный список контактов
    private List<User> allContacts = new ArrayList<>();

    private JPanel messagesPanel;
    private JScrollPane messagesScroll;

    private JTextArea messageField;
    private JScrollPane messageScroll;

    private JButton sendButton;

    private JLabel chatTitle;

    private Timer refreshTimer;

    private User selectedUser;

    private int conversationId = -1;

    private int lastMessageId = -1;
    private int oldestMessageId = Integer.MAX_VALUE;

    private boolean loading = false;
    private boolean loadingInitial = false;
    private boolean loadingOlder = false;
    private boolean hasMoreMessages = true;

    private final List<PrivateMessage> loadedMessages = new ArrayList<>();

    private final SimpleDateFormat timeFormat =
            new SimpleDateFormat("dd.MM.yyyy HH:mm");

    private java.util.Map<Integer, Integer> unreadCache =
            new java.util.concurrent.ConcurrentHashMap<>();
    public PrivateChatPanel(User user) {

        this.user = user;

        setLayout(new BorderLayout());
        setBackground(BACKGROUND);

        setBorder(new EmptyBorder(15, 15, 15, 15));

        createInterface();

        loadContacts();

        refreshTimer = new Timer(7000, e -> {
            refreshConversation();
            loadUnreadCounters();
        });
    }

    // Создание интерфейса
    private void createInterface() {

        // Левая панель пользователей
        JPanel contactsPanel = new JPanel(
                new BorderLayout(5, 10)
        );

        contactsPanel.setPreferredSize(
                new Dimension(230, 0)
        );

        contactsPanel.setBackground(SIDEBAR);

        contactsPanel.setBorder(
                new EmptyBorder(15, 10, 15, 10)
        );

        JLabel contactsTitle = new JLabel("Пользователи");

        JPanel contactsHeader = new JPanel(
                new BorderLayout(5, 10)
        );

        contactsHeader.setBackground(SIDEBAR);

        searchField = new JTextField();

        searchField.setBackground(CARD);
        searchField.setForeground(TEXT);
        searchField.setCaretColor(TEXT);

        searchField.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(55, 70, 100)
                        ),
                        new EmptyBorder(9, 10, 9, 10)
                )
        );

        searchField.setToolTipText("Поиск по логину");

        contactsTitle.setForeground(TEXT);
        contactsTitle.setFont(
                new Font("Arial", Font.BOLD, 18)
        );

        contactsHeader.add(contactsTitle, BorderLayout.NORTH);
        contactsHeader.add(searchField, BorderLayout.CENTER);

        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        filterUsers();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        filterUsers();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        filterUsers();
                    }
                }
        );
        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        filterUsers();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        filterUsers();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        filterUsers();
                    }
                }
        );
        contactsTitle.setForeground(TEXT);

        contactsTitle.setFont(
                new Font("Arial", Font.BOLD, 18)
        );

        usersModel = new DefaultListModel<>();

        usersList = new JList<>(usersModel);

        usersList.setBackground(SIDEBAR);
        usersList.setForeground(TEXT);

        usersList.setSelectionBackground(BLUE);
        usersList.setSelectionForeground(TEXT);

        usersList.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        usersList.setFixedCellHeight(42);

        usersList.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        usersList.setCellRenderer(
                new DefaultListCellRenderer() {

                    @Override
                    public Component getListCellRendererComponent(
                            JList<?> list,
                            Object value,
                            int index,
                            boolean isSelected,
                            boolean cellHasFocus
                    ) {

                        JPanel panel = new JPanel(new BorderLayout(5, 0));

                        panel.setOpaque(true);

                        panel.setBackground(
                                isSelected ? BLUE : SIDEBAR
                        );

                        User contact = (User) value;

                        JLabel nameLabel = new JLabel(
                                "●  " + contact.getUsername()
                        );

                        nameLabel.setForeground(
                                isSelected
                                        ? Color.WHITE
                                        : new Color(150, 190, 220)
                        );

                        nameLabel.setFont(
                                new Font("Arial", Font.PLAIN, 14)
                        );

                        nameLabel.setBorder(
                                new EmptyBorder(0, 5, 0, 0)
                        );

                        panel.add(nameLabel, BorderLayout.CENTER);

                        int unread = unreadCache.getOrDefault(
                                contact.getId(), 0
                        );

                        if (unread > 0) {

                            JLabel badge = new JLabel(
                                    String.valueOf(unread)
                            );

                            badge.setOpaque(true);
                            badge.setBackground(new Color(34, 197, 94));
                            badge.setForeground(Color.WHITE);

                            badge.setFont(
                                    new Font("Arial", Font.BOLD, 11)
                            );

                            badge.setHorizontalAlignment(
                                    SwingConstants.CENTER
                            );

                            badge.setPreferredSize(
                                    new Dimension(25, 25)
                            );

                            badge.setBorder(
                                    new EmptyBorder(2, 4, 2, 4)
                            );

                            panel.add(badge, BorderLayout.EAST);
                        }

                        return panel;
                    }
                }
        );

        usersList.addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                User contact = usersList.getSelectedValue();

                if (contact != null && contact != selectedUser) {

                    selectedUser = contact;

                    conversationRequestId++;

                    conversationId = -1;
                    lastMessageId = -1;
                    oldestMessageId = Integer.MAX_VALUE;

                    loading = false;
                    loadingInitial = false;
                    loadingOlder = false;
                    hasMoreMessages = true;

                    lastMessagesState = "";
                    loadedMessages.clear();

                    messagesPanel.removeAll();
                    messagesPanel.revalidate();
                    messagesPanel.repaint();

                    chatTitle.setText("Чат с " + contact.getUsername());

                    loadInitialMessages();
                }
            }
        });

        JScrollPane usersScroll = new JScrollPane(usersList);

        usersScroll.setBorder(null);

        usersScroll.getViewport().setBackground(SIDEBAR);

        contactsPanel.add(
                contactsHeader,
                BorderLayout.NORTH
        );

        contactsPanel.add(
                usersScroll,
                BorderLayout.CENTER
        );

        // Центральная панель чата
        JPanel chatPanel = new JPanel(
                new BorderLayout(10, 10)
        );

        chatPanel.setBackground(BACKGROUND);

        chatPanel.setBorder(
                new EmptyBorder(0, 15, 0, 0)
        );

        // Заголовок чата
        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(SIDEBAR);

        header.setBorder(
                new EmptyBorder(15, 15, 15, 15)
        );

        chatTitle = new JLabel("Выберите пользователя");

        chatTitle.setForeground(TEXT);

        chatTitle.setFont(
                new Font("Arial", Font.BOLD, 19)
        );

        header.add(chatTitle, BorderLayout.WEST);

        // Область сообщений
        messagesPanel = new JPanel();

        messagesPanel.setLayout(
                new BoxLayout(messagesPanel, BoxLayout.Y_AXIS)
        );

        messagesPanel.setBackground(BACKGROUND);

        messagesPanel.setBorder(
                new EmptyBorder(15, 15, 15, 15)
        );

        messagesScroll = new JScrollPane(messagesPanel);
        messagesScroll.setBorder(null);
        messagesScroll.getViewport().setBackground(BACKGROUND);
        messagesScroll.getVerticalScrollBar().setUnitIncrement(18);
        messagesScroll.getVerticalScrollBar().addAdjustmentListener(e -> {

            if (e.getValue() <= 40
                    && !loadingOlder
                    && !loadingInitial
                    && hasMoreMessages
                    && conversationId != -1
                    && !loadedMessages.isEmpty()) {

                loadOlderMessages();
            }
        });

        // Нижняя панель отправки
        // Нижняя панель отправки
        JPanel bottom = new JPanel(
                new BorderLayout(10, 0)
        );

        bottom.setBackground(BACKGROUND);

        bottom.setBorder(
                new EmptyBorder(10, 0, 0, 0)
        );

// Сначала создаём текстовое поле
        messageField = new JTextArea(1, 30);

        messageField.setLineWrap(true);
        messageField.setWrapStyleWord(true);

        messageField.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        messageField.setBackground(CARD);
        messageField.setForeground(TEXT);
        messageField.setCaretColor(TEXT);

        messageField.setBorder(
                new EmptyBorder(10, 15, 10, 15)
        );

        messageField.setToolTipText("Введите сообщение");

// Создаём прокручиваемую оболочку
        messageScroll = new JScrollPane(messageField);

        messageScroll.setBorder(
                new RoundedBorder(18, new Color(65, 80, 110))
        );

        messageScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        messageScroll.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        messageScroll.setPreferredSize(
                new Dimension(0, 42)
        );
        messageScroll.setBackground(new Color(55, 70, 100));

// Изменение высоты при вводе текста
        messageField.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        updateMessageFieldHeight();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        updateMessageFieldHeight();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        updateMessageFieldHeight();
                    }
                }
        );

// Подсветка при наведении
        messageField.addMouseListener(
                new java.awt.event.MouseAdapter() {

                    @Override
                    public void mouseEntered(java.awt.event.MouseEvent e) {
                        messageField.setBackground(
                                new Color(48, 60, 85)
                        );
                    }

                    @Override
                    public void mouseExited(java.awt.event.MouseEvent e) {
                        messageField.setBackground(CARD);
                    }
                }
        );

// Кнопка отправки
        sendButton = new JButton("Отправить");

        sendButton.setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        sendButton.setBackground(BLUE);
        sendButton.setForeground(Color.WHITE);
        sendButton.setFocusPainted(false);
        sendButton.setBorderPainted(false);

        sendButton.setPreferredSize(
                new Dimension(120, 42)
        );

        sendButton.addActionListener(
                e -> sendMessage()
        );

        bottom.add(messageScroll, BorderLayout.CENTER);
        bottom.add(sendButton, BorderLayout.EAST);

        chatPanel.add(header, BorderLayout.NORTH);

        chatPanel.add(messagesScroll, BorderLayout.CENTER);

        chatPanel.add(bottom, BorderLayout.SOUTH);

        add(contactsPanel, BorderLayout.WEST);

        add(chatPanel, BorderLayout.CENTER);
    }

    // Загрузка списка пользователей
    private void loadContacts() {

        SwingWorker<List<User>, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected List<User> doInBackground()
                            throws Exception {

                        return chatService.getContacts(user);
                    }

                    @Override
                    protected void done() {

                        try {

                            List<User> contacts = get();

                            allContacts.clear();
                            allContacts.addAll(contacts);

                            filterUsers();
                        } catch (Exception e) {

                            e.printStackTrace();

                            JOptionPane.showMessageDialog(
                                    PrivateChatPanel.this,
                                    "Не удалось загрузить пользователей!",
                                    "Ошибка",
                                    JOptionPane.ERROR_MESSAGE
                            );
                        }
                    }
                };

        worker.execute();
    }

    // Обновление переписки

    private void refreshConversation() {

        if (loading
                || loadingInitial
                || conversationId == -1
                || selectedUser == null) {
            return;
        }

        loading = true;

        User contact = selectedUser;
        int requestId = conversationRequestId;
        int currentConversationId = conversationId;
        int cursor = lastMessageId;

        JScrollBar bar = messagesScroll.getVerticalScrollBar();

        boolean wasAtBottom =
                bar.getValue() + bar.getVisibleAmount()
                        >= bar.getMaximum() - 30;

        int oldY = messagesScroll.getViewport().getViewPosition().y;
        int oldHeight = messagesPanel.getPreferredSize().height;

        SwingWorker<List<PrivateMessage>, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected List<PrivateMessage> doInBackground()
                            throws Exception {

                        // Отмечаем входящие сообщения прочитанными
                        chatService.markAsRead(
                                currentConversationId,
                                user.getId()
                        );

                        return chatService.getNewMessages(
                                currentConversationId,
                                cursor
                        );
                    }

                    @Override
                    protected void done() {

                        loading = false;

                        if (requestId != conversationRequestId
                                || selectedUser != contact
                                || !isDisplayable()) {
                            return;
                        }

                        try {

                            List<PrivateMessage> newMessages = get();

                            if (newMessages.isEmpty()) {
                                return;
                            }

                            for (PrivateMessage message : newMessages) {

                                if (message.getId() > lastMessageId) {
                                    loadedMessages.add(message);
                                    lastMessageId = message.getId();
                                }
                            }

                            if (!loadedMessages.isEmpty()) {
                                lastMessageId =
                                        loadedMessages.get(loadedMessages.size() - 1).getId();
                            }

                            lastMessagesState = getMessagesState(loadedMessages);

                            displayMessages(
                                    loadedMessages,
                                    wasAtBottom,
                                    oldY,
                                    oldHeight
                            );

                            refreshUnreadCounters();
                            loadUnreadCounters();

                        } catch (Exception e) {

                            e.printStackTrace();
                        }
                    }
                };

        worker.execute();
    }


    // Отображение сообщений

    private void displayMessages(
            List<PrivateMessage> messages,
            boolean scrollToBottom,
            int oldY,
            int oldHeight) {

        JViewport viewport = messagesScroll.getViewport();

        messagesPanel.removeAll();

        if (messages.isEmpty()) {

            JLabel emptyLabel = new JLabel(
                    "Пока нет сообщений. Начните общение!"
            );

            emptyLabel.setForeground(new Color(160, 170, 190));
            emptyLabel.setFont(new Font("Arial", Font.PLAIN, 14));

            JPanel emptyPanel = new JPanel(new GridBagLayout());
            emptyPanel.setBackground(BACKGROUND);
            emptyPanel.add(emptyLabel);

            messagesPanel.add(emptyPanel);

        } else {

            for (PrivateMessage message : messages) {
                messagesPanel.add(createMessageBubble(message));
            }
        }

        messagesPanel.revalidate();
        messagesPanel.repaint();

        SwingUtilities.invokeLater(() -> {

            Dimension viewSize = viewport.getViewSize();
            Dimension extentSize = viewport.getExtentSize();

            int maxY = Math.max(
                    0,
                    viewSize.height - extentSize.height
            );

            int newY;

            if (scrollToBottom) {

                newY = maxY;

            } else {

                int newHeight = messagesPanel.getPreferredSize().height;

                int heightDifference = newHeight - oldHeight;

                newY = oldY + heightDifference;

                newY = Math.max(0, Math.min(newY, maxY));
            }

            viewport.setViewPosition(new Point(0, newY));
        });
    }

    // Отправка сообщения
    private void sendMessage() {

        if (selectedUser == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Сначала выберите пользователя!"
            );

            return;
        }

        String message = messageField.getText().trim();

        if (message.isEmpty()) {
            return;
        }

        if (message.length() > 2000) {

            JOptionPane.showMessageDialog(
                    this,
                    "Сообщение не должно превышать 2000 символов!"
            );

            return;
        }

        User receiver = selectedUser;

        sendButton.setEnabled(false);

        messageField.setEnabled(false);

        SwingWorker<Boolean, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected Boolean doInBackground()
                            throws Exception {

                        return chatService.sendMessage(
                                user,
                                receiver,
                                message
                        );
                    }

                    @Override
                    protected void done() {

                        sendButton.setEnabled(true);

                        messageField.setEnabled(true);

                        try {

                            if (get()) {

                                messageField.setText("");

                                if (selectedUser == receiver) {
                                    refreshConversation();
                                }

                                messageField.requestFocus();

                            } else {

                                JOptionPane.showMessageDialog(
                                        PrivateChatPanel.this,
                                        "Не удалось отправить сообщение!",
                                        "Ошибка",
                                        JOptionPane.ERROR_MESSAGE
                                );
                            }

                        } catch (Exception e) {

                            e.printStackTrace();

                            JOptionPane.showMessageDialog(
                                    PrivateChatPanel.this,
                                    "Ошибка отправки сообщения!",
                                    "Ошибка",
                                    JOptionPane.ERROR_MESSAGE
                            );
                        }
                    }
                };

        worker.execute();
    }

    // Запуск автоматического обновления
    @Override
    public void addNotify() {

        super.addNotify();

        if (refreshTimer != null) {
            refreshTimer.start();
        }
    }

    // Остановка таймера
    @Override
    public void removeNotify() {

        if (refreshTimer != null) {
            refreshTimer.stop();
        }

        super.removeNotify();
    }

    private JPanel createMessageBubble(PrivateMessage message) {

        boolean myMessage =
                message.getSenderId() == user.getId();

        JPanel row = new JPanel(new BorderLayout());

        row.setBackground(BACKGROUND);

        row.setBorder(new EmptyBorder(5, 5, 5, 5));

        JPanel bubble = new RoundedPanel(30);

        bubble.setLayout(new BoxLayout(
                bubble,
                BoxLayout.Y_AXIS
        ));


        bubble.setBackground(
                myMessage ? BLUE : CARD
        );

        bubble.setBorder(
                new EmptyBorder(6, 10, 5, 10)
        );

        JLabel senderLabel = new JLabel(
                myMessage ? "Вы" : message.getSenderName()
        );
        senderLabel.setAlignmentX(
                myMessage
                        ? Component.RIGHT_ALIGNMENT
                        : Component.LEFT_ALIGNMENT
        );

        senderLabel.setForeground(
                myMessage
                        ? new Color(220, 235, 255)
                        : new Color(150, 190, 240)
        );

        senderLabel.setFont(
                new Font("Arial", Font.BOLD, 11)
        );

        JTextArea text = new JTextArea(message.getMessage());

        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setOpaque(false);
        text.setForeground(Color.WHITE);
        text.setFont(new Font("Arial", Font.PLAIN, 14));
        text.setBorder(null);

// Максимальная ширина текста
        int maxWidth = 450;

        FontMetrics fm = text.getFontMetrics(text.getFont());

        int textWidth = 0;

        for (String line : message.getMessage().split("\n", -1)) {
            textWidth = Math.max(
                    textWidth,
                    fm.stringWidth(line)
            );
        }

        int bubbleWidth = Math.min(
                maxWidth,
                Math.max(60, textWidth + 10)
        );

        text.setSize(bubbleWidth, Short.MAX_VALUE);

        Dimension textSize = text.getPreferredSize();

        text.setPreferredSize(
                new Dimension(bubbleWidth, textSize.height)
        );

        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);

        text.setOpaque(false);

        text.setForeground(Color.WHITE);

        text.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        text.setBorder(null);

        text.setColumns(1);

        JLabel timeLabel = new JLabel(
                message.getCreatedAt() == null
                        ? ""
                        : timeFormat.format(message.getCreatedAt())
        );

        timeLabel.setForeground(
                new Color(205, 215, 235)
        );

        timeLabel.setFont(
                new Font("Arial", Font.PLAIN, 10)
        );

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));

        footer.setOpaque(false);

        footer.add(timeLabel);

        // Кнопка удаления собственного сообщения
        if (myMessage) {

            JButton deleteButton = new JButton("Удалить");

            deleteButton.setFont(
                    new Font("Arial", Font.PLAIN, 10)
            );

            deleteButton.setForeground(
                    new Color(255, 180, 180)
            );

            deleteButton.setBackground(
                    new Color(45, 55, 80)
            );

            deleteButton.setFocusPainted(false);
            deleteButton.setBorderPainted(false);
            deleteButton.setContentAreaFilled(false);

            deleteButton.setCursor(
                    new Cursor(Cursor.HAND_CURSOR)
            );

            deleteButton.addActionListener(e -> {

                int result = JOptionPane.showConfirmDialog(
                        this,
                        "Вы действительно хотите удалить сообщение?",
                        "Удаление сообщения",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                );

                if (result == JOptionPane.YES_OPTION) {
                    deletePrivateMessage(message);
                }
            });

            footer.add(deleteButton);
        }

        if (myMessage) {

            JLabel status = new JLabel(
                    message.isRead() ? "\u2713\u2713" : "\u2713"
            );


            status.setForeground(
                    message.isRead()
                            ? new Color(150, 230, 255)
                            : Color.WHITE
            );

            status.setFont(
                    new Font("Dialog", Font.BOLD, 14)
            );




            footer.add(status);
        }

        JPanel senderPanel = new JPanel(
                new FlowLayout(
                        myMessage ? FlowLayout.RIGHT : FlowLayout.LEFT,
                        0, 0
                )
        );

        senderPanel.setOpaque(false);
        senderPanel.add(senderLabel);

        bubble.add(senderPanel);
        bubble.add(Box.createVerticalStrut(2));
        bubble.add(text);
        bubble.add(Box.createVerticalStrut(2));
        bubble.add(footer);
        bubble.setMaximumSize(
                new Dimension(600, Integer.MAX_VALUE)
        );

        bubble.setAlignmentY(Component.TOP_ALIGNMENT);


        text.setPreferredSize(
                new Dimension(bubbleWidth, textSize.height)
        );

        JPanel wrapper = new JPanel(new BorderLayout());

        wrapper.setBackground(BACKGROUND);

        wrapper.add(
                bubble,
                myMessage ? BorderLayout.EAST : BorderLayout.WEST
        );



        row.add(wrapper, BorderLayout.CENTER);

        return row;
    }
    private String getMessagesState(List<PrivateMessage> messages) {

        StringBuilder state = new StringBuilder();

        for (PrivateMessage message : messages) {

            state.append(message.getId())
                    .append(":")
                    .append(message.isRead())
                    .append(";");
        }

        return state.toString();
    }
    private void filterUsers() {

        String search = searchField.getText()
                .trim()
                .toLowerCase();

        usersModel.clear();

        for (User contact : allContacts) {

            String username = contact.getUsername()
                    .toLowerCase();

            if (username.contains(search)) {
                usersModel.addElement(contact);
            }
        }
    }

    // Удаление сообщения

    private void deletePrivateMessage(PrivateMessage message) {

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {

            @Override
            protected Boolean doInBackground() throws Exception {
                return chatService.deleteMessage(user, message);
            }

            @Override
            protected void done() {

                try {

                    if (get()) {

                        JScrollBar bar = messagesScroll.getVerticalScrollBar();

                        boolean wasAtBottom =
                                bar.getValue() + bar.getVisibleAmount()
                                        >= bar.getMaximum() - 30;

                        int oldY = messagesScroll.getViewport()
                                .getViewPosition().y;

                        int oldHeight = messagesPanel
                                .getPreferredSize().height;

                        loadedMessages.removeIf(
                                m -> m.getId() == message.getId()
                        );

                        if (!loadedMessages.isEmpty()) {

                            oldestMessageId =
                                    loadedMessages.get(0).getId();

                            lastMessageId =
                                    loadedMessages.get(loadedMessages.size() - 1).getId();

                        } else {

                            oldestMessageId = Integer.MAX_VALUE;
                            lastMessageId = -1;
                        }

                        lastMessagesState = getMessagesState(loadedMessages);

                        displayMessages(
                                loadedMessages,
                                wasAtBottom,
                                oldY,
                                oldHeight
                        );

                    } else {

                        JOptionPane.showMessageDialog(
                                PrivateChatPanel.this,
                                "Не удалось удалить сообщение!",
                                "Ошибка",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }

                } catch (Exception e) {

                    e.printStackTrace();

                    JOptionPane.showMessageDialog(
                            PrivateChatPanel.this,
                            "Ошибка при удалении сообщения!",
                            "Ошибка",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }

    private void refreshUnreadCounters() {

        if (usersList == null) {
            return;
        }

        usersList.repaint();
    }

    private static class RoundedBorder
            extends javax.swing.border.AbstractBorder {

        private final int radius;
        private final Color color;

        public RoundedBorder(int radius, Color color) {
            this.radius = radius;
            this.color = color;
        }

        @Override
        public void paintBorder(
                Component c,
                Graphics g,
                int x,
                int y,
                int width,
                int height
        ) {
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(color);

            g2.drawRoundRect(
                    x, y,
                    width - 1,
                    height - 1,
                    radius, radius
            );

            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(10, 15, 10, 15);
        }
    }

    private void updateMessageFieldHeight() {

        SwingUtilities.invokeLater(() -> {

            if (messageField == null || messageScroll == null) {
                return;
            }

            FontMetrics fm = messageField.getFontMetrics(
                    messageField.getFont()
            );

            int lineHeight = fm.getHeight();

            int width = messageField.getWidth();

            if (width <= 0) {
                width = 400;
            }

            Insets insets = messageField.getInsets();

            int availableWidth = Math.max(
                    1,
                    width - insets.left - insets.right
            );

            String[] lines = messageField.getText().split("\n", -1);

            int rows = 0;

            for (String line : lines) {

                if (line.isEmpty()) {
                    rows++;
                    continue;
                }

                int currentWidth = 0;
                int visualRows = 1;

                for (String word : line.split(" ")) {

                    int wordWidth = fm.stringWidth(word + " ");

                    if (currentWidth + wordWidth > availableWidth) {
                        visualRows++;
                        currentWidth = wordWidth;
                    } else {
                        currentWidth += wordWidth;
                    }
                }

                rows += visualRows;
            }

            rows = Math.max(1, Math.min(rows, 3));

            int height = rows * lineHeight + insets.top + insets.bottom + 2;

            messageScroll.setPreferredSize(
                    new Dimension(0, height)
            );

            messageScroll.revalidate();
            revalidate();
        });
    }

    private void loadUnreadCounters() {

        new SwingWorker<java.util.Map<Integer, Integer>, Void>() {

            @Override
            protected java.util.Map<Integer, Integer> doInBackground()
                    throws Exception {

                return chatService.getUnreadCounts(user);
            }

            @Override
            protected void done() {
                try {
                    unreadCache.clear();
                    unreadCache.putAll(get());

                    usersList.repaint();

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

        }.execute();
    }

    //-------------------------------------------------------------//

    private void loadOlderMessages() {

        if (loadingOlder
                || !hasMoreMessages
                || conversationId == -1
                || loadedMessages.isEmpty()) {
            return;
        }

        loadingOlder = true;

        int currentConversationId = conversationId;
        int cursor = oldestMessageId;
        int requestId = conversationRequestId;
        User contact = selectedUser;

        int oldY = messagesScroll.getViewport().getViewPosition().y;
        int oldHeight = messagesPanel.getPreferredSize().height;

        SwingWorker<List<PrivateMessage>, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected List<PrivateMessage> doInBackground()
                            throws Exception {

                        return chatService.getOlderMessages(
                                currentConversationId,
                                cursor
                        );
                    }

                    @Override
                    protected void done() {

                        loadingOlder = false;

                        if (requestId != conversationRequestId
                                || selectedUser != contact
                                || !isDisplayable()) {
                            return;
                        }

                        try {

                            List<PrivateMessage> older = get();

                            if (older.isEmpty()) {
                                hasMoreMessages = false;
                                return;
                            }

                            // Защита от повторного добавления сообщений
                            java.util.Set<Integer> existingIds =
                                    new java.util.HashSet<>();

                            for (PrivateMessage m : loadedMessages) {
                                existingIds.add(m.getId());
                            }

                            List<PrivateMessage> uniqueOlder = new ArrayList<>();

                            for (PrivateMessage m : older) {
                                if (existingIds.add(m.getId())) {
                                    uniqueOlder.add(m);
                                }
                            }

                            if (uniqueOlder.isEmpty()) {
                                hasMoreMessages = false;
                                return;
                            }

                            loadedMessages.addAll(0, uniqueOlder);

                            oldestMessageId = loadedMessages.get(0).getId();

                            if (older.size() < 30) {
                                hasMoreMessages = false;
                            }

                            lastMessagesState = getMessagesState(loadedMessages);

                            displayMessages(
                                    loadedMessages,
                                    false,
                                    oldY,
                                    oldHeight
                            );

                        } catch (Exception e) {

                            e.printStackTrace();

                            JOptionPane.showMessageDialog(
                                    PrivateChatPanel.this,
                                    "Не удалось загрузить старые сообщения!",
                                    "Ошибка",
                                    JOptionPane.ERROR_MESSAGE
                            );
                        }
                    }
                };

        worker.execute();
    }
    private void loadInitialMessages() {
        if (selectedUser == null || loadingInitial) {
            return;
        }

        User contact = selectedUser;
        int requestId = conversationRequestId;

        loadingInitial = true;

        SwingWorker<InitialChatData, Void> worker = new SwingWorker<>() {

            @Override
            protected InitialChatData doInBackground() throws Exception {
                int id = chatService.getConversationId(user, contact);

                chatService.markAsRead(id, user.getId());

                List<PrivateMessage> messages =
                        chatService.getLatestMessages(id);

                return new InitialChatData(id, messages);
            }

            @Override
            protected void done() {
                try {
                    InitialChatData data = get();

                    if (requestId != conversationRequestId
                            || selectedUser != contact
                            || !isDisplayable()) {
                        return;
                    }

                    conversationId = data.conversationId;
                    loadedMessages.clear();
                    loadedMessages.addAll(data.messages);

                    if (!loadedMessages.isEmpty()) {
                        oldestMessageId = loadedMessages.get(0).getId();
                        lastMessageId = loadedMessages.get(
                                loadedMessages.size() - 1
                        ).getId();
                    }

                    hasMoreMessages =
                            loadedMessages.size() == 30;

                    displayMessages(loadedMessages, true, 0, 0);

                    loadUnreadCounters();

                } catch (Exception ex) {
                    ex.printStackTrace();
                } finally {
                    if (requestId == conversationRequestId) {
                        loadingInitial = false;
                    }
                }
            }
        };

        worker.execute();
    }
    private static class InitialChatData {
        int conversationId;
        List<PrivateMessage> messages;

        InitialChatData(int conversationId,
                        List<PrivateMessage> messages) {
            this.conversationId = conversationId;
            this.messages = messages;
        }
    }

}
