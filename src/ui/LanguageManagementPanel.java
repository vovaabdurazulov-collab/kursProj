
package ui;

import model.User;
import model.ProgrammingLanguage;
import service.FavoriteService;
import service.LanguageService;

import javax.swing.*;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.List;


public class LanguageManagementPanel extends JPanel {

    private final User user;
    private final LanguageService service = new LanguageService();
    private final FavoriteService favoriteService =
            new FavoriteService();
    private JScrollPane cardsScroll;

    private JPanel cardsPanel;
    private JTextField searchField;

    private List<ProgrammingLanguage> languages = new ArrayList<>();
    private Set<Integer> favoriteIds = new HashSet<>();
    private final Color BACKGROUND = new Color(20, 25, 40);
    private final Color CARD = new Color(30, 38, 60);
    private final Color BLUE = new Color(65, 120, 230);
    private final Color TEXT = Color.WHITE;
    private final Color SECONDARY = new Color(150, 165, 190);

    public LanguageManagementPanel(User user) {

        this.user = user;

        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND);

        setBorder(new EmptyBorder(25, 25, 25, 25));

        createInterface();
        loadLanguages();
    }

    private void createInterface() {

        // Верхняя панель
        JPanel top = new JPanel(new BorderLayout(15, 15));
        top.setOpaque(false);

        JLabel title = new JLabel("Языки программирования");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
                "Изучайте и управляйте языками программирования"
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(SECONDARY);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(7));
        titlePanel.add(subtitle);

        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(240, 38));
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));
        searchField.setBackground(CARD);
        searchField.setForeground(TEXT);
        searchField.setCaretColor(TEXT);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(55, 70, 100)),
                new EmptyBorder(8, 12, 8, 12)
        ));

        searchField.setToolTipText("Поиск языка или автора");

        top.add(titlePanel, BorderLayout.WEST);
        top.add(searchField, BorderLayout.EAST);

        // Панель карточек
        cardsPanel = new CardsContainer();
        cardsPanel.setLayout(new GridLayout(0, 2, 18, 18));
        cardsPanel.setBackground(BACKGROUND);
        cardsPanel.setBorder(new EmptyBorder(5, 5, 5, 5));

        cardsScroll = new JScrollPane(
                cardsPanel,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        cardsScroll.setBorder(null);
        cardsScroll.getViewport().setBackground(BACKGROUND);
        cardsScroll.getVerticalScrollBar().setUnitIncrement(18);

        cardsScroll.getViewport().addComponentListener(
                new ComponentAdapter() {
                    @Override
                    public void componentResized(ComponentEvent e) {
                        updateCardColumns();
                    }
                }
        );

        // Нижняя панель
        // Нижняя панель
        JPanel bottom = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 5)
        );
        bottom.setOpaque(false);

        JButton addButton = createButton("+ Добавить язык");
        JButton refreshButton = createButton("Обновить");
        JButton favoritesButton = createButton("♥ Избранное");

        boolean canEdit =
                user.getRole().equals("ADMIN") ||
                        user.getRole().equals("EDITOR");

        if (canEdit) {
            bottom.add(addButton);
        }

        bottom.add(favoritesButton);
        bottom.add(refreshButton);

        favoritesButton.addActionListener(e -> {
            try {
                showFavorites();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        });


        if (canEdit) {
            bottom.add(addButton);
        }

        bottom.add(refreshButton);

        addButton.addActionListener(e -> addLanguage());
        refreshButton.addActionListener(e -> loadLanguages());

        // Поиск
        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

                    public void insertUpdate(DocumentEvent e) {
                        filterLanguages();
                    }

                    public void removeUpdate(DocumentEvent e) {
                        filterLanguages();
                    }

                    public void changedUpdate(DocumentEvent e) {
                        filterLanguages();
                    }
                }
        );

        // Нижняя панель

        add(top, BorderLayout.NORTH);
        add(cardsScroll, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

    }

    // Создание кнопки
    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(BLUE);
        button.setForeground(TEXT);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(145, 38));

        return button;
    }

    // Загрузка языков
    private void loadLanguages() {

        cardsPanel.removeAll();

        JLabel loading = new JLabel(
                "Загрузка языков...",
                SwingConstants.CENTER
        );

        loading.setForeground(SECONDARY);

        cardsPanel.setLayout(new GridLayout(0, 2, 18, 18));
        cardsPanel.add(loading);

        cardsPanel.revalidate();
        cardsPanel.repaint();

        SwingWorker<List<ProgrammingLanguage>, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected List<ProgrammingLanguage> doInBackground()
                            throws Exception {

                        languages = service.getAll(user);

                        favoriteIds = favoriteService.getFavoriteIds(user);

                        return languages;
                    }

                    @Override
                    protected void done() {
                        try {
                            languages = get();
                            filterLanguages();

                        } catch (Exception ex) {
                            showError(ex);
                        }
                    }
                };

        worker.execute();
    }

    // Поиск
    private void filterLanguages() {

        String query = searchField.getText()
                .trim()
                .toLowerCase(Locale.ROOT);

        List<ProgrammingLanguage> filtered = new ArrayList<>();

        for (ProgrammingLanguage language : languages) {

            String name = language.getName() == null
                    ? "" : language.getName().toLowerCase(Locale.ROOT);

            String author = language.getAuthor() == null
                    ? "" : language.getAuthor().toLowerCase(Locale.ROOT);

            String category = language.getCategoryName() == null
                    ? "" : language.getCategoryName().toLowerCase(Locale.ROOT);

            if (name.contains(query) ||
                    author.contains(query) ||
                    category.contains(query)) {

                filtered.add(language);
            }
        }

        displayCards(filtered);
    }

    // Отображение карточек
    private void displayCards(List<ProgrammingLanguage> list) {
        cardsPanel.removeAll();

        int width = cardsPanel.getWidth();
        int cardWidth = 280;
        int columns = Math.max(1, width / cardWidth);

        cardsPanel.setLayout(new GridLayout(0, columns, 18, 18));

        if (list.isEmpty()) {
            JLabel empty = new JLabel(
                    "Языки программирования не найдены",
                    SwingConstants.CENTER
            );

            empty.setForeground(SECONDARY);
            empty.setFont(new Font("Arial", Font.PLAIN, 17));

            cardsPanel.add(empty);
        } else {
            for (ProgrammingLanguage language : list) {
                cardsPanel.add(createLanguageCard(language));
            }
        }

        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    // Создание одной карточки
    private JPanel createLanguageCard(ProgrammingLanguage language) {

        HoverCard card = new HoverCard();
        card.setLayout(new BorderLayout(10, 12));

        card.setBackground(CARD);
        card.setOpaque(false);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(55, 70, 100), 1
                ),
                new EmptyBorder(18, 18, 18, 18)
        ));

        // Верх карточки
        // Верх карточки
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

