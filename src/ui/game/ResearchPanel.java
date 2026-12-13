
package ui.game;

import model.game.GameResearch;
import service.game.ResearchService;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class ResearchPanel extends BasePanel {

    private final ResearchService researchService;
    private final JPanel researchList;

    public ResearchPanel(int userId) {
        super(userId, "ТЕХНОЛОГИИ И ИССЛЕДОВАНИЯ");

        researchService = new ResearchService();

        researchList = new JPanel();
        researchList.setLayout(
                new BoxLayout(researchList, BoxLayout.Y_AXIS)
        );
        researchList.setBackground(new Color(30, 34, 42));

        JScrollPane scrollPane = new JScrollPane(researchList);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(
                new Color(30, 34, 42)
        );

        setContent(scrollPane);

        updateContent();
    }

    @Override
    protected void updateContent() {

        if (loadingResearch) {
            return;
        }

        loadingResearch = true;
        setStatus("Загрузка исследований...");

        new SwingWorker<List<GameResearch>, Void>() {

            @Override
            protected List<GameResearch> doInBackground()
                    throws Exception {

                return researchService.getResearches(userId);
            }

            @Override
            protected void done() {

                loadingResearch = false;

                try {
                    updateResearchList(get());
                    setStatus("Исследования синхронизированы");

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    setStatus("Загрузка прервана");

                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();

                    cause.printStackTrace();

                    setStatus(cause != null
                            ? cause.getMessage()
                            : "Ошибка загрузки исследований");
                }
            }

        }.execute();
    }

    private boolean loadingResearch = false;

    private void updateResearchList(List<GameResearch> researches) {

        researchList.removeAll();

        if (researches == null || researches.isEmpty()) {

            JLabel empty = new JLabel(
                    "Исследования пока недоступны"
            );

            empty.setForeground(Color.WHITE);
            researchList.add(empty);

        } else {

            for (GameResearch research : researches) {

                researchList.add(createResearchCard(research));
                researchList.add(Box.createVerticalStrut(10));
            }
        }

        researchList.revalidate();
        researchList.repaint();
    }

    private JPanel createResearchCard(GameResearch research) {

        JPanel card = new JPanel(new BorderLayout(10, 8));
        card.setBackground(new Color(26, 40, 62));
        card.setBorder(
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        );

        JLabel name = new JLabel(research.getName());
        name.setForeground(Color.WHITE);
        name.setFont(new Font("Arial", Font.BOLD, 16));

        JLabel description = new JLabel(
                research.getDescription()
        );
        description.setForeground(Color.LIGHT_GRAY);

        JLabel level = new JLabel(
                "Уровень: " + research.getLevel()
                        + " / " + research.getMaxLevel()
        );
        level.setForeground(new Color(85, 200, 255));

        JPanel information = new JPanel();
        information.setOpaque(false);
        information.setLayout(
                new BoxLayout(information, BoxLayout.Y_AXIS)
        );

        information.add(name);
        information.add(Box.createVerticalStrut(5));
        information.add(description);
        information.add(Box.createVerticalStrut(5));
        information.add(level);

        card.add(information, BorderLayout.CENTER);

        JButton actionButton = new JButton();

        if (research.isResearching()) {

            actionButton.setText("ИССЛЕДУЕТСЯ");
            actionButton.setEnabled(false);

        } else if (research.getLevel() >= research.getMaxLevel()) {

            actionButton.setText("ИЗУЧЕНО");
            actionButton.setEnabled(false);

        } else {

            actionButton.setText("ИССЛЕДОВАТЬ");

            actionButton.addActionListener(e ->
                    startResearch(research.getResearchId())
            );
        }

        actionButton.setBackground(new Color(20, 110, 160));
        actionButton.setForeground(Color.WHITE);
        actionButton.setFocusPainted(false);

        card.add(actionButton, BorderLayout.SOUTH);

        return card;
    }

    private void startResearch(int researchId) {

        setStatus("Запуск исследования...");

        new SwingWorker<Boolean, Void>() {

            @Override
            protected Boolean doInBackground() throws Exception {

                return researchService.startResearch(
                        userId,
                        researchId
                );
            }

            @Override
            protected void done() {

                try {

                    if (get()) {
                        setStatus("Исследование запущено!");
                    } else {
                        setStatus(
                                "Недостаточно ресурсов или достигнут максимальный уровень"
                        );
                    }

                    updateContent();

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();
                    setStatus("Запуск исследования прерван");

                } catch (ExecutionException e) {

                    Throwable cause = e.getCause();

                    cause.printStackTrace();

                    setStatus(cause != null
                            ? cause.getMessage()
                            : "Ошибка запуска исследования");
                }
            }

        }.execute();
    }
}
