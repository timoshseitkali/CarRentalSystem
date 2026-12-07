package carrental;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public final class AppStyle {
    private static final Color BACKGROUND = new Color(240, 244, 249);
    private static final Color SURFACE = Color.WHITE;
    private static final Color PRIMARY = new Color(30, 91, 170);
    private static final Color TEXT = new Color(28, 43, 62);
    private static final Color MUTED = new Color(77, 94, 113);
    private static final Color SIDEBAR = new Color(25, 42, 64);
    private static final Color BORDER = new Color(205, 217, 231);
    private static final Color SELECTION = new Color(220, 234, 251);
    private static final Font BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
    private static final Font BOLD = BODY.deriveFont(Font.BOLD);
    private static final Font TITLE = BOLD.deriveFont(28f);

    private AppStyle() {}

    public static void page(JPanel panel) {
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(24, 24, 22, 24));
    }

    public static void sidebar(JPanel panel) {
        panel.setBackground(SIDEBAR);
        panel.setBorder(new EmptyBorder(24, 16, 24, 16));
    }

    public static void card(JPanel panel) {
        panel.setBackground(SURFACE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), new EmptyBorder(16, 16, 16, 16)));
    }

    public static void title(JLabel label) {
        label.setFont(TITLE);
        label.setForeground(TEXT);
    }

    public static void label(JLabel label) {
        label.setFont(BODY);
        label.setForeground(TEXT);
    }

    public static void status(JLabel label) {
        label.setFont(BODY);
        label.setForeground(MUTED);
    }

    public static void sidebarTitle(JLabel label) {
        label.setFont(BOLD.deriveFont(17f));
        label.setForeground(SURFACE);
    }

    public static void navigation(JToggleButton button) {
        button.setFont(BOLD);
        button.setForeground(TEXT);
        button.setBackground(SURFACE);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMargin(new Insets(9, 12, 9, 12));
    }

    public static void button(JButton button, boolean primary) {
        button.setFont(BOLD);
        button.setForeground(primary ? SURFACE : TEXT);
        button.setBackground(primary ? PRIMARY : SURFACE);
        button.setMargin(new Insets(8, 12, 8, 12));
        button.setOpaque(true);
    }

    public static void table(JTable table) {
        table.setFont(BODY);
        table.setForeground(TEXT);
        table.setBackground(SURFACE);
        table.setSelectionBackground(SELECTION);
        table.setSelectionForeground(TEXT);
        table.setGridColor(BORDER);
        table.setRowHeight(32);
        table.getTableHeader().setFont(BOLD);
        table.getTableHeader().setForeground(TEXT);
        table.getTableHeader().setBackground(BACKGROUND);
    }

    public static void textField(JTextField field) {
        field.setFont(BODY);
        field.setForeground(TEXT);
        field.setBackground(SURFACE);
        field.setMargin(new Insets(4, 6, 4, 6));
    }

    public static void comboBox(JComboBox<?> combo) {
        combo.setFont(BODY);
        combo.setForeground(TEXT);
        combo.setBackground(SURFACE);
    }

    public static void choice(AbstractButton button) {
        button.setFont(BODY);
        button.setForeground(TEXT);
        button.setOpaque(false);
    }

    public static void spinner(JSpinner spinner) {
        spinner.setFont(BODY);
        spinner.setForeground(TEXT);
        spinner.setBackground(SURFACE);
        if (spinner.getEditor() instanceof JSpinner.DefaultEditor editor) {
            textField(editor.getTextField());
        }
    }

    public static void textArea(JTextArea area) {
        area.setFont(BODY);
        area.setForeground(TEXT);
        area.setBackground(SURFACE);
        area.setMargin(new Insets(8, 8, 8, 8));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
    }

    public static void progressBar(JProgressBar bar) {
        bar.setFont(BOLD);
        bar.setForeground(PRIMARY);
        bar.setBackground(BACKGROUND);
        bar.setStringPainted(true);
    }

    public static void tabs(JTabbedPane tabs) {
        tabs.setFont(BOLD);
        tabs.setForeground(TEXT);
        tabs.setBackground(BACKGROUND);
    }

    public static void scrollPane(JScrollPane pane) {
        pane.setBorder(BorderFactory.createLineBorder(BORDER));
        pane.getViewport().setBackground(SURFACE);
    }
}
