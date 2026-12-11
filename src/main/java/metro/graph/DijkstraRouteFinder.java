
package metro.graph;

import metro.model.Route;
import metro.model.Station;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Реализация алгоритма Дейкстры для поиска
 * кратчайшего пути по матрице смежности.
 *
 * Вычислительная сложность составляет O(n²).
 */
public final class DijkstraRouteFinder implements RouteFinder {

    private static final Logger logger =
            LogManager.getLogger(DijkstraRouteFinder.class);

    private static final int INF = Integer.MAX_VALUE / 2;

    /** Создаёт алгоритм поиска кратчайшего пути. */
    public DijkstraRouteFinder() {
    }

    /**
     * Выполняет поиск маршрута с минимальным
     * суммарным временем перемещения.
     *
     * @param graph граф метрополитена
     * @param from начальная станция
     * @param to конечная станция
     * @return найденный маршрут или пустой Optional
     * @throws IllegalArgumentException при некорректных параметрах
     */
    @Override
    public Optional<Route> findRoute(
            MetroGraph graph,
            Station from,
            Station to) {

        validateInput(graph, from, to);

        logger.debug(
                "Запуск алгоритма Дейкстры: {} -> {}",
                from.getName(),
                to.getName()
        );

        int n = graph.size();
        int src = from.getIndex();
        int dst = to.getIndex();

        int[] dist = new int[n];
        int[] prev = new int[n];
        boolean[] used = new boolean[n];

        Arrays.fill(dist, INF);
        Arrays.fill(prev, -1);

        dist[src] = 0;

        for (int iteration = 0; iteration < n; iteration++) {

            int v = findMinVertex(dist, used);

            if (v == -1 || dist[v] == INF) {
                break;
            }

            used[v] = true;

            if (v == dst) {
                break;
            }

            relaxEdges(graph, v, dist, prev, used);
        }

        if (dist[dst] == INF) {

            logger.warn(
                    "Путь между станциями {} и {} отсутствует",
                    from.getName(),
                    to.getName()
            );

            return Optional.empty();
        }

        Route route = buildRoute(graph, prev, dst);

        logger.debug(
                "Алгоритм Дейкстры завершен. "
                        + "Минимальное время: {} мин",
                dist[dst]
        );

        return Optional.of(route);
    }

    /**
     * Находит необработанную вершину
     * с минимальным известным расстоянием.
     *
     * @param dist массив минимальных расстояний
     * @param used массив обработанных вершин
     * @return индекс вершины или -1, если вершина отсутствует
     */
    private int findMinVertex(int[] dist, boolean[] used) {

        int vertex = -1;

        for (int i = 0; i < dist.length; i++) {

            if (!used[i]
                    && (vertex == -1 || dist[i] < dist[vertex])) {

                vertex = i;
            }
        }

        return vertex;
    }

    /**
     * Выполняет релаксацию ребер выбранной вершины.
     *
     * @param graph граф метрополитена
     * @param v индекс текущей вершины
     * @param dist массив минимальных расстояний
     * @param prev массив предшественников
     * @param used массив обработанных вершин
     */
    private void relaxEdges(
            MetroGraph graph,
            int v,
            int[] dist,
            int[] prev,
            boolean[] used) {

        for (int u = 0; u < graph.size(); u++) {

            if (used[u] || !graph.hasEdge(v, u)) {
                continue;
            }

            int weight = graph.getWeight(v, u);

            long newDistance = (long) dist[v] + weight;

            if (newDistance < dist[u]) {

                dist[u] = (int) newDistance;
                prev[u] = v;
            }
        }
    }

    /**
     * Восстанавливает маршрут по массиву предшественников.
     *
     * @param graph граф метрополитена
     * @param prev массив предшественников
     * @param dst индекс конечной станции
     * @return сформированный маршрут
     */
    private Route buildRoute(
            MetroGraph graph,
            int[] prev,
            int dst) {

        List<Station> stations = new ArrayList<>();

        for (int v = dst; v != -1; v = prev[v]) {
            stations.add(graph.getStation(v));
        }

        Collections.reverse(stations);

        List<Integer> legTimes = new ArrayList<>();

        for (int i = 1; i < stations.size(); i++) {

            int from = stations.get(i - 1).getIndex();
            int to = stations.get(i).getIndex();

            legTimes.add(graph.getWeight(from, to));
        }

        return new Route(stations, legTimes);
    }

    /**
     * Проверяет корректность входных параметров алгоритма.
     *
     * @param graph граф метрополитена
     * @param from начальная станция
     * @param to конечная станция
     * @throws IllegalArgumentException при некорректных данных
     */
    private void validateInput(
            MetroGraph graph,
            Station from,
            Station to) {

        if (graph == null) {

            throw new IllegalArgumentException(
                    "Граф не может быть null"
            );
        }

        validateStation(graph, from);
        validateStation(graph, to);
    }

    /**
     * Проверяет принадлежность станции графу.
     *
     * @param graph граф метрополитена
     * @param station проверяемая станция
     * @throws IllegalArgumentException если станция некорректна
     */
    private void validateStation(
            MetroGraph graph,
            Station station) {

        if (station == null) {

            throw new IllegalArgumentException(
                    "Станция не может быть null"
            );
        }

        int index = station.getIndex();

        if (index < 0
                || index >= graph.size()
                || graph.getStation(index) != station) {

            throw new IllegalArgumentException(
                    "Станция не принадлежит графу"
            );
        }
    }
}
