package metro.ui;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;
import metro.graph.MetroGraph;
import metro.model.Line;
import metro.model.Route;
import metro.model.Station;

import java.awt.*;
import java.awt.geom.PathIterator;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;

/**
 * Масштабируемая интерактивная схема на JavaFX Canvas.
 */
final class MapPanel extends Region {
    private static final double W = 1080, H = 940;
    private static final Color[] COLORS = {Color.web("#dc1e1e"), Color.web("#005adc"), Color.web("#00963c"), Color.web("#ff8c00"), Color.web("#8c28aa"), Color.web("#8b5a2b")};
    private final Canvas canvas = new Canvas();
    private final MetroGraph graph;
    private final Map<Line, LinePath> paths = new HashMap<>();
    private final List<Station[]> transfers = new ArrayList<>();
    private final Tooltip tooltip = new Tooltip();
    private Station start, end;
    private Route route;
    private double scale = 1, ox, oy;
    private final javafx.beans.property.DoubleProperty fade = new javafx.beans.property.SimpleDoubleProperty(0);
    private Station hover;
    private final Timeline animation;
    private final Map<Station, javafx.beans.property.DoubleProperty> emphasis = new HashMap<>();
    private final Timeline emphasisAnimation = new Timeline();
    private final javafx.scene.shape.Rectangle canvasClip = new javafx.scene.shape.Rectangle();

    /**
     * Создаёт интерактивную схему, подготавливает геометрию линий и обработчики мыши.
     *
     * @param graph граф метрополитена
     * @param click обработчик выбора станции
     */
    MapPanel(MetroGraph graph, Consumer<Station> click) {
        this.graph = graph;
        getChildren().add(canvas);
        setMinSize(0, 0);
        getStyleClass().add("metro-map");
        canvasClip.setArcWidth(20);
        canvasClip.setArcHeight(20);
        canvas.setClip(canvasClip);
        for (Station station : graph.getStations()) {
            var value = new javafx.beans.property.SimpleDoubleProperty(0);
            value.addListener((o, a, b) -> draw());
            emphasis.put(station, value);
        }
        graph.getLines().forEach(l -> paths.put(l, new LinePath(l.getPath())));
        for (int i = 0; i < graph.size(); i++)
            for (int j = i + 1; j < graph.size(); j++) {
                Station a = graph.getStation(i), b = graph.getStation(j);
                if (graph.hasEdge(i, j) && a.getLine() != b.getLine())
                    transfers.add(new Station[]{a, b});
            }
        Tooltip.install(canvas, tooltip);
        canvas.setOnMouseMoved(e -> {
            Station s = hit(e.getX(), e.getY());
            if (s != hover) {
                hover = s;
                animateEmphasis();
            }
            tooltip.setText(s == null ? "" : s.getName());
            canvas.setCursor(s == null ? javafx.scene.Cursor.DEFAULT : javafx.scene.Cursor.HAND);
        });
        canvas.setOnMouseClicked(e -> {
            if (e.getButton() == javafx.scene.input.MouseButton.PRIMARY) {
                Station s = hit(e.getX(), e.getY());
                if (s != null)
                    click.accept(s);
            }
        });
        fade.addListener((o, a, b) -> draw());
        animation = new Timeline(new KeyFrame(Duration.millis(240), new KeyValue(fade, 1, Interpolator.EASE_BOTH)));
        canvas.setOnMouseExited(e -> {
            hover = null;
            animateEmphasis();
        });
    }

    /**
     * Изменяет размеры холста и области отсечения при изменении размеров панели.
     */
    @Override
    protected void layoutChildren() {
        var insets = getInsets();
        double w = Math.max(0, getWidth() - insets.getLeft() - insets.getRight());
        double h = Math.max(0, getHeight() - insets.getTop() - insets.getBottom());
        canvas.relocate(insets.getLeft(), insets.getTop());
        canvas.setWidth(w);
        canvas.setHeight(h);
        canvasClip.setWidth(w);
        canvasClip.setHeight(h);
        draw();
    }

    /**
     * Плавно обновляет выделение выбранных станций и станции под указателем.
     */
    private void animateEmphasis() {
        emphasisAnimation.stop();
        var values = new ArrayList<KeyValue>();
        for (var entry : emphasis.entrySet()) {
            Station s = entry.getKey();
            double target = s == start || s == end || s == hover ? 1 : 0;
            if (Math.abs(entry.getValue().get() - target) > 0.0001)
                values.add(new KeyValue(entry.getValue(), target, Interpolator.EASE_BOTH));
        }
        emphasisAnimation.getKeyFrames().setAll(new KeyFrame(Duration.millis(180), values.toArray(new KeyValue[0])));
        emphasisAnimation.playFromStart();
    }

