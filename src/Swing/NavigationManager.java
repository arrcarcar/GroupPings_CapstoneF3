package Swing;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

/** Owns the screen flow: history, titles, window sizes, and logout whenever a public screen is shown. */
public class NavigationManager {
    private static final Dimension NORMAL = new Dimension(600, 400);
    private static final Dimension WIDE = new Dimension(780, 520);

    private record Screen(JPanel window, String subtitle) {
    }

    private final JFrame frame;
    private final JPanel root;
    private final String appTitle;
    private final JPanel homeWindow;
    private final Runnable onPublicScreen;
    private final PanelManager panels = new PanelManager();
    private final Deque<Screen> history = new ArrayDeque<>();
    private final Set<JPanel> publicWindows = new HashSet<>();
    private final Set<JPanel> wideWindows = new HashSet<>();
    private Screen current;

    /** Remembers the frame, root panel and home window. */
    public NavigationManager(JFrame frame, JPanel root, String appTitle, JPanel homeWindow, Runnable onPublicScreen) {
        this.frame = frame;
        this.root = root;
        this.appTitle = appTitle;
        this.homeWindow = homeWindow;
        this.onPublicScreen = onPublicScreen;
    }

    /** Registers every window the app can show. */
    public void register(JPanel... windows) {
        panels.add(windows);
    }

    /** Marks windows where nobody is logged in. */
    public void markPublic(JPanel... windows) {
        publicWindows.addAll(Arrays.asList(windows));
    }

    /** Marks windows that need the larger frame size. */
    public void markWide(JPanel... windows) {
        wideWindows.addAll(Arrays.asList(windows));
    }

    /** Builds the Navigate menu (Back, Back to Welcome) so every screen can be left without extra form buttons. */
    public JMenuBar menuBar() {
        JMenuItem back = new JMenuItem("Back");
        back.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, InputEvent.ALT_DOWN_MASK));
        back.addActionListener(e -> back());
        JMenuItem welcome = new JMenuItem("Back to Welcome (log out)");
        welcome.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_H, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()));
        welcome.addActionListener(e -> home());
        JMenu navigate = new JMenu("Navigate");
        navigate.add(back);
        navigate.add(welcome);
        JMenuBar bar = new JMenuBar();
        bar.add(navigate);
        return bar;
    }

    /** Shows a window and remembers the previous one for Back. */
    public void go(JPanel window, String subtitle) {
        if (current != null && current.window() != window) {
            history.push(current);
        }
        display(new Screen(window, subtitle));
    }

    /** Returns to the previous window. */
    public void back() {
        if (!history.isEmpty()) {
            display(history.pop());
        }
    }

    /** Clears the history and shows the welcome window. */
    public void home() {
        history.clear();
        display(new Screen(homeWindow, "Welcome"));
    }

    /** Shows a screen, sets the title and size, and logs out on public screens. */
    private void display(Screen screen) {
        current = screen;
        panels.show(screen.window());
        if (publicWindows.contains(screen.window())) {
            onPublicScreen.run();
        }
        frame.setTitle(appTitle + " - " + screen.subtitle());
        resize(wideWindows.contains(screen.window()) ? WIDE : NORMAL);
        root.revalidate();
        root.repaint();
    }

    /** Resizes and re-centres the frame only when the size changes. */
    private void resize(Dimension size) {
        if (!frame.getSize().equals(size)) {
            frame.setSize(size);
            frame.setLocationRelativeTo(null);
        }
    }
}
