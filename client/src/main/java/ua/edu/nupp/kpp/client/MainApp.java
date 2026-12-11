package ua.edu.nupp.kpp.client;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.nio.file.Path;
import java.util.function.Function;
import java.util.logging.Logger;

public class MainApp extends Application {
    private static final Logger LOG = Logger.getLogger(MainApp.class.getName());

    private final HttpRoadDefectClient api = new HttpRoadDefectClient();

    private final TableView<Location> locationTable = new TableView<>();
    private final TableView<Defect> defectTable = new TableView<>();
    private final TableView<WorkOrder> workOrderTable = new TableView<>();
    private final TableView<Crew> crewTable = new TableView<>();

    @Override
    public void start(Stage stage) {
        TabPane tabs = new TabPane(
                locationsTab(), defectsTab(), workOrdersTab(), crewsTab());
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        stage.setTitle("Дефекти дорожньої інфраструктури");
        stage.setScene(new Scene(tabs, 1150, 680));
        stage.show();

        safe(this::refreshAll);
    }

    // ---------- Вкладка «Локації» ----------

    private Tab locationsTab() {
        TextField code = field("Код");
        TextField street = field("Вулиця");
        TextField district = field("Район");

        addColumn(locationTable, "ID", Location::getId);
        addColumn(locationTable, "Код", Location::getCode);
        addColumn(locationTable, "Вулиця", Location::getStreet);
        addColumn(locationTable, "Район", Location::getDistrict);

        locationTable.getSelectionModel().selectedItemProperty().addListener((o, old, l) -> {
            if (l != null) {
                code.setText(l.getCode());
                street.setText(l.getStreet());
                district.setText(l.getDistrict());
            }
        });

        Button add = new Button("Додати");
        add.setOnAction(e -> safe(() -> {
            Location l = new Location();
            l.setCode(code.getText());
            l.setStreet(street.getText());
            l.setDistrict(district.getText());
            api.addLocation(l);
            refreshLocations();
        }));

        Button update = new Button("Змінити");
        update.setOnAction(e -> safe(() -> {
            Location l = new Location();
            l.setId(selected(locationTable).getId());
            l.setCode(code.getText());
            l.setStreet(street.getText());
            l.setDistrict(district.getText());
            api.updateLocation(l);
            refreshLocations();
        }));

        Button delete = new Button("Видалити");
        delete.setOnAction(e -> safe(() -> {
            api.deleteLocation(selected(locationTable).getId());
            refreshAll();
        }));

        Button refresh = new Button("Оновити");
        refresh.setOnAction(e -> safe(this::refreshLocations));

        return tab("Локації", locationTable, new Node[]{code, street, district},
                new Node[]{add, update, delete, refresh});
    }

    // ---------- Вкладка «Дефекти» ----------

    private Tab defectsTab() {
        TextField locationId = field("ID локації");
        TextField type = field("Тип дефекту");
        TextField traffic = field("Рух, авт./добу");
        TextField capacity = field("Пропускна здатність");
        TextField severity = field("F2 (0–100)");
        TextField accident = field("F3 (0–100)");
        ComboBox<DefectState> state = new ComboBox<>();
        state.getItems().addAll(DefectState.values());
        Label csvStatus = new Label();

        addColumn(defectTable, "ID", Defect::getId);
        addColumn(defectTable, "Локація", Defect::getLocationId);
        addColumn(defectTable, "Тип дефекту", Defect::getDefectType);
        addColumn(defectTable, "Рух", Defect::getTrafficPerDay);
        addColumn(defectTable, "Пропускна здатність", Defect::getCapacityPerDay);
        addColumn(defectTable, "Стан", Defect::getState);
        addColumn(defectTable, "F1", Defect::getF1);
        addColumn(defectTable, "F2", Defect::getSeverityScore);
        addColumn(defectTable, "F3", Defect::getAccidentScore);
        addColumn(defectTable, "I", Defect::getPriorityIndex);

        defectTable.getSelectionModel().selectedItemProperty().addListener((o, old, d) -> {
            if (d != null) {
                locationId.setText(text(d.getLocationId()));
                type.setText(d.getDefectType());
                traffic.setText(text(d.getTrafficPerDay()));
                capacity.setText(text(d.getCapacityPerDay()));
                severity.setText(text(d.getSeverityScore()));
                accident.setText(text(d.getAccidentScore()));
                state.setValue(d.getState());
            }
        });

        Button add = new Button("Додати");
        add.setOnAction(e -> safe(() -> {
            api.addDefect(readDefect(null, locationId, type, traffic, capacity, severity, accident));
            refreshDefects();
        }));

        Button update = new Button("Змінити");
        update.setOnAction(e -> safe(() -> {
            Long id = selected(defectTable).getId();
            api.updateDefect(readDefect(id, locationId, type, traffic, capacity, severity, accident));
            refreshDefects();
        }));

        Button delete = new Button("Видалити");
        delete.setOnAction(e -> safe(() -> {
            api.deleteDefect(selected(defectTable).getId());
            refreshAll();
        }));

        Button changeState = new Button("Змінити стан");
        changeState.setOnAction(e -> safe(() -> {
            Defect d = selected(defectTable);
            if (state.getValue() == null) {
                throw new IllegalArgumentException("Виберіть стан");
            }
            api.changeDefectState(d.getId(), state.getValue());
            refreshDefects();
        }));

        Button refresh = new Button("Оновити");
        refresh.setOnAction(e -> safe(this::refreshDefects));

        // Початок CSV-імпорту (етап III): один рядок, без Task і ProgressBar.
        Button csvTest = new Button("Імпорт 1 рядка з CSV");
        csvTest.setOnAction(e -> safe(() -> {
            Defect d = DefectCsvReader.readFirstDefect(Path.of("sample-data", "defects.csv"));
            api.addDefect(d);
            csvStatus.setText("Додано дефект із CSV: " + d.getDefectType());
            refreshDefects();
        }));

        return tab("Дефекти", defectTable,
                new Node[]{locationId, type, traffic, capacity, severity, accident, state},
                new Node[]{add, update, delete, changeState, refresh, csvTest, csvStatus});
    }

