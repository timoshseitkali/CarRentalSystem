package carrental;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public final class Dashboard extends JFrame {
    private static final String ALL_CATEGORIES = "Все категории";
    private final CarTableModel model = new CarTableModel();
    private final JTable table = new JTable(model);
    private final TableRowSorter<CarTableModel> sorter = new TableRowSorter<>(model);
    private final JComboBox<String> categoryFilter = new JComboBox<>(new String[]{ALL_CATEGORIES});
    private final JButton addButton = new JButton("Add");
    private final JButton editButton = new JButton("Edit");
    private final JButton deleteButton = new JButton("Delete");
    private final JButton refreshButton = new JButton("Refresh");
    private final JLabel status = new JLabel(" ");
    private boolean busy;

    public Dashboard() {
        super("Система проката автомобилей");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(830, 480));
        setSize(1060, 600);
        setLocationRelativeTo(null);

        Controller controller = new Controller(new CarDAO(), this);
        CardLayout layout = new CardLayout();
        JPanel pages = new JPanel(layout);
        pages.add(createFleetPage(), "fleet");
        pages.add(new ComponentsPanel(), "components");

        JPanel sidebar = new JPanel(new BorderLayout(0, 20));
        AppStyle.sidebar(sidebar);
        JLabel name = new JLabel("CarRental");
        AppStyle.sidebarTitle(name);
        sidebar.add(name, BorderLayout.NORTH);

        JToggleButton fleet = new JToggleButton("Автопарк", true);
        JToggleButton components = new JToggleButton("Компоненты");
        ButtonGroup navigation = new ButtonGroup();
        navigation.add(fleet);
        navigation.add(components);
        AppStyle.navigation(fleet);
        AppStyle.navigation(components);
        JPanel links = new JPanel(new GridLayout(0, 1, 0, 8));
        links.setOpaque(false);
        links.add(fleet);
        links.add(components);
        JPanel menu = new JPanel(new BorderLayout());
        menu.setOpaque(false);
        menu.add(links, BorderLayout.NORTH);
        sidebar.add(menu, BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout());
        content.add(sidebar, BorderLayout.WEST);
        content.add(pages, BorderLayout.CENTER);
        setContentPane(content);

        fleet.addActionListener(event -> layout.show(pages, "fleet"));
        components.addActionListener(event -> layout.show(pages, "components"));
        addButton.addActionListener(event -> controller.add());
        editButton.addActionListener(event -> controller.edit());
        deleteButton.addActionListener(event -> controller.delete());
        refreshButton.addActionListener(event -> controller.load());
        categoryFilter.addActionListener(event -> applyCategoryFilter());
        table.getSelectionModel().addListSelectionListener(event -> updateButtons());
        controller.load();
    }

    private JPanel createFleetPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        AppStyle.page(page);
        JLabel title = new JLabel("Автопарк");
        AppStyle.title(title);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        for (JButton button : new JButton[]{addButton, editButton, deleteButton, refreshButton}) {
            AppStyle.button(button, button == addButton);
            actions.add(button);
        }
        editButton.setToolTipText("Изменить цену за день");

        JLabel categoryLabel = new JLabel("Категория");
        categoryLabel.setLabelFor(categoryFilter);
        AppStyle.label(categoryLabel);
        AppStyle.comboBox(categoryFilter);
        actions.add(categoryLabel);
        actions.add(categoryFilter);

        table.setRowSorter(sorter);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getColumnModel().getColumn(4).setPreferredWidth(130);
        AppStyle.table(table);
        JScrollPane scroll = new JScrollPane(table);
        AppStyle.scrollPane(scroll);
        AppStyle.status(status);

        JPanel card = new JPanel(new BorderLayout(0, 12));
        AppStyle.card(card);
        card.add(actions, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        card.add(status, BorderLayout.SOUTH);
        page.add(title, BorderLayout.NORTH);
        page.add(card, BorderLayout.CENTER);
        return page;
    }

    Car selectedCar() {
        int row = table.getSelectedRow();
        return row < 0 ? null : model.carAt(table.convertRowIndexToModel(row));
    }

    void setBusy(boolean busy) {
        this.busy = busy;
        updateButtons();
    }

    void setStatus(String text) {
        status.setText(text);
    }

    void showCars(List<Car> cars) {
        table.clearSelection();
        model.cars = List.copyOf(cars);
        model.fireTableDataChanged();

        Set<String> categories = new TreeSet<>();
        for (Car car : cars) {
            categories.add(categoryOf(car));
        }
        String previouslySelected = (String) categoryFilter.getSelectedItem();
        DefaultComboBoxModel<String> options = new DefaultComboBoxModel<>();
        options.addElement(ALL_CATEGORIES);
        for (String category : categories) {
            options.addElement(category);
        }
        if (previouslySelected != null && categories.contains(previouslySelected)) {
            options.setSelectedItem(previouslySelected);
        }
        categoryFilter.setModel(options);
        applyCategoryFilter();
    }

    private void applyCategoryFilter() {
        String category = (String) categoryFilter.getSelectedItem();
        if (category == null || ALL_CATEGORIES.equals(category)) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(new RowFilter<CarTableModel, Integer>() {
                @Override
                public boolean include(Entry<? extends CarTableModel, ? extends Integer> entry) {
                    Car car = entry.getModel().carAt(entry.getIdentifier());
                    return category.equals(categoryOf(car));
                }
            });
        }
        updateButtons();
        setStatus("Автомобилей в таблице: " + table.getRowCount() + " из " + model.getRowCount());
    }

    private static String categoryOf(Car car) {
        return car instanceof LuxuryCar ? "Luxury" : "Economy";
    }

    private void updateButtons() {
        boolean hasSelection = table.getSelectedRow() >= 0;
        addButton.setEnabled(!busy);
        editButton.setEnabled(!busy && hasSelection);
        deleteButton.setEnabled(!busy && hasSelection);
        refreshButton.setEnabled(!busy);
        categoryFilter.setEnabled(!busy);
    }

    Car showAddForm() {
        JTextField id = new JTextField(18);
        JTextField brand = new JTextField(18);
        JTextField modelName = new JTextField(18);
        JTextField year = new JTextField(18);
        JTextField price = new JTextField(18);
        JComboBox<String> category = new JComboBox<>(new String[]{"Economy", "Luxury"});
        JCheckBox available = new JCheckBox("Доступен для проката", true);

        JPanel form = new JPanel(new GridLayout(0, 2, 12, 8));
        addField(form, "ID автомобиля", id);
        addField(form, "Марка", brand);
        addField(form, "Модель", modelName);
        addField(form, "Год выпуска", year);
        addField(form, "Цена в день (₸)", price);
        addField(form, "Категория", category);
        addField(form, "Доступность", available);

        while (confirmForm(form, "Добавление автомобиля")) {
            try {
                String carId = required(id, "ID автомобиля");
                String carBrand = required(brand, "Марка");
                String carModel = required(modelName, "Модель");
                int carYear = parseYear(year.getText());
                double dailyPrice = parsePrice(price.getText());
                Car car = category.getSelectedIndex() == 1
                        ? new LuxuryCar(carId, carBrand, carModel, carYear, dailyPrice)
                        : new EconomyCar(carId, carBrand, carModel, carYear, dailyPrice);
                car.setAvailable(available.isSelected());
                return car;
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
        return null;
    }

    Double showEditForm(Car car) {
        JTextField price = new JTextField(BigDecimal.valueOf(car.getDailyPrice()).toPlainString(), 18);
        JPanel form = new JPanel(new GridLayout(0, 2, 12, 8));
        addField(form, "ID автомобиля", new JLabel(car.getCarId()));
        addField(form, "Марка и модель", new JLabel(car.getBrand() + " " + car.getModel()));
        addField(form, "Цена в день (₸)", price);

        while (confirmForm(form, "Изменение цены автомобиля")) {
            try {
                return parsePrice(price.getText());
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        }
        return null;
    }

    boolean confirmDelete(Car car) {
        String message = "Удалить автомобиль «%s %s» (ID %s)?"
                .formatted(car.getBrand(), car.getModel(), car.getCarId());
        Object[] options = {"Отмена", "Удалить"};
        int answer = JOptionPane.showOptionDialog(this, message, "Удаление автомобиля",
                JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, options, options[0]);
        return answer == 1;
    }

    private static void addField(JPanel form, String name, JComponent input) {
        JLabel label = new JLabel(name);
        AppStyle.label(label);
        if (input instanceof JTextField field) AppStyle.textField(field);
        if (input instanceof JComboBox<?> combo) AppStyle.comboBox(combo);
        if (input instanceof JCheckBox check) AppStyle.choice(check);
        if (input instanceof JLabel value) AppStyle.label(value);
        label.setLabelFor(input);
        form.add(label);
        form.add(input);
    }

    private boolean confirmForm(JPanel form, String title) {
        AppStyle.card(form);
        Object[] options = {"Сохранить", "Отмена"};
        return JOptionPane.showOptionDialog(this, form, title, JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE, null, options, options[0]) == 0;
    }

    private static String required(JTextField field, String name) {
        String value = field.getText().strip();
        if (value.isEmpty()) {
            field.requestFocusInWindow();
            throw new IllegalArgumentException("Заполните поле «" + name + "».");
        }
        return value;
    }

    private static int parseYear(String input) {
        String error = "Введите целый год от 1900 до 2100.";
        int year;
        try {
            year = Integer.parseInt(input.strip());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(error);
        }
        if (year < 1900 || year > 2100) {
            throw new IllegalArgumentException(error);
        }
        return year;
    }

    private static double parsePrice(String input) {
        String error = "Введите число больше нуля, например 12500,50.";
        String value = input.strip().replace(',', '.');
        if (!value.matches("[0-9]+(?:\\.[0-9]+)?")) {
            throw new IllegalArgumentException(error);
        }
        double price = Double.parseDouble(value);
        if (!Double.isFinite(price) || price <= 0) {
            throw new IllegalArgumentException(error);
        }
        return price;
    }

    void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Dashboard().setVisible(true));
    }

    private static final class CarTableModel extends AbstractTableModel {
        private final String[] columns = {"ID", "Марка", "Модель", "Год",
                "Цена в день (₸)", "Доступен", "Категория"};
        private List<Car> cars = List.of();

        Car carAt(int row) { return cars.get(row); }

        @Override public int getRowCount() { return cars.size(); }
        @Override public int getColumnCount() { return columns.length; }
        @Override public String getColumnName(int column) { return columns[column]; }

        @Override
        public Class<?> getColumnClass(int column) {
            return switch (column) {
                case 3 -> Integer.class;
                case 4 -> Double.class;
                case 5 -> Boolean.class;
                default -> String.class;
            };
        }

        @Override
        public Object getValueAt(int row, int column) {
            Car car = carAt(row);
            return switch (column) {
                case 0 -> car.getCarId();
                case 1 -> car.getBrand();
                case 2 -> car.getModel();
                case 3 -> car.getYear();
                case 4 -> car.getDailyPrice();
                case 5 -> car.isAvailable();
                case 6 -> categoryOf(car);
                default -> throw new IndexOutOfBoundsException(column);
            };
        }
    }
}