    /**
     * Устанавливает выбранные станции и очищает предыдущий маршрут.
     *
     * @param a начальная станция или null
     * @param b конечная станция или null
     */
    void setSelection(Station a, Station b) {
        animation.stop();
        start = a;
        end = b;
        route = null;
        fade.set(0);
        animateEmphasis();
        draw();
    }

    /**
     * Устанавливает маршрут и запускает анимацию его появления.
     *
     * @param r отображаемый маршрут
     */
    void showRoute(Route r) {
        animation.stop();
        route = r;
        fade.set(0);
        draw();
        animation.playFromStart();
    }

    /**
     * Находит ближайшую станцию в пределах допустимого расстояния от указателя.
     *
     * @param x горизонтальная координата на холсте
     * @param y вертикальная координата на холсте
     * @return найденная станция или null
     */
    private Station hit(double x, double y) {
        if (scale <= 0)
            return null;
        Station best = null;
        double d = 13;
        for (Station s : graph.getStations()) {
            double n = Math.hypot((x - ox) / scale - s.getX(), (y - oy) / scale - s.getY());
            if (n < d) {
                d = n;
                best = s;
            }
        }
        return best;
    }

    /**
     * Определяет цвет линии по её индексу.
     *
     * @param l линия метрополитена
     * @return цвет линии
     */
    private Color color(Line l) {
        return COLORS[l.getIndex() % COLORS.length];
    }

    /**
     * Перерисовывает схему с учётом масштаба, маршрута и текущих значений анимации.
     */
    private void draw() {
        var g = canvas.getGraphicsContext2D();
        double w = canvas.getWidth(), h = canvas.getHeight();
        g.setTransform(1, 0, 0, 1, 0, 0);
        g.setFill(Color.WHITE);
        g.fillRect(0, 0, w, h);
        scale = Math.min(w / W, h / H);
        if (scale <= 0)
            return;
        ox = (w - W * scale) / 2;
        oy = (h - H * scale) / 2;
        g.translate(ox, oy);
        g.scale(scale, scale);
        g.setLineCap(StrokeLineCap.ROUND);
        g.setLineJoin(StrokeLineJoin.ROUND);
        drawNetwork(g);
        drawStations(g);
        g.setGlobalAlpha(1);
        legend(g);
    }

    /**
     * Рисует линии, пересадки и выделенный маршрут.
     *
     * @param g графический контекст
     */
    private void drawNetwork(GraphicsContext g) {
        river(g);
        g.setGlobalAlpha(1 - .72 * fade.get());
        g.setLineWidth(10);
        for (Line l : graph.getLines()) {
            g.setStroke(color(l));
            stroke(g, paths.get(l).whole());
        }
        for (Station[] t : transfers)
            transfer(g, t[0], t[1]);
        g.setGlobalAlpha(1);
        if (route != null) {
            g.setGlobalAlpha(fade.get());
            drawRoute(g);
            g.setGlobalAlpha(1);
        }
    }

    /**
     * Рисует станции с учётом прозрачности и выделения.
     *
     * @param g графический контекст
     */
    private void drawStations(GraphicsContext g) {
        // Each station and its label are painted exactly once per frame.
        var routeStations = route == null ? Collections.<Station>emptySet() : new HashSet<>(route.getStations());
        for (Station s : graph.getStations()) {
            double e = emphasis.get(s).get();
            double base = 1 - .72 * fade.get();
            double alpha = routeStations.contains(s) ? base + (1 - base) * fade.get() : base;
            g.setGlobalAlpha(alpha + (1 - alpha) * e);
            station(g, s, e);
        }
        g.setGlobalAlpha(1);
    }

    /**
     * Рисует условное изображение реки.
     *
     * @param g графический контекст
     */
    private void river(GraphicsContext g) {
        int[][] p = {{1040, 940}, {1000, 800}, {1000, 600}, {980, 450}, {900, 380}, {780, 352}, {580, 358}, {380, 358}, {260, 350}, {150, 338}, {60, 318}, {0, 290}};
        g.setStroke(Color.web("#c6e2f7"));
        g.setLineWidth(28);
        g.beginPath();
        g.moveTo(p[0][0], p[0][1]);
        for (int i = 1; i < p.length - 1; i++)
            g.quadraticCurveTo(p[i][0], p[i][1], (p[i][0] + p[i + 1][0]) / 2.0, (p[i][1] + p[i + 1][1]) / 2.0);
        g.lineTo(0, 290);
        g.stroke();
    }