    private Defect readDefect(Long id, TextField locationId, TextField type, TextField traffic,
                              TextField capacity, TextField severity, TextField accident) {
        Defect d = new Defect();
        d.setId(id);
        d.setLocationId(toLong(locationId, "ID локації"));
        d.setDefectType(type.getText());
        d.setTrafficPerDay(toDouble(traffic, "Рух"));
        d.setCapacityPerDay(toDouble(capacity, "Пропускна здатність"));
        d.setSeverityScore(toDouble(severity, "F2"));
        d.setAccidentScore(toDouble(accident, "F3"));
        return d;
    }

    // ---------- Вкладка «Наряди на роботи» ----------

    private Tab workOrdersTab() {
        TextField defectId = field("ID дефекту");
        TextField crewId = field("ID бригади");
        TextField description = field("Опис");
        TextField plannedDate = field("Планова дата (РРРР-ММ-ДД)");

        addColumn(workOrderTable, "ID", WorkOrder::getId);
        addColumn(workOrderTable, "Дефект", WorkOrder::getDefectId);
        addColumn(workOrderTable, "Бригада", WorkOrder::getCrewId);
        addColumn(workOrderTable, "Опис", WorkOrder::getDescription);
        addColumn(workOrderTable, "Планова дата", WorkOrder::getPlannedDate);

        workOrderTable.getSelectionModel().selectedItemProperty().addListener((o, old, w) -> {
            if (w != null) {
                defectId.setText(text(w.getDefectId()));
                crewId.setText(text(w.getCrewId()));
                description.setText(w.getDescription());
                plannedDate.setText(text(w.getPlannedDate()));
            }
        });

        Button add = new Button("Додати");
        add.setOnAction(e -> safe(() -> {
            api.addWorkOrder(readWorkOrder(null, defectId, crewId, description, plannedDate));
            refreshWorkOrders();
        }));

        Button update = new Button("Змінити");
        update.setOnAction(e -> safe(() -> {
            Long id = selected(workOrderTable).getId();
            api.updateWorkOrder(readWorkOrder(id, defectId, crewId, description, plannedDate));
            refreshWorkOrders();
        }));

        Button delete = new Button("Видалити");
        delete.setOnAction(e -> safe(() -> {
            api.deleteWorkOrder(selected(workOrderTable).getId());
            refreshAll();
        }));

        Button refresh = new Button("Оновити");
        refresh.setOnAction(e -> safe(this::refreshWorkOrders));

        return tab("Наряди на роботи", workOrderTable,
                new Node[]{defectId, crewId, description, plannedDate},
                new Node[]{add, update, delete, refresh});
    }

    private WorkOrder readWorkOrder(Long id, TextField defectId, TextField crewId,
                                    TextField description, TextField plannedDate) {
        WorkOrder w = new WorkOrder();
        w.setId(id);
        w.setDefectId(toLong(defectId, "ID дефекту"));
        w.setCrewId(toLong(crewId, "ID бригади"));
        w.setDescription(description.getText());
        w.setPlannedDate(plannedDate.getText());
        return w;
    }

