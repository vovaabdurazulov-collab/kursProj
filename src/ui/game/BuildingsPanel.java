
package ui.game;

import model.game.GameBuilding;
import service.game.BuildingService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class BuildingsPanel extends BasePanel {

    private final BuildingService buildingService;
    private final JPanel buildingList;

    private static final String[] TYPES = {
            "ENERGY_STATION",
            "DATA_CENTER",
            "METAL_FACTORY",
            "LABORATORY",
            "DEFENSE_TOWER",
            "MAIN_SERVER"
    };

    private static final String[] NAMES = {
            "Энергостанция",
            "Центр данных",
            "Металлургический завод",
            "Лаборатория",
            "Оборонная башня",
            "Главный сервер"
    };

    private static final String[] ICONS = {
            "⚡", "◈", "◆", "⌘", "🛡", "⌂"
    };

    public BuildingsPanel(int userId) {
        super(userId, "УПРАВЛЕНИЕ КОЛОНИЕЙ");

        buildingService = new BuildingService();

        buildingList = new JPanel();
        buildingList.setLayout(
                new BoxLayout(buildingList, BoxLayout.Y_AXIS)
        );
        buildingList.setBackground(new Color(13, 20, 35));

        JScrollPane scroll = new JScrollPane(buildingList);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(
                new Color(13, 20, 35)
        );

        setContent(scroll);

        JButton buildButton = new JButton("+ ПОСТРОИТЬ ЗДАНИЕ");
        styleButton(buildButton);

        buildButton.addActionListener(e -> showBuildDialog());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setOpaque(false);
        top.add(buildButton);

        content.add(top, BorderLayout.NORTH);

        startPanel();
    }

    private void showBuildDialog() {
        String selected = (String) JOptionPane.showInputDialog(
                this,
                "Выберите сооружение для строительства:",
                "СТРОИТЕЛЬСТВО",
                JOptionPane.PLAIN_MESSAGE,
                null,
                NAMES,
                NAMES[0]
        );

        if (selected == null) return;

        int index = java.util.Arrays.asList(NAMES).indexOf(selected);

        setStatus("Строительство: " + selected);

        new SwingWorker<GameBuilding, Void>() {

            @Override
            protected GameBuilding doInBackground() throws Exception {
                List<GameBuilding> buildings =
                        buildingService.getBuildings(userId);

                boolean[][] occupied = new boolean[10][10];

                if (buildings != null) {
                    for (GameBuilding b : buildings) {
                        int x = b.getPositionX();
                        int y = b.getPositionY();

                        if (x >= 0 && x < 10 && y >= 0 && y < 10) {
                            occupied[x][y] = true;
                        }
                    }
                }

                for (int y = 0; y < 10; y++) {
                    for (int x = 0; x < 10; x++) {
                        if (!occupied[x][y]) {
                            return buildingService.build(
                                    userId,
                                    TYPES[index],
                                    x,
                                    y
                            );
                        }
                    }
                }

                return null;
            }

            @Override
            protected void done() {
                try {
                    GameBuilding result = get();

                    if (result != null) {
                        setStatus("Здание успешно построено!");
                    } else {
                        setStatus(
                                "Недостаточно ресурсов или нет свободных секторов"
                        );
                    }

                    refreshData();

                } catch (Exception ex) {
                    setStatus("Ошибка строительства");
                    ex.printStackTrace();
                }
            }

        }.execute();
    }



    @Override
    protected void updateContent() {
        new SwingWorker<List<GameBuilding>, Void>() {

            @Override
            protected List<GameBuilding> doInBackground()
                    throws Exception {
                return buildingService.getBuildings(userId);
            }

            @Override
            protected void done() {
                try {
                    updateBuildingList(get());
                } catch (Exception e) {
                    setStatus("Ошибка загрузки зданий");
                    e.printStackTrace();
                }
            }

        }.execute();
    }

    private void updateBuildingList(List<GameBuilding> buildings) {
        buildingList.removeAll();

        if (buildings == null || buildings.isEmpty()) {
            JLabel empty = new JLabel(
                    "Колония пока не имеет построек"
            );
            empty.setForeground(Color.LIGHT_GRAY);
            buildingList.add(empty);
        } else {
            for (GameBuilding building : buildings) {
                buildingList.add(createBuildingCard(building));
                buildingList.add(Box.createVerticalStrut(12));
            }
        }

        buildingList.revalidate();
        buildingList.repaint();
    }

    private JPanel createBuildingCard(GameBuilding building) {
        JPanel card = new JPanel(new BorderLayout(15, 10));
        card.setBackground(new Color(26, 40, 62));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(48, 75, 105)),
                new EmptyBorder(15, 15, 15, 15)
        ));

        int index = java.util.Arrays.asList(TYPES)
                .indexOf(building.getBuildingType());

        String name = index >= 0 ? NAMES[index] : building.getBuildingType();
        String icon = index >= 0 ? ICONS[index] : "◆";

        JLabel picture = new JLabel(icon, SwingConstants.CENTER);
        picture.setFont(new Font("Arial", Font.BOLD, 35));
        picture.setForeground(new Color(65, 200, 255));
        picture.setPreferredSize(new Dimension(65, 65));

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JLabel title = new JLabel(name);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 16));

        JLabel level = new JLabel(
                "Уровень " + building.getLevel()
        );
        level.setForeground(new Color(85, 200, 255));

        JLabel position = new JLabel(
                "Сектор: " + building.getPositionX()
                        + " / " + building.getPositionY()
        );
        position.setForeground(Color.LIGHT_GRAY);

        info.add(title);
        info.add(Box.createVerticalStrut(6));
        info.add(level);
        info.add(position);

        JButton upgrade = new JButton();

        if (building.isUpgrading()) {
            upgrade.setText("УЛУЧШАЕТСЯ");
            upgrade.setEnabled(false);
        } else if (building.getLevel() >= 100) {
            upgrade.setText("МАКСИМАЛЬНЫЙ УРОВЕНЬ");
            upgrade.setEnabled(false);
        } else {
            upgrade.setText("УЛУЧШИТЬ");
            upgrade.addActionListener(e ->
                    upgradeBuilding(building.getId())
            );
        }

        styleButton(upgrade);

        card.add(picture, BorderLayout.WEST);
        card.add(info, BorderLayout.CENTER);
        card.add(upgrade, BorderLayout.EAST);

        return card;
    }

    private void upgradeBuilding(int buildingId) {
        setStatus("Запуск улучшения...");

        new SwingWorker<Boolean, Void>() {

            @Override
            protected Boolean doInBackground() throws Exception {
                return buildingService.upgrade(userId, buildingId);
            }

            @Override
            protected void done() {
                try {
                    boolean success = get();

                    setStatus(success
                            ? "Улучшение началось!"
                            : "Недостаточно ресурсов или улучшение невозможно"
                    );

                    refreshData();

                } catch (Exception e) {
                    setStatus("Ошибка улучшения");
                    e.printStackTrace();
                }
            }

        }.execute();
    }

    private void styleButton(JButton button) {
        button.setBackground(new Color(20, 110, 160));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 11));
        button.setBorder(new EmptyBorder(10, 15, 10, 15));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
}
