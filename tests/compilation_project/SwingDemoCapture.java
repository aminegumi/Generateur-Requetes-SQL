package compilation_project;

import java.awt.Component;
import java.awt.Container;
import java.awt.Frame;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

public final class SwingDemoCapture {
    private static <T extends Component> void collect(Container root, Class<T> type, List<T> matches) {
        for (Component child : root.getComponents()) {
            if (type.isInstance(child)) matches.add(type.cast(child));
            if (child instanceof Container) collect((Container) child, type, matches);
        }
    }

    public static void main(String[] args) throws Exception {
        Main.main(new String[0]);
        Robot robot = new Robot();
        robot.waitForIdle();
        final JFrame[] window = new JFrame[1];
        SwingUtilities.invokeAndWait(() -> {
            for (Frame frame : Frame.getFrames()) {
                if (frame instanceof JFrame && frame.isShowing()) {
                    window[0] = (JFrame) frame;
                    break;
                }
            }
            if (window[0] == null) throw new AssertionError("Application window not found");
            List<JTextArea> areas = new ArrayList<>();
            collect(window[0], JTextArea.class, areas);
            JTextArea input = areas.stream().filter(JTextArea::isEditable).findFirst().orElseThrow();
            JTextArea output = areas.stream().filter(a -> !a.isEditable()).findFirst().orElseThrow();
            input.setText("table users:\n- id (entier, clé primaire, auto)\n- name (texte, requis)\n- email (texte, unique)\n");
            List<JButton> buttons = new ArrayList<>();
            collect(window[0], JButton.class, buttons);
            JButton generate = buttons.stream().filter(b -> b.getText() != null && b.getText().contains("SQL")).findFirst().orElseThrow();
            generate.doClick();
            if (!output.getText().contains("CREATE TABLE `users`")) throw new AssertionError("Expected SQL not displayed");
        });
        robot.waitForIdle();
        Thread.sleep(250);
        Rectangle bounds = window[0].getBounds();
        BufferedImage screenshot = robot.createScreenCapture(bounds);
        File out = new File("demo-screenshots/sql-generator.png");
        out.getParentFile().mkdirs();
        ImageIO.write(screenshot, "png", out);
        SwingUtilities.invokeAndWait(() -> window[0].dispose());
        System.out.println("Swing demo verified; screenshot captured");
    }
}
