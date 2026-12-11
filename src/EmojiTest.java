import javax.swing.*;
import java.awt.*;

public class EmojiTest {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("Emoji Test");

            frame.setSize(500, 200);
            frame.setDefaultCloseOperation(
                    JFrame.EXIT_ON_CLOSE
            );

            JLabel label = new JLabel(
                    "👍 ❤️ 😂 🔥 😮 😢"
            );

            label.setFont(
                    new Font("Segoe UI Emoji", Font.PLAIN, 40)
            );

            frame.add(label);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}