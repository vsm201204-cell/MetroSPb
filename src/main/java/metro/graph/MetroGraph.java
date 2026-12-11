
package metro.graph;

import metro.model.Line;
import metro.model.Station;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Взвешенный неориентированный граф метрополитена,
 * представленный матрицей смежности.
 *
 * Элемент adjacency[i][j] содержит время перемещения
 * между станциями i и j в минутах.
 * Нулевое значение означает отсутствие ребра.
 */
public final class MetroGraph {

    private static final Logger logger =
            LogManager.getLogger(MetroGraph.class);

    private final List<Line> lines;
    private final List<Station> stations;
    private final int[][] adjacency;

    private final Map<String, Station> byName =
            new HashMap<>();

    /**
     * Создает граф на основе списка линий и станций.
     *
     * @param lines список линий метрополитена
     * @param stations список станций метрополитена
     * @throws IllegalArgumentException при некорректных данных
     */
    public MetroGraph(
            List<Line> lines,
            List<Station> stations) {

        if (lines == null || stations == null) {

            throw new IllegalArgumentException(
                    "Списки линий и станций не могут быть null"
            );
        }

        if (stations.isEmpty()) {

            throw new IllegalArgumentException(
                    "Граф должен содержать хотя бы одну станцию"
            );
        }

        if (lines.contains(null)) {

            throw new IllegalArgumentException(
                    "Список линий содержит null"
            );
        }

        this.lines = Collections.unmodifiableList(
                new ArrayList<>(lines)
        );

        this.stations = Collections.unmodifiableList(
                new ArrayList<>(stations)
        );

        this.adjacency =
                new int[stations.size()][stations.size()];

        initializeStationIndex();

        logger.info(
                "Создан граф: {} линий, {} станций, "
                        + "размер матрицы {} x {}",
                this.lines.size(),
                this.stations.size(),
                adjacency.length,
                adjacency.length
        );
    }

    /**
     * Формирует индекс станций по названиям
     * и проверяет корректность исходных данных.
     *
     * @throws IllegalArgumentException при некорректных данных
     */
    private void initializeStationIndex() {

        for (int i = 0; i < stations.size(); i++) {

            Station station = stations.get(i);

            if (station == null) {

                throw new IllegalArgumentException(
                        "Список станций содержит null"
                );
            }

            if (station.getIndex() != i) {

                throw new IllegalArgumentException(
                        "Индекс станции «"
                                + station.getName()
                                + "» не совпадает с ее позицией"
                );
            }

            String name = station.getName();

            if (name == null || name.trim().isEmpty()) {

                throw new IllegalArgumentException(
                        "Название станции не может быть пустым"
                );
            }

            if (byName.containsKey(name)) {

                throw new IllegalArgumentException(
                        "Обнаружено повторяющееся название станции: "
                                + name
                );
            }

            byName.put(name, station);
        }
    }

    /**
     * Добавляет неориентированное ребро графа.
     *
     * @param a первая станция
     * @param b вторая станция
     * @param minutes время перемещения в минутах
     * @throws IllegalArgumentException при некорректных данных
     */
    public void connect(
            Station a,
            Station b,
            int minutes) {

        validateStation(a);
        validateStation(b);

        if (a == b) {

            throw new IllegalArgumentException(
                    "Нельзя соединить станцию саму с собой"
            );
        }

        if (minutes <= 0) {

            throw new IllegalArgumentException(
                    "Время перемещения должно быть положительным"
            );
        }

        adjacency[a.getIndex()][b.getIndex()] = minutes;
        adjacency[b.getIndex()][a.getIndex()] = minutes;

        logger.trace(
                "Добавлено ребро: {} <-> {}, вес: {} мин",
                a.getName(),
                b.getName(),
                minutes
        );
    }

    /**
     * Возвращает количество вершин графа.
     *
     * @return количество станций
     */
    public int size() {
        return stations.size();
    }

    /**
     * Возвращает станцию по ее индексу.
     *
     * @param index индекс станции
     * @return объект станции
     * @throws IllegalArgumentException при некорректном индексе
     */
    public Station getStation(int index) {

        validateIndex(index);

        return stations.get(index);
    }

    /**
     * Возвращает неизменяемый список станций.
     *
     * @return список станций
     */
    public List<Station> getStations() {
        return stations;
    }

    /**
     * Возвращает неизменяемый список линий.
     *
     * @return список линий метрополитена
     */
    public List<Line> getLines() {
        return lines;
    }

    /**
     * Выполняет поиск станции по названию.
     *
     * @param name название станции
     * @return найденная станция или пустой Optional
     */
    public Optional<Station> findByName(String name) {

        return Optional.ofNullable(byName.get(name));
    }

    /**
     * Проверяет наличие ребра между двумя вершинами.
     *
     * @param a индекс первой вершины
     * @param b индекс второй вершины
     * @return true, если ребро существует
     * @throws IllegalArgumentException при некорректных индексах
     */
    public boolean hasEdge(int a, int b) {

        validateIndex(a);
        validateIndex(b);

        return adjacency[a][b] > 0;
    }

    /**
     * Возвращает вес ребра между двумя вершинами.
     *
     * @param a индекс первой вершины
     * @param b индекс второй вершины
     * @return время перемещения или 0 при отсутствии ребра
     * @throws IllegalArgumentException при некорректных индексах
     */
    public int getWeight(int a, int b) {

        validateIndex(a);
        validateIndex(b);

        return adjacency[a][b];
    }

    /**
     * Проверяет корректность индекса вершины.
     *
     * @param index проверяемый индекс
     * @throws IllegalArgumentException при некорректном индексе
     */
    private void validateIndex(int index) {

        if (index < 0 || index >= stations.size()) {

            throw new IllegalArgumentException(
                    "Некорректный индекс станции: " + index
            );
        }
    }

    /**
     * Проверяет принадлежность станции текущему графу.
     *
     * @param station проверяемая станция
     * @throws IllegalArgumentException если станция некорректна
     */
    private void validateStation(Station station) {

        if (station == null) {

            throw new IllegalArgumentException(
                    "Станция не может быть null"
            );
        }

        int index = station.getIndex();

        validateIndex(index);

        if (stations.get(index) != station) {

            throw new IllegalArgumentException(
                    "Станция не принадлежит текущему графу"
            );
        }
    }
}
