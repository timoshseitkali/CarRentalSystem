package carrental;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.text.ParseException;

public final class ComponentsPanel extends JPanel {
    private final JComboBox<String> category = new JComboBox<>(new String[]{"Economy", "Luxury"});
    private final JCheckBox insurance = new JCheckBox("Дополнительная страховка");
    private final JRadioButton pickup = new JRadioButton("Самовывоз", true);
    private final JRadioButton delivery = new JRadioButton("Доставка");
    private final JSpinner days = new JSpinner(new SpinnerNumberModel(1, 1, 30, 1));
    private final JTextArea notes = new JTextArea(6, 34);
    private final JProgressBar progress = new JProgressBar(0, 100);

    public ComponentsPanel() {
        super(new BorderLayout(0, 16));
        AppStyle.page(this);

        JLabel title = new JLabel("Параметры проката");
        AppStyle.title(title);

        AppStyle.comboBox(category);
        AppStyle.choice(insurance);
        AppStyle.choice(pickup);
        AppStyle.choice(delivery);
        AppStyle.spinner(days);
        AppStyle.textArea(notes);
        AppStyle.progressBar(progress);

        ButtonGroup handover = new ButtonGroup();
        handover.add(pickup);
        handover.add(delivery);
        JPanel handoverOptions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        handoverOptions.setOpaque(false);
        handoverOptions.add(pickup);
        handoverOptions.add(delivery);

        JPanel fields = new JPanel(new GridLayout(0, 2, 14, 12));
        fields.setOpaque(false);
        addField(fields, "Категория автомобиля", category);
        addField(fields, "Срок проката в днях", days);
        addField(fields, "Получение автомобиля", handoverOptions);
        addField(fields, "Страховка", insurance);
        JPanel conditions = new JPanel(new BorderLayout());
        AppStyle.card(conditions);
        conditions.add(fields, BorderLayout.NORTH);

        JPanel comment = new JPanel(new BorderLayout(0, 8));
        AppStyle.card(comment);
        JScrollPane noteScroll = new JScrollPane(notes);
        AppStyle.scrollPane(noteScroll);
        JLabel commentLabel = new JLabel("Комментарий к прокату");
        AppStyle.label(commentLabel);
        commentLabel.setLabelFor(notes);
        comment.add(commentLabel, BorderLayout.NORTH);
        comment.add(noteScroll, BorderLayout.CENTER);

        JTabbedPane tabs = new JTabbedPane();
        AppStyle.tabs(tabs);
        tabs.addTab("Условия", conditions);
        tabs.addTab("Комментарий", comment);

        JButton submit = new JButton("Submit");
        AppStyle.button(submit, true);
        submit.addActionListener(event -> submit());
        JPanel footer = new JPanel(new BorderLayout(16, 0));
        footer.setOpaque(false);
        footer.add(progress, BorderLayout.CENTER);
        footer.add(submit, BorderLayout.EAST);

        add(title, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
        resetProgress();

        category.addActionListener(event -> resetProgress());
        insurance.addActionListener(event -> resetProgress());
        pickup.addActionListener(event -> resetProgress());
        delivery.addActionListener(event -> resetProgress());
        days.addChangeListener(event -> resetProgress());
        notes.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { resetProgress(); }
            @Override public void removeUpdate(DocumentEvent event) { resetProgress(); }
            @Override public void changedUpdate(DocumentEvent event) { resetProgress(); }
        });
    }

    private static void addField(JPanel panel, String text, JComponent component) {
        JLabel label = new JLabel(text);
        AppStyle.label(label);
        label.setLabelFor(component);
        panel.add(label);
        panel.add(component);
    }

    private void resetProgress() {
        progress.setValue(0);
        progress.setString("Параметры ещё не подтверждены");
    }

    private void submit() {
        try {
            days.commitEdit();
        } catch (ParseException ex) {
            JOptionPane.showMessageDialog(this, "Введите число дней от 1 до 30.",
                    "Срок проката", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String comment = notes.getText().strip();
        String summary = """
                Категория: %s
                Срок в днях: %s
                Получение: %s
                Дополнительная страховка: %s
                Комментарий: %s
                """.formatted(category.getSelectedItem(), days.getValue(),
                pickup.isSelected() ? pickup.getText() : delivery.getText(),
                insurance.isSelected() ? "Да" : "Нет",
                comment.isEmpty() ? "—" : comment);

        JTextArea result = new JTextArea(summary, 8, 38);
        result.setEditable(false);
        result.setCaretPosition(0);
        AppStyle.textArea(result);
        JScrollPane scroll = new JScrollPane(result);
        AppStyle.scrollPane(scroll);
        progress.setValue(100);
        progress.setString("Параметры подтверждены");
        JOptionPane.showMessageDialog(this, scroll, "Сводка параметров", JOptionPane.INFORMATION_MESSAGE);
    }
}
