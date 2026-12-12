package metro.ui;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import metro.graph.DijkstraRouteFinder;
import metro.graph.MetroGraph;
import metro.graph.RouteFinder;
import metro.model.Station;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Координирует выбор станций, поиск и отображение маршрута.
 */
public final class MainFrame extends BorderPane {
    private static final Logger LOG = LogManager.getLogger(MainFrame.class);
    private final MetroGraph graph;
    private final RouteFinder finder = new DijkstraRouteFinder();
    private final ComboBox<Station> from = new ComboBox<>(), to = new ComboBox<>();
    private final MapPanel map;
    private final ResultPanel result = new ResultPanel();
    private boolean updating;

    /**
     * Создаёт интерфейс управления маршрутом.
     *
     * @param graph граф метрополитена
     */
    public MainFrame(MetroGraph graph) {
        this.graph = java.util.Objects.requireNonNull(graph);
        map = new MapPanel(graph, this::selectOnMap);
        setPadding(new Insets(12));
        setCenter(map);
        setRight(result);
        BorderPane.setMargin(result, new Insets(0, 0, 0, 12));
        setTop(createControls());
        from.valueProperty().addListener((o, a, b) -> selectionChanged());
        to.valueProperty().addListener((o, a, b) -> selectionChanged());
    }

    /**
     * Создаёт панель выбора станций и кнопки управления.
     *
     * @return верхняя панель управления
     */
    private VBox createControls() {
        var stations = FXCollections.observableArrayList(graph.getStations());
        stations.sort(java.util.Comparator.comparing(Station::getName));
        from.setItems(stations);
        to.setItems(stations);
        from.setPromptText("Откуда");
        to.setPromptText("Куда");
        from.setAccessibleText("Начальная станция");
        to.setAccessibleText("Конечная станция");
        from.setMaxWidth(Double.MAX_VALUE);
        to.setMaxWidth(Double.MAX_VALUE);
        Button search = new Button("Найти маршрут"), reset = new Button("Сбросить");
        search.getStyleClass().add("primary");
        search.setOnAction(e -> findRoute());
        reset.setOnAction(e -> reset());
        animateButton(search);
        animateButton(reset);
        HBox controls = new HBox(10, from, to, search, reset);
        controls.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        HBox.setHgrow(from, Priority.ALWAYS);
        HBox.setHgrow(to, Priority.ALWAYS);
        Label title = new Label("Метрополитен Санкт-Петербурга");
        title.getStyleClass().add("heading");
        VBox box = new VBox(6, title, controls, new Label("Выберите две станции на карте или воспользуйтесь списками"));
        box.setPadding(new Insets(10));
        box.getStyleClass().add("card");
        BorderPane.setMargin(box, new Insets(0, 0, 10, 0));
        return box;
    }

    /**
     * Добавляет анимацию масштабирования при нажатии кнопки.
     *
     * @param button анимируемая кнопка
     */
    private void animateButton(Button button) {
        javafx.animation.ScaleTransition transition = new javafx.animation.ScaleTransition(javafx.util.Duration.millis(120), button);
        button.pressedProperty().addListener((o, a, b) -> {
            transition.stop();
            transition.setToX(b ? .95 : 1);
            transition.setToY(b ? .95 : 1);
            transition.setInterpolator(javafx.animation.Interpolator.EASE_BOTH);
            transition.playFromStart();
        });
    }

    /**
     * Обновляет выбранные станции на карте, если изменение не является промежуточным.
     */
    private void selectionChanged() {
        if (updating) return;
        map.setSelection(from.getValue(), to.getValue());
        result.message("Нажмите «Найти маршрут».");
    }

    /**
     * Обрабатывает выбор станции на карте и запускает поиск после выбора конечной станции.
     *
     * @param station выбранная станция
     */
    private void selectOnMap(Station station) {
        if (from.getValue() == null || to.getValue() != null) {
            updating = true;
            try {
                from.setValue(station);
                to.setValue(null);
            } finally {
                updating = false;
            }
            selectionChanged();
        } else {
            to.setValue(station);
            findRoute();
        }
    }

    /**
     * Проверяет выбранные станции, выполняет поиск и отображает результат или сообщение об ошибке.
     */
    private void findRoute() {
        Station a = from.getValue(), b = to.getValue();
        if (a == null || b == null) {
            result.message("Выберите обе станции.");
            return;
        }
        if (a == b) {
            result.message("Начальная и конечная станции совпадают.");
            return;
        }
        try {
            LOG.info("Поиск маршрута: {} -> {}", a, b);
            finder.findRoute(graph, a, b).ifPresentOrElse(route -> {
                map.showRoute(route);
                result.showRoute(route);
                LOG.info("Маршрут построен: {} мин, станций: {}, пересадок: {}", route.getTotalTime(), route.getStations().size(), route.getTransfersCount());
            }, () -> {
                map.setSelection(a, b);
                result.message("Маршрут не найден.");
            });
        } catch (RuntimeException ex) {
            LOG.error("Ошибка поиска маршрута", ex);
            map.setSelection(a, b);
            result.message("Не удалось построить маршрут.");
        }
    }

    /**
     * Сбрасывает выбор станций, подсветку маршрута и панель результатов.
     */
    private void reset() {
        updating = true;
        try {
            from.setValue(null);
            to.setValue(null);
        } finally {
            updating = false;
        }
        map.setSelection(null, null);
        result.message("Выберите станции на карте или в списках.");
        LOG.info("Выполнен сброс маршрута");
    }
}