    // ---------- Вкладка «Бригади» ----------

    private Tab crewsTab() {
        TextField name = field("Назва");
        TextField specialization = field("Спеціалізація");

        addColumn(crewTable, "ID", Crew::getId);
        addColumn(crewTable, "Назва", Crew::getName);
        addColumn(crewTable, "Спеціалізація", Crew::getSpecialization);

        crewTable.getSelectionModel().selectedItemProperty().addListener((o, old, c) -> {
            if (c != null) {
                name.setText(c.getName());
                specialization.setText(c.getSpecialization());
            }
        });

        Button add = new Button("Додати");
        add.setOnAction(e -> safe(() -> {
            Crew c = new Crew();
            c.setName(name.getText());
            c.setSpecialization(specialization.getText());
            api.addCrew(c);
            refreshCrews();
        }));

        Button update = new Button("Змінити");
        update.setOnAction(e -> safe(() -> {
            Crew c = new Crew();
            c.setId(selected(crewTable).getId());
            c.setName(name.getText());
            c.setSpecialization(specialization.getText());
            api.updateCrew(c);
            refreshCrews();
        }));

        Button delete = new Button("Видалити");
        delete.setOnAction(e -> safe(() -> {
            api.deleteCrew(selected(crewTable).getId());
            refreshAll();
        }));

        Button refresh = new Button("Оновити");
        refresh.setOnAction(e -> safe(this::refreshCrews));

        return tab("Бригади", crewTable, new Node[]{name, specialization},
                new Node[]{add, update, delete, refresh});
    }

    // ---------- Оновлення даних із сервера ----------

    private void refreshLocations() {
        locationTable.setItems(FXCollections.observableArrayList(api.getLocations()));
    }

    private void refreshDefects() {
        defectTable.setItems(FXCollections.observableArrayList(api.getDefects()));
    }

    private void refreshWorkOrders() {
        workOrderTable.setItems(FXCollections.observableArrayList(api.getWorkOrders()));
    }

    private void refreshCrews() {
        crewTable.setItems(FXCollections.observableArrayList(api.getCrews()));
    }

    private void refreshAll() {
        refreshLocations();
        refreshDefects();
        refreshWorkOrders();
        refreshCrews();
    }

    // ---------- Допоміжні методи інтерфейсу ----------

    private Tab tab(String title, TableView<?> table, Node[] fields, Node[] buttons) {
        FlowPane form = new FlowPane(8, 8, fields);
        FlowPane actions = new FlowPane(8, 8, buttons);
        VBox box = new VBox(10, table, form, actions);
        box.setPadding(new Insets(10));
        VBox.setVgrow(table, Priority.ALWAYS);
        Tab tab = new Tab(title, box);
        tab.setClosable(false);
        return tab;
    }

    private TextField field(String prompt) {
        TextField f = new TextField();
        f.setPromptText(prompt);
        return f;
    }

    private <T> void addColumn(TableView<T> table, String title, Function<T, Object> getter) {
        TableColumn<T, String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell ->
                new SimpleStringProperty(text(getter.apply(cell.getValue()))));
        table.getColumns().add(column);
    }

    private <T> T selected(TableView<T> table) {
        T item = table.getSelectionModel().getSelectedItem();
        if (item == null) {
            throw new IllegalArgumentException("Виберіть запис");
        }
        return item;
    }

    /** Ціле значення без «.0», дробове — як є; null — порожній рядок. */
    private static String text(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof Double d && d == Math.rint(d) && Math.abs(d) < 1e15) {
            return String.valueOf(d.longValue());
        }
        return String.valueOf(value);
    }

    private static long toLong(TextField field, String name) {
        try {
            return Long.parseLong(field.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некоректне ціле число у полі «" + name + "»");
        }
    }

    private static double toDouble(TextField field, String name) {
        try {
            return Double.parseDouble(field.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некоректне число у полі «" + name + "»");
        }
    }

    private void safe(ThrowingRunnable action) {
        try {
            action.run();
        } catch (Exception e) {
            LOG.warning(e.getMessage());
            showError(e);
        }
    }

    private void showError(Exception e) {
        Alert alert = new Alert(Alert.AlertType.ERROR, e.getMessage(), ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    @FunctionalInterface
    private interface ThrowingRunnable {
        void run() throws Exception;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