// Строка с названием и кнопкой избранного
        JPanel titleRow = new JPanel(new BorderLayout(8, 0));
        titleRow.setOpaque(false);

// Название языка с переносом строк
        JTextArea languageName = new JTextArea(language.getName());
        languageName.setFont(new Font("Arial", Font.BOLD, 22));
        languageName.setForeground(new Color(120, 180, 255));
        languageName.setOpaque(false);
        languageName.setEditable(false);
        languageName.setFocusable(false);
        languageName.setLineWrap(true);
        languageName.setWrapStyleWord(true);
        languageName.setRows(2);
        languageName.setBorder(null);

// Кнопка избранного
        JButton favoriteButton = new JButton();

        boolean favorite = favoriteIds.contains(language.getId());
        favoriteButton.setText(favorite ? "♥" : "♡");

        favoriteButton.setFont(new Font("Arial", Font.BOLD, 25));
        favoriteButton.setForeground(new Color(255, 85, 110));
        favoriteButton.setBackground(CARD);
        favoriteButton.setBorderPainted(false);
        favoriteButton.setFocusPainted(false);
        favoriteButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

// Обработчик избранного — сохраняем твою логику
        favoriteButton.addActionListener(e -> {
            try {
                int languageId = language.getId();

                if (favoriteIds.contains(languageId)) {
                    favoriteService.remove(user, languageId);
                    favoriteIds.remove(languageId);
                    favoriteButton.setText("♡");
                } else {
                    favoriteService.add(user, languageId);
                    favoriteIds.add(languageId);
                    favoriteButton.setText("♥");
                }
            } catch (Exception ex) {
                showError(ex);
            }
        });

