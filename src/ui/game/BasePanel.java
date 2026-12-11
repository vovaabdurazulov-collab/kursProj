
package ui.game;

import model.game.GameResource;
import service.game.GameService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public abstract class BasePanel extends JPanel {

    protected final int userId;
    protected final GameService gameService;

    protected JLabel resourcesLabel;
    protected JLabel statusLabel;

    protected final Timer refreshTimer;
    protected boolean loading = false;

    protected JPanel content;

    protected BasePanel(int userId, String title) {

        this.userId = userId;
        this.gameService = new GameService();

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(new Color(30, 34, 42));

        // Заголовок
        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(
                new Font("Arial", Font.BOLD, 20)
        );

        // Ресурсы
        resourcesLabel = new JLabel("Загрузка ресурсов...");
        resourcesLabel.setForeground(
                new Color(120, 220, 150)
        );
        resourcesLabel.setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        JPanel header = new JPanel(
                new GridLayout(2, 1, 5, 5)
        );

        header.setOpaque(false);
        header.add(titleLabel);
        header.add(resourcesLabel);

        add(header, BorderLayout.NORTH);

        // Основное содержимое
        content = new JPanel(new BorderLayout());
        content.setOpaque(false);

        add(content, BorderLayout.CENTER);
        content.add(createContent(), BorderLayout.CENTER);

        // Статус
        statusLabel = new JLabel(" ");
        statusLabel.setForeground(Color.LIGHT_GRAY);

        add(statusLabel, BorderLayout.SOUTH);

        // Таймер обновления
        refreshTimer = new Timer(
                1000,
                e -> refreshData()
        );

        refreshTimer.start();
    }

    // Получение основной панели содержимого
    protected abstract JComponent createContent();

    // Обновление данных конкретной панели
    protected abstract void updateContent();

    // Обновление ресурсов
    protected void updateResources(GameResource resources) {

        if (resources == null) {
            resourcesLabel.setText("Ресурсы недоступны");
            return;
        }

        resourcesLabel.setText(
                "Энергия: " + resources.getEnergy()
                        + "   |   Данные: " + resources.getDataPoints()
                        + "   |   Металл: " + resources.getMetal()
        );
    }

    // Загрузка ресурсов в фоновом потоке
    protected void refreshData() {

        if (loading) {
            return;
        }

        loading = true;

        new SwingWorker<GameResource, Void>() {

            @Override
            protected GameResource doInBackground()
                    throws Exception {

                return gameService.collectResources(userId);
            }

            @Override
            protected void done() {

                loading = false;

                try {
                    GameResource resources = get();

                    updateResources(resources);

                    // Обновление данных дочерней панели
                    updateContent();

                    statusLabel.setText("Данные обновлены");

                } catch (Exception e) {

                    statusLabel.setText(
                            "Не удалось обновить данные"
                    );

                    e.printStackTrace();
                }
            }

        }.execute();
    }

    // Установка сообщения статуса
    protected void setStatus(String message) {
        statusLabel.setText(message);
    }

    // Остановка панели при закрытии окна
    public void stopPanel() {
        refreshTimer.stop();
    }
}
