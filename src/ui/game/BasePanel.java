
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
        if (userId <= 0) {
            throw new IllegalArgumentException("Некорректный ID игрока: " + userId);
        }


        this.userId = userId;
        this.gameService = new GameService();

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(13, 20, 35));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(new Color(85, 210, 255));
        titleLabel.setFont(new Font("Arial", Font.BOLD, 23));

        resourcesLabel = new JLabel("Загрузка ресурсов...");
        resourcesLabel.setForeground(new Color(80, 230, 170));
        resourcesLabel.setFont(new Font("Arial", Font.BOLD, 14));

        JPanel header = new JPanel(new GridLayout(2, 1, 5, 5));
        header.setOpaque(false);
        header.add(titleLabel);
        header.add(resourcesLabel);

        add(header, BorderLayout.NORTH);

        content = new JPanel(new BorderLayout(10, 10));
        content.setOpaque(false);
        add(content, BorderLayout.CENTER);

        statusLabel = new JLabel("Система готова");
        statusLabel.setForeground(new Color(130, 160, 190));
        add(statusLabel, BorderLayout.SOUTH);

        refreshTimer = new Timer(3000, e -> refreshData());
    }

    protected void setContent(JComponent component) {
        content.removeAll();
        content.add(component, BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }

    // Оставляем для совместимости с существующими панелями.


    protected abstract void updateContent();

    protected void updateResources(GameResource resources) {
        if (resources == null) {
            resourcesLabel.setText("Ресурсы недоступны");
            return;
        }

        resourcesLabel.setText(
                "⚡ Энергия: " + resources.getEnergy()
                        + "     ◈ Данные: " + resources.getDataPoints()
                        + "     ◆ Металл: " + resources.getMetal()
        );
    }

    protected void refreshData() {
        if (loading) return;

        loading = true;

        new SwingWorker<GameResource, Void>() {

            @Override
            protected GameResource doInBackground() throws Exception {
                return gameService.collectResources(userId);
            }

            @Override
            protected void done() {
                loading = false;

                try {
                    updateResources(get());
                    updateContent();
                    statusLabel.setText("Система синхронизирована");

                } catch (Exception e) {
                    statusLabel.setText("Ошибка обновления данных: "
                            + e.getMessage());
                    e.printStackTrace();
                }
            }

        }.execute();
    }

    protected void setStatus(String message) {
        statusLabel.setText(message);
    }

    public void startPanel() {
        if (!refreshTimer.isRunning()) {
            refreshTimer.start();
        }
        refreshData();
    }

    public void stopPanel() {
        refreshTimer.stop();
    }
}
