package carrental;

import javax.swing.SwingUtilities;
import java.sql.SQLException;
import java.util.function.Consumer;

public final class Controller {
    private final CarDAO carDao;
    private final Dashboard dashboard;

    public Controller(CarDAO carDao, Dashboard dashboard) {
        this.carDao = carDao;
        this.dashboard = dashboard;
    }

    public void load() {
        runDatabaseTask("загрузить список", carDao::getAllCars, dashboard::showCars);
    }

    public void add() {
        Car car = dashboard.showAddForm();
        if (car != null) {
            runChange("добавить автомобиль", () -> carDao.addCar(car));
        }
    }

    public void edit() {
        Car car = dashboard.selectedCar();
        if (car == null) return;
        Double price = dashboard.showEditForm(car);
        if (price != null) {
            runChange("изменить цену", () -> carDao.updateCarPrice(car.getCarId(), price));
        }
    }

    public void delete() {
        Car car = dashboard.selectedCar();
        if (car != null && dashboard.confirmDelete(car)) {
            runChange("удалить автомобиль", () -> carDao.deleteCar(car.getCarId()));
        }
    }

    @FunctionalInterface
    private interface Change {
        void apply() throws SQLException;
    }

    private void runChange(String operation, Change change) {
        runDatabaseTask(operation, () -> {
            change.apply();
            return null;
        }, ignored -> load());
    }

    @FunctionalInterface
    private interface DatabaseTask<T> {
        T execute() throws SQLException;
    }

    private <T> void runDatabaseTask(String operation, DatabaseTask<T> task,
                                     Consumer<T> onSuccess) {
        dashboard.setBusy(true);
        dashboard.setStatus("Выполняется запрос к базе данных…");
        Runnable databaseJob = () -> {
            try {
                T result = task.execute();
                SwingUtilities.invokeLater(() -> {
                    dashboard.setBusy(false);
                    onSuccess.accept(result);
                });
            } catch (SQLException | RuntimeException ex) {
                SwingUtilities.invokeLater(() -> {
                    dashboard.setBusy(false);
                    showDatabaseError(operation, ex);
                });
            }
        };
        Thread databaseThread = new Thread(databaseJob, "carrental-database");
        databaseThread.start();
    }

    private void showDatabaseError(String operation, Throwable error) {
        String message = "Не удалось " + operation + ".";
        dashboard.setStatus(message);
        if (error instanceof SQLException sqlError) {
            String state = sqlError.getSQLState();
            if (state != null && state.startsWith("08")) {
                dashboard.showError(message + " Проверьте адрес базы и доступность MySQL.");
                return;
            }
            if (state != null && state.startsWith("23")) {
                dashboard.showError(message
                        + " Проверьте, уникален ли ID автомобиля и нет ли связанных записей.");
                return;
            }
            if (state != null && state.startsWith("28")) {
                dashboard.showError(message + " Проверьте имя пользователя и переменную CAR_RENTAL_DB_PASSWORD.");
                return;
            }
            dashboard.showError(message + " Проверьте настройки базы и таблицу cars."
                    + (state == null ? "" : " Код SQLState: " + state + "."));
            return;
        }
        dashboard.showError(message + " Повторите операцию.");
    }

}
