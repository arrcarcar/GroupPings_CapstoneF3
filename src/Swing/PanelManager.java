package Swing;

import javax.swing.JPanel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Keeps navigation in one place: exactly one registered window is visible at a time. */
public class PanelManager {
    private final List<JPanel> panels = new ArrayList<>();

    /** Registers windows. */
    public void add(JPanel... newPanels) {
        panels.addAll(Arrays.asList(newPanels));
    }

    /** Shows one registered window and hides the others. */
    public void show(JPanel target) {
        if (!panels.contains(target)) {
            throw new IllegalArgumentException("Panel is not registered with this PanelManager.");
        }
        panels.forEach(panel -> panel.setVisible(panel == target));
    }
}