    /**
     * Рисует участки найденного маршрута и пересадочные переходы.
     *
     * @param g графический контекст
     */
    private void drawRoute(GraphicsContext g) {
        var list = route.getStations();
        for (int i = 1; i < list.size(); i++) {
            Station a = list.get(i - 1), b = list.get(i);
            if (a.getLine() == b.getLine()) {
                LinePath p = paths.get(a.getLine());
                g.setStroke(color(a.getLine()));
                g.setLineWidth(11);
                stroke(g, p.between(p.locate(a.getX(), a.getY()), p.locate(b.getX(), b.getY())));
            } else
                transfer(g, a, b);
        }
    }

    /**
     * Рисует соединение между пересадочными станциями.
     *
     * @param g графический контекст
     * @param a первая станция
     * @param b вторая станция
     */
    private void transfer(GraphicsContext g, Station a, Station b) {
        g.setStroke(Color.GRAY);
        g.setLineWidth(5);
        g.strokeLine(a.getX(), a.getY(), b.getX(), b.getY());
    }

    /**
     * Рисует маркер станции и подпись с учётом степени выделения.
     *
     * @param g        графический контекст
     * @param s        отображаемая станция
     * @param emphasis степень выделения от 0 до 1
     */
    private void station(GraphicsContext g, Station s, double emphasis) {
        double x = s.getX(), y = s.getY(), r = 5 + 5 * emphasis;
        g.setFill(Color.WHITE);
        g.fillOval(x - r, y - r, 2 * r, 2 * r);
        g.setStroke(color(s.getLine()));
        g.setLineWidth(2 + 2 * emphasis);
        g.strokeOval(x - r, y - r, 2 * r, 2 * r);
        drawStationLabel(g, s, emphasis, r);
    }

    /**
     * Рисует подпись станции с учётом её положения и выделения.
     *
     * @param g        графический контекст
     * @param s        станция
     * @param emphasis степень выделения
     * @param r        радиус маркера
     */
    private void drawStationLabel(GraphicsContext g, Station s, double emphasis, double r) {
        double x = s.getX(), y = s.getY();
        String side = s.getLabelSide().name();
        boolean left = side.startsWith("LEFT"), above = side.contains("ABOVE"), below = side.contains("BELOW");
        g.setFont(Font.font("System", FontWeight.NORMAL, 12 + 3 * emphasis));
        g.setTextAlign(left ? TextAlignment.RIGHT : side.equals("ABOVE") || side.equals("BELOW") ? TextAlignment.CENTER : TextAlignment.LEFT);
        g.setTextBaseline(VPos.CENTER);
        double tx = x + (left ? -r - 5 : side.equals("ABOVE") || side.equals("BELOW") ? 0 : r + 5), ty = y + (above ? -r - 8 : below ? r + 8 : 0);
        g.setStroke(Color.WHITE);
        g.setLineWidth(3);
        g.strokeText(s.getName(), tx, ty);
        g.setFill(Color.web("#202020"));
        g.fillText(s.getName(), tx, ty);
    }

    /**
     * Рисует условные обозначения цветов линий.
     *
     * @param g графический контекст
     */
    private void legend(GraphicsContext g) {
        g.setTextAlign(TextAlignment.LEFT);
        g.setTextBaseline(VPos.CENTER);
        g.setFont(Font.font(12));
        int y = 42;
        for (Line l : graph.getLines()) {
            g.setFill(color(l));
            g.fillRoundRect(770, y - 6, 22, 12, 5, 5);
            g.setFill(Color.BLACK);
            g.fillText(l.getName(), 800, y);
            y += 22;
        }
    }

    /**
     * Преобразует геометрический контур в команды рисования JavaFX и обводит его.
     *
     * @param g     графический контекст
     * @param shape геометрический контур
     * @throws IllegalStateException при неизвестном типе сегмента
     */
    private void stroke(GraphicsContext g, Shape shape) {
        double[] c = new double[6];
        g.beginPath();
        for (PathIterator it = shape.getPathIterator(null); !it.isDone(); it.next()) {
            switch (it.currentSegment(c)) {
                case PathIterator.SEG_MOVETO -> g.moveTo(c[0], c[1]);
                case PathIterator.SEG_LINETO -> g.lineTo(c[0], c[1]);
                case PathIterator.SEG_QUADTO -> g.quadraticCurveTo(c[0], c[1], c[2], c[3]);
                case PathIterator.SEG_CUBICTO -> g.bezierCurveTo(c[0], c[1], c[2], c[3], c[4], c[5]);
                case PathIterator.SEG_CLOSE -> g.closePath();
                default -> throw new IllegalStateException();
            }
        }
        g.stroke();
    }
}
