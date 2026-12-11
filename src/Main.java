import ui.LoginFrame;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {
                System.out.println("MAIN ЗАПУЩЕН!");

                System.out.println("SWING ЗАПУЩЕН!");

                UIManager.setLookAndFeel(
                        UIManager.getSystemLookAndFeelClassName()
                );
            } catch (Exception e) {
                e.printStackTrace();
            }

            System.out.println("ОТКРЫВАЕМ LOGIN FRAME!");


            new LoginFrame().setVisible(true);
        });
    }
}