// Категория
        JLabel category = new JLabel(
                " " + language.getCategoryName() + " "
        );

        category.setForeground(new Color(160, 195, 255));
        category.setBackground(new Color(45, 65, 100));
        category.setOpaque(true);
        category.setFont(new Font("Arial", Font.BOLD, 11));
        category.setBorder(new EmptyBorder(5, 8, 5, 8));

        JPanel favoritePanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 0, 0)
        );
        favoritePanel.setOpaque(false);
        favoritePanel.add(favoriteButton);

        titleRow.add(languageName, BorderLayout.CENTER);
        titleRow.add(favoritePanel, BorderLayout.EAST);

        header.add(titleRow);
        header.add(Box.createVerticalStrut(8));
        header.add(category);
        // Информация
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        //JLabel name = new JLabel(language.getName());

        //name.setForeground(TEXT);
        //name.setFont(new Font("Arial", Font.BOLD, 21));

        JLabel author = createInfoLabel(
                "Автор: " + language.getAuthor()
        );

        JLabel year = createInfoLabel(
                "Год создания: " + language.getYearCreated()
        );

        JLabel id = createInfoLabel(
                "ID: " + language.getId()
        );

        //info.add(name);
        info.add(Box.createVerticalStrut(12));
        info.add(author);
        info.add(Box.createVerticalStrut(7));
        info.add(year);
        //info.add(Box.createVerticalStrut(7));
        //info.add(id);

        // Кнопки
        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 7, 0)
        );

        actions.setOpaque(false);

        JButton view = createSmallButton("Подробнее");
        actions.add(view);

        boolean canEdit =
                user.getRole().equals("ADMIN") ||
                        user.getRole().equals("EDITOR");

        if (canEdit) {

            JButton edit = createSmallButton("Изменить");
            JButton delete = createSmallButton("Удалить");

            actions.add(edit);
            actions.add(delete);

            edit.addActionListener(e ->
                    showLanguageForm(language)
            );

            delete.addActionListener(e ->
                    deleteLanguage(language)
            );
        }

        view.addActionListener(e -> viewLanguage(language));

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(info, BorderLayout.NORTH);

        card.add(header, BorderLayout.NORTH);
        card.add(center, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);

    // Эффект при наведении
        card.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                card.setHovered(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setHovered(false);
            }

        });


        return card;
    }

    private JLabel createInfoLabel(String text) {

        JLabel label = new JLabel(text);

        label.setFont(new Font("Arial", Font.PLAIN, 13));
        label.setForeground(SECONDARY);

        return label;
    }

    private JButton createSmallButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(new Color(43, 58, 88));
        button.setForeground(TEXT);
        button.setFont(new Font("Arial", Font.BOLD, 11));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        Color normalColor = new Color(43, 58, 88);
        Color hoverColor = new Color(65, 230, 125);

        button.setBackground(normalColor);
        button.setOpaque(true);
        button.setContentAreaFilled(true);

        button.getModel().addChangeListener(e -> {
            ButtonModel model = (ButtonModel) e.getSource();

            button.setBackground(
                    model.isRollover() ? hoverColor : normalColor
            );
        });

        return button;
    }

    // Просмотр языка
    private void viewLanguage(ProgrammingLanguage language) {

        Color background = new Color(25, 30, 45);
        Color cardColor = new Color(35, 42, 60);
        Color accent = new Color(100, 170, 255);
        Color textColor = new Color(230, 235, 245);

        // Главная панель
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setBackground(background);
        panel.setBorder(BorderFactory.createEmptyBorder(22, 25, 22, 25));

        // Заголовок
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(background);

        JLabel title = new JLabel(language.getName());
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(accent);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "Язык программирования · " + language.getYearCreated()
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(new Color(160, 170, 190));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(6));
        header.add(subtitle);

        // Информация о языке
        JPanel info = new JPanel(new GridLayout(3, 1, 5, 8));
        info.setBackground(cardColor);
        info.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(65, 78, 105)),
                BorderFactory.createEmptyBorder(13, 16, 13, 16)
        ));

        addInfoRow(info, "Автор", language.getAuthor(), textColor);
        addInfoRow(info, "Категория", language.getCategoryName(), textColor);
        addInfoRow(info, "Год создания",
                String.valueOf(language.getYearCreated()), textColor);

        // Описание
        JTextArea description = new JTextArea(
                language.getDescription() == null
                        ? "Описание отсутствует"
                        : language.getDescription()
        );

        description.setFont(new Font("Arial", Font.PLAIN, 14));
        description.setForeground(textColor);
        description.setBackground(cardColor);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setEditable(false);
        description.setBorder(
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        );

        JPanel descriptionPanel = new JPanel(new BorderLayout(0, 8));
        descriptionPanel.setBackground(background);

        JLabel descriptionTitle = new JLabel("ОПИСАНИЕ");
        descriptionTitle.setFont(new Font("Arial", Font.BOLD, 12));
        descriptionTitle.setForeground(accent);

        JScrollPane descriptionScroll = new JScrollPane(description);
        descriptionScroll.setBorder(
                BorderFactory.createLineBorder(new Color(65, 78, 105))
        );
        descriptionScroll.getViewport().setBackground(cardColor);

        descriptionPanel.add(descriptionTitle, BorderLayout.NORTH);
        descriptionPanel.add(descriptionScroll, BorderLayout.CENTER);

        // Пример кода
        JTextArea code = new JTextArea(
                language.getExampleCode() == null
                        ? "// Пример кода отсутствует"
                        : language.getExampleCode()
        );

        code.setFont(new Font("Consolas", Font.PLAIN, 14));
        code.setBackground(new Color(18, 23, 35));
        code.setForeground(new Color(150, 220, 170));
        code.setCaretColor(Color.WHITE);
        code.setEditable(false);
        code.setTabSize(4);
        code.setBorder(
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        );
        code.setCaretPosition(0);

        JPanel codePanel = new JPanel(new BorderLayout(0, 8));
        codePanel.setBackground(background);

        JLabel codeTitle = new JLabel("ПРИМЕР КОДА");
        codeTitle.setFont(new Font("Arial", Font.BOLD, 12));
        codeTitle.setForeground(accent);

        JScrollPane codeScroll = new JScrollPane(code);
        codeScroll.setBorder(
                BorderFactory.createLineBorder(new Color(65, 78, 105))
        );
        codeScroll.getViewport().setBackground(new Color(18, 23, 35));

        codePanel.add(codeTitle, BorderLayout.NORTH);
        codePanel.add(codeScroll, BorderLayout.CENTER);

        // Центральная часть
        JPanel content = new JPanel(new GridLayout(2, 1, 0, 15));
        content.setBackground(background);
        content.add(descriptionPanel);
        content.add(codePanel);

        // Сборка
        JPanel top = new JPanel(new BorderLayout(0, 15));
        top.setBackground(background);
        top.add(header, BorderLayout.NORTH);
        top.add(info, BorderLayout.CENTER);

        panel.add(top, BorderLayout.NORTH);
        panel.add(content, BorderLayout.CENTER);

        JDialog dialog = new JDialog(
                (Frame) SwingUtilities.getWindowAncestor(this),
                "Информация о языке программирования",
                Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setContentPane(panel);

// Начальный размер окна
        dialog.setSize(700, 650);

// Минимальный размер
        dialog.setMinimumSize(new Dimension(450, 400));

// Разрешаем изменять размер
        dialog.setResizable(true);

// Располагаем по центру
        dialog.setLocationRelativeTo(this);

// Показываем окно
        dialog.setVisible(true);
    }

    // Добавление и редактирование

    private void showLanguageForm(ProgrammingLanguage language) {

        try {
            List<String> categories = service.getCategories(user);

            Color background = new Color(25, 30, 45);
            Color cardColor = new Color(35, 42, 60);
            Color accent = new Color(100, 170, 255);
            Color textColor = new Color(230, 235, 245);
            Color fieldColor = new Color(45, 53, 73);

            // Поля формы
            JTextField nameField = new JTextField();
            JTextField yearField = new JTextField();
            JTextField authorField = new JTextField();

            JComboBox<String> categoryBox =
                    new JComboBox<>(categories.toArray(new String[0]));

            JTextArea descriptionArea = new JTextArea(5, 25);
            JTextArea codeArea = new JTextArea(9, 25);

            descriptionArea.setLineWrap(true);
            descriptionArea.setWrapStyleWord(true);

            codeArea.setFont(new Font("Consolas", Font.PLAIN, 14));
            codeArea.setBackground(new Color(18, 23, 35));
            codeArea.setForeground(new Color(150, 220, 170));
            codeArea.setCaretColor(Color.WHITE);
            codeArea.setTabSize(4);

            // Заполнение при редактировании
            if (language != null) {
                nameField.setText(language.getName());
                yearField.setText(String.valueOf(language.getYearCreated()));
                authorField.setText(language.getAuthor());
                categoryBox.setSelectedItem(language.getCategoryName());
                descriptionArea.setText(language.getDescription());
                codeArea.setText(language.getExampleCode());
            }

            // Стилизация полей
            JTextField[] fields = {
                    nameField, yearField, authorField
            };

            for (JTextField field : fields) {
                field.setFont(new Font("Arial", Font.PLAIN, 14));
                field.setForeground(textColor);
                field.setBackground(fieldColor);
                field.setCaretColor(Color.WHITE);
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(75, 90, 120)
                        ),
                        BorderFactory.createEmptyBorder(9, 11, 9, 11)
                ));
            }

            categoryBox.setFont(new Font("Arial", Font.PLAIN, 14));
            categoryBox.setForeground(Color.BLACK);
            categoryBox.setBackground(Color.WHITE);

            // Основная панель
            JPanel form = new JPanel(new BorderLayout(0, 18));
            form.setBackground(background);
            form.setBorder(BorderFactory.createEmptyBorder(22, 25, 18, 25));

            // Заголовок
            JPanel header = new JPanel();
            header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
            header.setBackground(background);

            JLabel title = new JLabel(
                    language == null
                            ? "Добавить язык"
                            : "Редактировать язык"
            );

            title.setFont(new Font("Arial", Font.BOLD, 25));
            title.setForeground(accent);

            JLabel subtitle = new JLabel(
                    language == null
                            ? "Заполните информацию о новом языке"
                            : "Измените необходимые данные"
            );

            subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
            subtitle.setForeground(new Color(160, 170, 190));

            header.add(title);
            header.add(Box.createVerticalStrut(6));
            header.add(subtitle);

            // Блок основных данных
            JPanel infoPanel = new JPanel(new GridLayout(0, 2, 12, 12));
            infoPanel.setBackground(cardColor);
            infoPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(
                            new Color(65, 78, 105)
                    ),
                    BorderFactory.createEmptyBorder(15, 15, 15, 15)
            ));

            addFormField(infoPanel, "Название языка", nameField);
            addFormField(infoPanel, "Год создания", yearField);
            addFormField(infoPanel, "Автор", authorField);
            addFormField(infoPanel, "Категория", categoryBox);

            // Описание
            styleTextArea(descriptionArea, textColor, cardColor);

            JPanel descriptionPanel = createFormSection(
                    "ОПИСАНИЕ",
                    new JScrollPane(descriptionArea),
                    background,
                    accent
            );

            // Пример кода
            JScrollPane codeScroll = new JScrollPane(codeArea);
            codeScroll.setBorder(BorderFactory.createLineBorder(
                    new Color(65, 78, 105)
            ));
            codeScroll.getViewport().setBackground(new Color(18, 23, 35));

            JPanel codePanel = createFormSection(
                    "ПРИМЕР КОДА",
                    codeScroll,
                    background,
                    accent
            );

            // Центральная часть
            JPanel content = new JPanel(new GridLayout(2, 1, 0, 15));
            content.setBackground(background);
            content.add(descriptionPanel);
            content.add(codePanel);

            // Верхняя часть
            JPanel top = new JPanel(new BorderLayout(0, 15));
            top.setBackground(background);
            top.add(header, BorderLayout.NORTH);
            top.add(infoPanel, BorderLayout.CENTER);

            form.add(top, BorderLayout.NORTH);
            form.add(content, BorderLayout.CENTER);

            // Кнопки
            JButton saveButton = new JButton("Сохранить");
            JButton cancelButton = new JButton("Отмена");

            styleFormButton(saveButton, accent, Color.BLACK);
            styleFormButton(
                    cancelButton,
                    new Color(65, 75, 95),
                    Color.BLACK
            );

            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            buttons.setBackground(background);
            buttons.add(cancelButton);
            buttons.add(saveButton);

            form.add(buttons, BorderLayout.SOUTH);

            // Диалог
            JDialog dialog = new JDialog(
                    (Frame) SwingUtilities.getWindowAncestor(this),
                    language == null
                            ? "Добавление языка"
                            : "Редактирование языка",
                    Dialog.ModalityType.APPLICATION_MODAL
            );

            dialog.setContentPane(form);
            dialog.setSize(760, 780);
            dialog.setMinimumSize(new Dimension(550, 600));
            dialog.setResizable(true);
            dialog.setLocationRelativeTo(this);

            // Отмена
            cancelButton.addActionListener(e -> dialog.dispose());

            // Сохранение
            saveButton.addActionListener(e -> {

                try {
                    String name = nameField.getText().trim();
                    String author = authorField.getText().trim();
                    String category = (String) categoryBox.getSelectedItem();

                    String description = descriptionArea.getText().trim();
                    String code = codeArea.getText();

                    if (name.isEmpty() || author.isEmpty() || category == null) {
                        throw new IllegalArgumentException(
                                "Заполните обязательные поля!"
                        );
                    }

                    int year;

                    try {
                        year = Integer.parseInt(yearField.getText().trim());

                        if (year < 1 || year > 9999) {
                            throw new NumberFormatException();
                        }

                    } catch (NumberFormatException ex) {
                        throw new IllegalArgumentException(
                                "Введите корректный год создания!"
                        );
                    }

                    boolean success;

                    if (language == null) {
                        success = service.add(
                                user, name, year, author,
                                category, description, code
                        );
                    } else {
                        success = service.update(
                                user, language.getId(),
                                name, year, author,
                                category, description, code
                        );
                    }

                    if (success) {
                        JOptionPane.showMessageDialog(
                                dialog,
                                "Данные успешно сохранены!",
                                "Успешно",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                        dialog.dispose();
                        loadLanguages();

                    } else {
                        JOptionPane.showMessageDialog(
                                dialog,
                                "Не удалось сохранить данные.",
                                "Ошибка",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }

                } catch (Exception ex) {
                    showError(ex);
                }
            });

            dialog.setVisible(true);

        } catch (Exception ex) {
            showError(ex);
        }
    }


    private void addFormField(
            JPanel panel,
            String label,
            JComponent component
    ) {
        JPanel item = new JPanel(new BorderLayout(0, 7));
        item.setBackground(new Color(35, 42, 60));

        JLabel title = new JLabel(label);
        title.setFont(new Font("Arial", Font.BOLD, 12));
        title.setForeground(new Color(175, 190, 215));

        item.add(title, BorderLayout.NORTH);
        item.add(component, BorderLayout.CENTER);

        panel.add(item);
    }

    private void styleTextArea(
            JTextArea area,
            Color textColor,
            Color background
    ) {
        area.setFont(new Font("Arial", Font.PLAIN, 14));
        area.setForeground(textColor);
        area.setBackground(background);
        area.setCaretColor(Color.WHITE);
        area.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
    }

    private JPanel createFormSection(
            String title,
            JComponent content,
            Color background,
            Color accent
    ) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(background);

        JLabel label = new JLabel(title);
        label.setFont(new Font("Arial", Font.BOLD, 12));
        label.setForeground(accent);

        panel.add(label, BorderLayout.NORTH);
        panel.add(content, BorderLayout.CENTER);

        return panel;
    }

    private void styleFormButton(
            JButton button,
            Color background,
            Color foreground
    ) {
        Color hoverColor = background.brighter();

        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(foreground);
        button.setBackground(background);

        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        button.setBorder(BorderFactory.createEmptyBorder(11, 22, 11, 22));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.getModel().addChangeListener(e -> {
            ButtonModel model = (ButtonModel) e.getSource();

            if (model.isRollover()) {
                button.setBackground(hoverColor);
            } else {
                button.setBackground(background);
            }
        });
    }



    private void addLanguage() {

        showLanguageForm(null);
    }

    // Удаление
    private void deleteLanguage(ProgrammingLanguage language) {

        int result = JOptionPane.showConfirmDialog(
                this,
                "Удалить язык " + language.getName() + "?",
                "Подтверждение удаления",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (result != JOptionPane.YES_OPTION) return;

        try {

            service.delete(user, language.getId());

            JOptionPane.showMessageDialog(
                    this,
                    "Язык успешно удалён!"
            );

            loadLanguages();

        } catch (Exception ex) {

            showError(ex);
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


    private void addInfoRow(
            JPanel panel,
            String label,
            String value,
            Color textColor
    ) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(new Color(35, 42, 60));

        JLabel name = new JLabel(label);
        name.setFont(new Font("Arial", Font.PLAIN, 13));
        name.setForeground(new Color(150, 165, 190));

        JLabel data = new JLabel(
                value == null || value.isBlank() ? "Не указано" : value
        );
        data.setFont(new Font("Arial", Font.BOLD, 14));
        data.setForeground(textColor);

        row.add(name, BorderLayout.WEST);
        row.add(data, BorderLayout.EAST);

        panel.add(row);
    }


    private void showFavorites() throws SQLException {
        List<ProgrammingLanguage> favorites =
                favoriteService.getFavorites(user);

        if (favorites == null || favorites.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "У вас пока нет избранных языков.",
                    "Избранное",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        JPanel favoritesPanel = new JPanel(
                new GridLayout(0, 2, 18, 18)
        );
        favoritesPanel.setBackground(BACKGROUND);
        favoritesPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        for (ProgrammingLanguage language : favorites) {
            favoritesPanel.add(createLanguageCard(language));
        }

        JScrollPane scroll = new JScrollPane(favoritesPanel);
        scroll.setBorder(null);
        scroll.setBackground(BACKGROUND);
        scroll.getViewport().setBackground(BACKGROUND);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND);
        mainPanel.add(scroll, BorderLayout.CENTER);

        JDialog dialog = new JDialog(
                SwingUtilities.getWindowAncestor(this),
                "♥ Избранное",
                Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setContentPane(mainPanel);
        dialog.setSize(800, 550);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }




    private class HoverCard extends JPanel {

        private float scale = 1.0f;
        private float targetScale = 1.0f;

        private Color normalColor = CARD;
        private Color hoverColor = new Color(45, 60, 90);

        private Color currentColor = CARD;
        private Color targetColor = CARD;

        private final Timer timer;

        public HoverCard() {
            setOpaque(false);

            timer = new Timer(10, e -> {

                scale += (targetScale - scale) * 0.25f;

                if (Math.abs(scale - targetScale) < 0.002f) {
                    scale = targetScale;
                }

                int r = currentColor.getRed()
                        + (targetColor.getRed() - currentColor.getRed()) / 5;

                int g = currentColor.getGreen()
                        + (targetColor.getGreen() - currentColor.getGreen()) / 5;

                int b = currentColor.getBlue()
                        + (targetColor.getBlue() - currentColor.getBlue()) / 5;

                currentColor = new Color(r, g, b);

                if (currentColor.equals(targetColor)
                        && scale == targetScale) {
                    ((Timer) e.getSource()).stop();
                }

                repaint();
            });
        }

        public void setHovered(boolean hovered) {

            targetScale = hovered ? 1.02f : 1.0f;
            targetColor = hovered ? hoverColor : normalColor;

            timer.start();
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(currentColor);

            g2.fillRoundRect(
                    0, 0,
                    getWidth(), getHeight(),
                    18, 18
            );

            g2.dispose();
        }

        @Override
        public void paint(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.translate(
                    getWidth() * (1 - scale) / 2,
                    getHeight() * (1 - scale) / 2
            );

            g2.scale(scale, scale);

            super.paint(g2);

            g2.dispose();
        }
    }

    private class CardsContainer extends JPanel implements Scrollable {

        public CardsContainer() {
            super();
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(
                Rectangle visibleRect,
                int orientation,
                int direction
        ) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(
                Rectangle visibleRect,
                int orientation,
                int direction
        ) {
            return 100;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    private void updateCardColumns() {
        if (cardsPanel == null || cardsScroll == null) {
            return;
        }

        int width = cardsScroll.getViewport().getExtentSize().width;

        if (width <= 0) {
            return;
        }

        int minCardWidth = 300;
        int gap = 18;

        int columns = Math.max(
                1,
                (width + gap) / (minCardWidth + gap)
        );

        cardsPanel.setLayout(
                new GridLayout(0, columns, gap, gap)
        );

        cardsPanel.revalidate();
        cardsPanel.repaint();
    }


}
