package ui;

import model.News;
import model.User;
import service.NewsService;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.sql.SQLException;
import java.util.List;
import model.Comment;
import service.CommentService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class NewsPanel extends JPanel {

    private final User user;
    private final NewsService newsService = new NewsService();
    private final CommentService commentService =
            new CommentService();
    private final Map<Integer, Integer> visibleComments =
            new HashMap<>();
    private final Color BACKGROUND = new Color(20, 25, 40);
    private final Color CARD = new Color(35, 45, 65);
    private final Color BLUE = new Color(65, 120, 230);

    private JPanel newsContainer;

    public NewsPanel(User user) {

        this.user = user;

        setLayout(new BorderLayout(0, 20));
        setBackground(BACKGROUND);

        setBorder(
                BorderFactory.createEmptyBorder(30, 40, 30, 40)
        );

        createInterface();
        loadNews();
    }

    private void createInterface() {

        // Заголовок и кнопка добавления
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BACKGROUND);

        JLabel title = new JLabel("Новости и объявления");

        title.setFont(new Font("Arial", Font.BOLD, 27));
        title.setForeground(Color.WHITE);

        header.add(title, BorderLayout.WEST);

        if ("ADMIN".equals(user.getRole())) {

            JButton addButton = new JButton("+ Добавить новость");

            addButton.setBackground(BLUE);
            addButton.setForeground(Color.WHITE);
            addButton.setFont(
                    new Font("Arial", Font.BOLD, 13)
            );

            addButton.setFocusPainted(false);
            addButton.setBorderPainted(false);
            addButton.setCursor(
                    new Cursor(Cursor.HAND_CURSOR)
            );

            addButton.addActionListener(e -> addNews());

            header.add(addButton, BorderLayout.EAST);
        }

        add(header, BorderLayout.NORTH);

        // Контейнер новостей
        newsContainer = new JPanel();

        newsContainer.setLayout(
                new BoxLayout(newsContainer, BoxLayout.Y_AXIS)
        );

        newsContainer.setBackground(BACKGROUND);

        JScrollPane scrollPane = new JScrollPane(
                newsContainer,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(BACKGROUND);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);
    }

    // Загрузка новостей
    private void loadNews() {

        newsContainer.removeAll();

        JLabel loading = new JLabel("Загрузка новостей...");

        loading.setForeground(Color.LIGHT_GRAY);

        newsContainer.add(loading);

        newsContainer.revalidate();
        newsContainer.repaint();

        SwingWorker<List<News>, Void> worker =
                new SwingWorker<List<News>, Void>() {

                    @Override
                    protected List<News> doInBackground() throws Exception {
                        return newsService.getAllNews();
                    }

                    @Override
                    protected void done() {

                        newsContainer.removeAll();

                        try {

                            List<News> newsList = get();

                            if (newsList.isEmpty()) {

                                JLabel empty = new JLabel(
                                        "Пока нет опубликованных новостей."
                                );

                                empty.setForeground(Color.LIGHT_GRAY);

                                newsContainer.add(empty);

                            } else {

                                for (News news : newsList) {

                                    newsContainer.add(
                                            createNewsCard(news)
                                    );

                                    newsContainer.add(
                                            Box.createVerticalStrut(15)
                                    );
                                }
                            }

                        } catch (Exception e) {

                            e.printStackTrace();

                            JLabel error = new JLabel(
                                    "Не удалось загрузить новости."
                            );

                            error.setForeground(Color.RED);

                            newsContainer.add(error);
                        }

                        newsContainer.revalidate();
                        newsContainer.repaint();
                    }
                };

        worker.execute();
    }

    // Создание карточки
    private JPanel createNewsCard(News news) {

        JPanel card = new JPanel();

        card.setLayout(
                new BoxLayout(card, BoxLayout.Y_AXIS)
        );

        card.setBackground(CARD);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(60, 75, 100)
                        ),
                        BorderFactory.createEmptyBorder(
                                20, 25, 20, 25
                        )
                )
        );

        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Заголовок
        JLabel title = new JLabel(news.getTitle());

        title.setFont(
                new Font("Arial", Font.BOLD, 20)
        );

        title.setForeground(Color.WHITE);

        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Текст
        JTextArea content = new JTextArea(news.getContent());

        content.setFont(
                new Font("Arial", Font.PLAIN, 15)
        );

        content.setForeground(
                new Color(200, 210, 225)
        );

        content.setBackground(CARD);

        content.setLineWrap(true);
        content.setWrapStyleWord(true);
        content.setEditable(false);
        content.setFocusable(false);

        content.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Автор и дата
        String date = "";

        if (news.getCreatedAt() != null) {

            date = new SimpleDateFormat(
                    "dd.MM.yyyy HH:mm"
            ).format(news.getCreatedAt());
        }

        JLabel info = new JLabel(
                "<html>Автор: <font color='#69A5FF'><u>"
                        + news.getAuthor()
                        + "</u></font>  |  "
                        + date
                        + "</html>"
        );

        info.setCursor(new Cursor(Cursor.HAND_CURSOR));

        info.setCursor(new Cursor(Cursor.HAND_CURSOR));

        info.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {

                if (news.getAuthorId() > 0) {
                    openUserProfile(news.getAuthorId());
                } else {
                    JOptionPane.showMessageDialog(
                            NewsPanel.this,
                            "Профиль автора недоступен.",
                            "Информация",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                }
            }
        });

        info.setFont(
                new Font("Arial", Font.PLAIN, 12)
        );

        info.setForeground(
                new Color(130, 150, 180)
        );

        info.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(title);
        card.add(Box.createVerticalStrut(12));
        card.add(content);
        card.add(Box.createVerticalStrut(15));
        card.add(info);

        if (news.getImage() != null) {

            try {
                BufferedImage image = ImageIO.read(
                        new ByteArrayInputStream(news.getImage())
                );

                if (image != null) {

                    Image scaled = scaleImageToFit(image, 500, 300);

                    JLabel imageLabel = new JLabel(new ImageIcon(scaled));

                    imageLabel.setCursor(
                            new Cursor(Cursor.HAND_CURSOR)
                    );

                    imageLabel.setToolTipText("Нажмите, чтобы увеличить фотографию");

                    imageLabel.addMouseListener(new java.awt.event.MouseAdapter() {
                        @Override
                        public void mouseClicked(java.awt.event.MouseEvent e) {
                            showFullImage(image);
                        }
                    });

                    imageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

                    card.add(Box.createVerticalStrut(10));
                    card.add(imageLabel);
                }

            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        // Раздел комментариев
        card.add(Box.createVerticalStrut(20));

        // Управление для администратора — внизу публикации
        if ("ADMIN".equals(user.getRole())) {

            card.add(Box.createVerticalStrut(15));

            JPanel buttons = new JPanel(
                    new FlowLayout(FlowLayout.LEFT, 10, 0)
            );

            buttons.setBackground(CARD);
            buttons.setAlignmentX(Component.LEFT_ALIGNMENT);

            JButton editButton = new JButton("Изменить");
            JButton deleteButton = new JButton("Удалить");

            editButton.addActionListener(e -> editNews(news));
            deleteButton.addActionListener(e -> deleteNews(news));

            buttons.add(editButton);
            buttons.add(deleteButton);

            card.add(buttons);
        }


        card.add(createCommentsPanel(news));


        card.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE)
        );




        return card;
    }

    // Добавление новости

    private void addNews() {

        JTextField titleField = new JTextField(25);

        JTextArea contentArea = new JTextArea(10, 30);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        contentArea.setMargin(new Insets(10, 10, 10, 10));

        // Переменная для фотографии
        final byte[][] imageBytes = {null};

        // Предпросмотр фотографии
        JLabel imagePreview = new JLabel(
                "Фотография не выбрана",
                SwingConstants.CENTER
        );

        imagePreview.setPreferredSize(new Dimension(400, 150));
        imagePreview.setBorder(BorderFactory.createDashedBorder(
                new Color(160, 175, 195)
        ));
        imagePreview.setForeground(new Color(120, 130, 145));

        // Кнопка выбора фотографии
        JButton chooseImageButton = new JButton("Выбрать фотографию");
        chooseImageButton.setFocusPainted(false);

        chooseImageButton.addActionListener(e -> {

            JFileChooser fileChooser = new JFileChooser();

            fileChooser.setDialogTitle("Выберите фотографию");

            fileChooser.setFileFilter(
                    new javax.swing.filechooser.FileNameExtensionFilter(
                            "Изображения (JPG, PNG, GIF)",
                            "jpg", "jpeg", "png", "gif"
                    )
            );

            int result = fileChooser.showOpenDialog(this);

            if (result == JFileChooser.APPROVE_OPTION) {

                File file = fileChooser.getSelectedFile();

                try {
                    byte[] selectedImage = java.nio.file.Files.readAllBytes(
                            file.toPath()
                    );

                    BufferedImage bufferedImage = ImageIO.read(
                            new ByteArrayInputStream(selectedImage)
                    );

                    if (bufferedImage == null) {
                        throw new IOException("Неподдерживаемый формат изображения");
                    }

                    imageBytes[0] = selectedImage;

                    Image scaledImage = scaleImageToFit(
                            bufferedImage,
                            380,
                            180
                    );

                    imagePreview.setText("");
                    imagePreview.setIcon(new ImageIcon(scaledImage));

                } catch (Exception ex) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Не удалось загрузить изображение: " + ex.getMessage(),
                            "Ошибка",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        });

        // Основная панель
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Заголовок новости");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JLabel contentLabel = new JLabel("Содержание новости");
        contentLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JLabel photoLabel = new JLabel("Фотография");
        photoLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        titleField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        JScrollPane textScroll = new JScrollPane(contentArea);
        textScroll.setPreferredSize(new Dimension(400, 160));

        chooseImageButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        imagePreview.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleField.setAlignmentX(Component.LEFT_ALIGNMENT);
        textScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(7));
        panel.add(titleField);

        panel.add(Box.createVerticalStrut(15));
        panel.add(contentLabel);
        panel.add(Box.createVerticalStrut(7));
        panel.add(textScroll);

        panel.add(Box.createVerticalStrut(15));
        panel.add(photoLabel);
        panel.add(Box.createVerticalStrut(7));
        panel.add(chooseImageButton);

        panel.add(Box.createVerticalStrut(10));
        panel.add(imagePreview);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Публикация новости",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            boolean success = newsService.addNews(
                    user,
                    titleField.getText(),
                    contentArea.getText(),
                    imageBytes[0]
            );

            if (success) {

                JOptionPane.showMessageDialog(
                        this,
                        "Новость успешно опубликована!",
                        "Готово",
                        JOptionPane.INFORMATION_MESSAGE
                );

                loadNews();
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Ошибка публикации",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }


    // Редактирование новости
    private void editNews(News news) {

        JTextField titleField = new JTextField(news.getTitle());
        titleField.setFont(new Font("Arial", Font.PLAIN, 15));
        titleField.setBackground(new Color(29, 38, 56));
        titleField.setForeground(Color.WHITE);
        titleField.setCaretColor(Color.WHITE);
        titleField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(65, 82, 110)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        JTextArea contentArea = new JTextArea(news.getContent(), 8, 30);
        contentArea.setFont(new Font("Arial", Font.PLAIN, 14));
        contentArea.setBackground(new Color(29, 38, 56));
        contentArea.setForeground(Color.WHITE);
        contentArea.setCaretColor(Color.WHITE);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JScrollPane contentScroll = new JScrollPane(contentArea);
        contentScroll.setBorder(BorderFactory.createLineBorder(
                new Color(65, 82, 110)
        ));
        contentScroll.setPreferredSize(new Dimension(450, 170));

        // Переменная для новой фотографии
        final byte[][] imageBytes = {null};

        // Предпросмотр текущей фотографии
        JLabel imagePreview = new JLabel(
                "Фотография не выбрана",
                SwingConstants.CENTER
        );
        imagePreview.setPreferredSize(new Dimension(380, 180));
        imagePreview.setForeground(new Color(160, 175, 195));
        imagePreview.setBorder(BorderFactory.createDashedBorder(
                new Color(100, 120, 150)
        ));

        // Если у новости уже есть фотография — показываем её
        if (news.getImage() != null) {
            try {
                BufferedImage currentImage = ImageIO.read(
                        new ByteArrayInputStream(news.getImage())
                );

                if (currentImage != null) {
                    imagePreview.setText("");
                    imagePreview.setIcon(new ImageIcon(
                            scaleImageToFit(currentImage, 380, 180)
                    ));
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        JButton chooseImageButton = new JButton("Выбрать новую фотографию");
        chooseImageButton.setFocusPainted(false);
        chooseImageButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        chooseImageButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();

            fileChooser.setDialogTitle("Выберите фотографию");
            fileChooser.setFileFilter(
                    new javax.swing.filechooser.FileNameExtensionFilter(
                            "Изображения (JPG, PNG, GIF)",
                            "jpg", "jpeg", "png", "gif"
                    )
            );

            if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();

                try {
                    byte[] selectedImage = java.nio.file.Files.readAllBytes(
                            file.toPath()
                    );

                    BufferedImage bufferedImage = ImageIO.read(
                            new ByteArrayInputStream(selectedImage)
                    );

                    if (bufferedImage == null) {
                        throw new IOException("Неподдерживаемый формат изображения");
                    }

                    imageBytes[0] = selectedImage;
                    imagePreview.setText("");
                    imagePreview.setIcon(new ImageIcon(
                            scaleImageToFit(bufferedImage, 380, 180)
                    ));

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Не удалось загрузить изображение: " + ex.getMessage(),
                            "Ошибка",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        });

        // Основная панель
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(CARD);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Заголовок новости");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel contentLabel = new JLabel("Текст новости");
        contentLabel.setForeground(Color.WHITE);
        contentLabel.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel photoLabel = new JLabel("Фотография");
        photoLabel.setForeground(Color.WHITE);
        photoLabel.setFont(new Font("Arial", Font.BOLD, 14));

        titleField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        titleField.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        chooseImageButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        imagePreview.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(8));
        panel.add(titleField);

        panel.add(Box.createVerticalStrut(18));
        panel.add(contentLabel);
        panel.add(Box.createVerticalStrut(8));
        panel.add(contentScroll);

        panel.add(Box.createVerticalStrut(18));
        panel.add(photoLabel);
        panel.add(Box.createVerticalStrut(8));
        panel.add(chooseImageButton);
        panel.add(Box.createVerticalStrut(10));
        panel.add(imagePreview);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Редактирование новости",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        if (titleField.getText().trim().isEmpty()
                || contentArea.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Заполните заголовок и текст новости.",
                    "Проверка данных",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            news.setTitle(titleField.getText().trim());
            news.setContent(contentArea.getText().trim());

// Если выбрана новая фотография — обновляем её.
// Если нет — оставляем старую.
            if (imageBytes[0] != null) {
                news.setImage(imageBytes[0]);
            }

            if (newsService.updateNews(user, news)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Новость успешно обновлена!",
                        "Готово",
                        JOptionPane.INFORMATION_MESSAGE
                );

                loadNews();
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
    // Удаление новости
    private void deleteNews(News news) {

        int result = JOptionPane.showConfirmDialog(
                this,
                "Вы действительно хотите удалить новость?",
                "Удаление новости",
                JOptionPane.YES_NO_OPTION
        );

        if (result != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            if (newsService.deleteNews(user, news.getId())) {

                JOptionPane.showMessageDialog(
                        this,
                        "Новость удалена!"
                );

                loadNews();
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
    // Создание панели комментариев
    private JPanel createCommentsPanel(News news) {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(CARD);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0,
                        new Color(60, 75, 100)),
                BorderFactory.createEmptyBorder(16, 0, 0, 0)
        ));

        JLabel commentsTitle = new JLabel("Комментарии");
        commentsTitle.setFont(new Font("Arial", Font.BOLD, 17));
        commentsTitle.setForeground(Color.WHITE);
        commentsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(commentsTitle);
        panel.add(Box.createVerticalStrut(12));

        JPanel commentsList = new JPanel();
        commentsList.setLayout(new BoxLayout(commentsList, BoxLayout.Y_AXIS));
        commentsList.setBackground(CARD);
        commentsList.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(commentsList);

        // Поле для нового комментария
        JTextArea commentField = new JTextArea(3, 30);
        commentField.setLineWrap(true);
        commentField.setWrapStyleWord(true);
        commentField.setFont(new Font("Arial", Font.PLAIN, 14));
        commentField.setBackground(new Color(29, 38, 56));
        commentField.setForeground(Color.WHITE);
        commentField.setCaretColor(Color.WHITE);
        commentField.setSelectionColor(new Color(65, 105, 170));
        commentField.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JScrollPane commentScroll = new JScrollPane(commentField);
        enableMouseWheelScrolling(commentField);
        enableMouseWheelScrolling(commentScroll);

        commentScroll.setBorder(BorderFactory.createLineBorder(
                new Color(65, 82, 110), 1));
        commentScroll.getViewport().setBackground(new Color(29, 38, 56));
        commentScroll.setPreferredSize(new Dimension(500, 82));
        commentScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        commentScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        boolean canComment = user != null && user.isActive();
        commentField.setEditable(canComment);

        JButton sendButton = new JButton("Отправить");
        sendButton.setFont(new Font("Arial", Font.BOLD, 13));
        sendButton.setBackground(BLUE);
        sendButton.setForeground(Color.WHITE);
        sendButton.setFocusPainted(false);
        sendButton.setBorderPainted(false);
        sendButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        sendButton.setEnabled(canComment);
        sendButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        sendButton.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));

        if (!canComment) {
            commentField.setText("Авторизуйтесь, чтобы оставить комментарий.");
            commentField.setForeground(Color.LIGHT_GRAY);
        }

        sendButton.addActionListener(e -> {
            String text = commentField.getText().trim();

            if (text.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Введите текст комментария!",
                        "Комментарий",
                        JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }

            sendButton.setEnabled(false);

            SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    return commentService.addComment(user, news.getId(), text);
                }

                @Override
                protected void done() {
                    sendButton.setEnabled(true);

                    try {
                        if (get()) {
                            commentField.setText("");
                            loadComments(news, commentsList);
                        } else {
                            JOptionPane.showMessageDialog(
                                    NewsPanel.this,
                                    "Не удалось отправить комментарий."
                            );
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(
                                NewsPanel.this,
                                ex.getCause() != null
                                        ? ex.getCause().getMessage()
                                        : ex.getMessage(),
                                "Ошибка",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            };

            worker.execute();
        });

        panel.add(Box.createVerticalStrut(14));
        panel.add(commentScroll);
        panel.add(Box.createVerticalStrut(8));
        panel.add(sendButton);

        loadComments(news, commentsList);
        return panel;
    }

    // Загрузка комментариев
    private void loadComments(News news, JPanel commentsList) {

        commentsList.removeAll();

        JLabel loading = new JLabel("Загрузка комментариев...");
        loading.setForeground(Color.LIGHT_GRAY);
        loading.setFont(new Font("Arial", Font.PLAIN, 12));
        commentsList.add(loading);

        commentsList.revalidate();
        commentsList.repaint();

        SwingWorker<List<Comment>, Void> worker =
                new SwingWorker<List<Comment>, Void>() {

                    @Override
                    protected List<Comment> doInBackground() throws Exception {
                        return commentService.getComments(news.getId());
                    }

                    @Override
                    protected void done() {
                        commentsList.removeAll();

                        try {
                            List<Comment> comments = get();
                            int total = comments.size();

                            JLabel countLabel = new JLabel(
                                    total == 1
                                            ? "Всего 1 комментарий"
                                            : "Всего комментариев: " + total
                            );
                            countLabel.setForeground(new Color(145, 165, 195));
                            countLabel.setFont(new Font("Arial", Font.BOLD, 12));
                            countLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

                            commentsList.add(countLabel);
                            commentsList.add(Box.createVerticalStrut(10));

                            if (comments.isEmpty()) {
                                JLabel empty = new JLabel(
                                        "Пока нет комментариев. Будьте первым!"
                                );
                                empty.setForeground(new Color(165, 178, 198));
                                empty.setFont(new Font("Arial", Font.ITALIC, 13));
                                empty.setAlignmentX(Component.LEFT_ALIGNMENT);
                                commentsList.add(empty);
                            } else {
                                final int visible = Math.min(
                                        visibleComments.getOrDefault(news.getId(), 4),
                                        total
                                );

                                for (int i = 0; i < visible; i++) {
                                    commentsList.add(createCommentCard(
                                            comments.get(i), news, commentsList
                                    ));
                                    commentsList.add(Box.createVerticalStrut(8));
                                }

                                if (visible < total) {
                                    int remaining = total - visible;
                                    JButton moreButton = new JButton(
                                            "Показать ещё (" + remaining + ")"
                                    );
                                    moreButton.setForeground(new Color(125, 175, 255));
                                    moreButton.setBackground(CARD);
                                    moreButton.setFont(new Font("Arial", Font.BOLD, 12));
                                    moreButton.setFocusPainted(false);
                                    moreButton.setBorderPainted(false);
                                    moreButton.setContentAreaFilled(false);
                                    moreButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
                                    moreButton.setAlignmentX(Component.LEFT_ALIGNMENT);

                                    moreButton.addActionListener(e -> {
                                        int nextVisible = Math.min(visible + 4, total);
                                        visibleComments.put(news.getId(), nextVisible);
                                        loadComments(news, commentsList);
                                    });

                                    commentsList.add(moreButton);
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();

                            JLabel error = new JLabel(
                                    "Не удалось загрузить комментарии."
                            );
                            error.setForeground(new Color(255, 130, 130));
                            commentsList.add(error);
                        }

                        commentsList.revalidate();
                        commentsList.repaint();

                        SwingUtilities.invokeLater(() -> {
                            newsContainer.revalidate();
                            newsContainer.repaint();
                        });
                    }
                };

        worker.execute();
    }

    // Карточка одного комментария
    private JPanel createCommentCard(
            Comment comment,
            News news,
            JPanel commentsList
    ) {
        final Color commentBg = new Color(39, 49, 68);
        final Color borderColor = new Color(59, 75, 101);

        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(commentBg);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.setColor(borderColor);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.dispose();
            }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(13, 15, 11, 15));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Верхняя часть: аватар, имя пользователя и дата
        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setOpaque(false);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);

        String username = comment.getUsername() == null
                ? "Пользователь" : comment.getUsername().trim();
        String initial = username.isEmpty()
                ? "?" : username.substring(0, 1).toUpperCase();

        JLabel avatar = new JLabel(initial, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(55, 91, 145));
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.setColor(new Color(225, 237, 255));
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                        (getWidth() - fm.stringWidth(getText())) / 2,
                        (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        avatar.setFont(new Font("Arial", Font.BOLD, 15));
        avatar.setForeground(Color.WHITE);
        avatar.setPreferredSize(new Dimension(36, 36));
        avatar.setMinimumSize(new Dimension(36, 36));
        avatar.setMaximumSize(new Dimension(36, 36));
        avatar.setOpaque(false);

        JPanel authorInfo = new JPanel();
        authorInfo.setLayout(new BoxLayout(authorInfo, BoxLayout.Y_AXIS));
        authorInfo.setOpaque(false);

        JLabel author = new JLabel(username);
        author.setFont(new Font("Arial", Font.BOLD, 13));
        author.setForeground(new Color(132, 180, 255));
        author.setCursor(new Cursor(Cursor.HAND_CURSOR));
        author.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (comment.getUserId() > 0) {
                    openUserProfile(comment.getUserId());
                }
            }
        });

        String date = "";
        if (comment.getCreatedAt() != null) {
            date = new SimpleDateFormat("dd.MM.yyyy  •  HH:mm")
                    .format(comment.getCreatedAt());
        }
        JLabel dateLabel = new JLabel(date);
        dateLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        dateLabel.setForeground(new Color(145, 160, 184));

        authorInfo.add(author);
        authorInfo.add(Box.createVerticalStrut(3));
        authorInfo.add(dateLabel);

        header.add(avatar, BorderLayout.WEST);
        header.add(authorInfo, BorderLayout.CENTER);
        card.add(header);
        card.add(Box.createVerticalStrut(10));

        // Текст комментария
        JTextArea text = new JTextArea(comment.getContent());
        text.setFont(new Font("Arial", Font.PLAIN, 13));
        text.setForeground(new Color(222, 229, 241));
        text.setBackground(commentBg);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setEditable(false);
        text.setFocusable(false);
        text.setBorder(BorderFactory.createEmptyBorder(0, 46, 2, 2));
        text.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        card.add(text);

        // Удаление доступно автору комментария и администратору
        boolean canDelete = user != null
                && user.isActive()
                && ("ADMIN".equals(user.getRole())
                || user.getId() == comment.getUserId());

        if (canDelete) {
            JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            actions.setOpaque(false);
            actions.setAlignmentX(Component.LEFT_ALIGNMENT);

            JButton deleteButton = new JButton("Удалить");
            deleteButton.setFont(new Font("Arial", Font.PLAIN, 11));
            deleteButton.setForeground(new Color(238, 133, 143));
            deleteButton.setBackground(commentBg);
            deleteButton.setFocusPainted(false);
            deleteButton.setBorderPainted(false);
            deleteButton.setContentAreaFilled(false);
            deleteButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

            deleteButton.addActionListener(e -> {
                int result = JOptionPane.showConfirmDialog(
                        NewsPanel.this,
                        "Удалить этот комментарий?",
                        "Удаление комментария",
                        JOptionPane.YES_NO_OPTION
                );
                if (result != JOptionPane.YES_OPTION) return;

                deleteButton.setEnabled(false);
                SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
                    @Override
                    protected Boolean doInBackground() throws Exception {
                        return commentService.deleteComment(user, comment.getId());
                    }

                    @Override
                    protected void done() {
                        try {
                            if (get()) {
                                loadComments(news, commentsList);
                            } else {
                                deleteButton.setEnabled(true);
                                JOptionPane.showMessageDialog(NewsPanel.this,
                                        "Не удалось удалить комментарий.");
                            }
                        } catch (Exception ex) {
                            deleteButton.setEnabled(true);
                            JOptionPane.showMessageDialog(
                                    NewsPanel.this,
                                    ex.getCause() != null
                                            ? ex.getCause().getMessage()
                                            : ex.getMessage(),
                                    "Ошибка",
                                    JOptionPane.ERROR_MESSAGE
                            );
                        }
                    }
                };
                worker.execute();
            });

            actions.add(deleteButton);
            card.add(Box.createVerticalStrut(5));
            card.add(actions);
        }

        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        return card;
    }


    private void showFullImage(BufferedImage originalImage) {

        Window window = SwingUtilities.getWindowAncestor(this);

        JDialog dialog = new JDialog(window);
        dialog.setUndecorated(true);
        dialog.setModal(true);
        dialog.setBackground(new Color(0, 0, 0, 0));

        JPanel background = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                // Лёгкое затемнение заднего интерфейса
                g.setColor(new Color(0, 0, 0, 100));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        background.setOpaque(false);

        JLabel imageLabel = new JLabel();
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Масштабируем фотографию под размер окна
        Runnable resizeImage = () -> {
            int maxWidth = background.getWidth() - 100;
            int maxHeight = background.getHeight() - 100;

            if (maxWidth <= 0 || maxHeight <= 0) return;

            Image scaled = scaleImageToFit(
                    originalImage,
                    maxWidth,
                    maxHeight
            );

            imageLabel.setIcon(new ImageIcon(scaled));
        };

        background.add(imageLabel);
        dialog.setContentPane(background);

        // Закрытие при клике вне фотографии
        background.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getSource() == background) {
                    dialog.dispose();
                }
            }
        });

        // Закрытие при клике по фотографии
        imageLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                dialog.dispose();
            }
        });

        // Закрытие клавишей Escape
        dialog.getRootPane().registerKeyboardAction(
                e -> dialog.dispose(),
                KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        // Размер окна — по размеру приложения
        if (window != null) {
            dialog.setBounds(window.getBounds());
        } else {
            dialog.setSize(Toolkit.getDefaultToolkit().getScreenSize());
            dialog.setLocationRelativeTo(null);
        }

        SwingUtilities.invokeLater(resizeImage);

        dialog.setVisible(true);
    }


    private Image scaleImageToFit(Image image, int maxWidth, int maxHeight) {

        int originalWidth = image.getWidth(null);
        int originalHeight = image.getHeight(null);

        if (originalWidth <= 0 || originalHeight <= 0) {
            return image;
        }

        double scale = Math.min(
                (double) maxWidth / originalWidth,
                (double) maxHeight / originalHeight
        );

        // Не увеличиваем маленькие фотографии
        scale = Math.min(scale, 1.0);

        int newWidth = (int) (originalWidth * scale);
        int newHeight = (int) (originalHeight * scale);

        return image.getScaledInstance(
                newWidth,
                newHeight,
                Image.SCALE_SMOOTH
        );
    }

    private void enableMouseWheelScrolling(Component component) {

        component.addMouseWheelListener(e -> {

            // Находим основную панель прокрутки новостей
            JScrollPane scrollPane = (JScrollPane)
                    SwingUtilities.getAncestorOfClass(
                            JScrollPane.class,
                            newsContainer
                    );

            if (scrollPane == null) {
                return;
            }

            JScrollBar scrollBar =
                    scrollPane.getVerticalScrollBar();

            // Определяем направление прокрутки
            int rotation = e.getWheelRotation();

            int step = scrollBar.getUnitIncrement()
                    * 3 * rotation;

            int newValue = scrollBar.getValue() + step;

            // Ограничиваем прокрутку границами ленты
            newValue = Math.max(
                    scrollBar.getMinimum(),
                    Math.min(
                            newValue,
                            scrollBar.getMaximum()
                                    - scrollBar.getVisibleAmount()
                    )
            );

            scrollBar.setValue(newValue);

            // Не передаём событие вложенным компонентам
            e.consume();
        });
    }

    private void openUserProfile(int userId) {

        Window window = SwingUtilities.getWindowAncestor(this);

        UserProfileDialog dialog = new UserProfileDialog(
                window,
                userId
        );

        dialog.setVisible(true);
    }
}
