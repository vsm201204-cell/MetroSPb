
package metro.graph;

import metro.data.MetroGraphFactory;
import metro.model.Route;
import metro.model.Station;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Модульные тесты алгоритма Дейкстры.
 */
public class DijkstraRouteFinderTest {

    private MetroGraph graph;
    private RouteFinder finder;

    /**
     * Подготавливает граф и алгоритм поиска.
     */
    @Before
    public void setUp() {

        graph = MetroGraphFactory.createDefault();
        finder = new DijkstraRouteFinder();
    }

    /**
     * Проверяет поиск маршрута между соседними станциями.
     */
    @Test
    public void testAdjacentStations() {

        Station from = graph.findByName("Девяткино").get();
        Station to = graph.findByName("Гражданский проспект").get();

        Optional<Route> result =
                finder.findRoute(graph, from, to);

        assertTrue(result.isPresent());

        Route route = result.get();

        assertEquals(2, route.getStations().size());

        assertEquals(
                graph.getWeight(from.getIndex(), to.getIndex()),
                route.getTotalTime()
        );

        assertEquals(0, route.getTransfersCount());
    }

    /**
     * Проверяет маршрут в пределах одной линии.
     */
    @Test
    public void testSameLineRoute() {

        Station from = graph.findByName("Девяткино").get();
        Station to = graph.findByName("Академическая").get();

        Route route = finder.findRoute(graph, from, to).get();

        assertEquals(from, route.getStart());
        assertEquals(to, route.getEnd());

        assertEquals(0, route.getTransfersCount());
        assertTrue(route.getTotalTime() > 0);
    }

    /**
     * Проверяет маршрут с пересадкой.
     */
    @Test
    public void testRouteWithTransfer() {

        Station from = graph.findByName("Девяткино").get();
        Station to = graph.findByName("Маяковская").get();

        Route route = finder.findRoute(graph, from, to).get();

        assertEquals(from, route.getStart());
        assertEquals(to, route.getEnd());

        assertTrue(route.getTransfersCount() > 0);
    }

    /**
     * Проверяет маршрут между одинаковыми станциями.
     */
    @Test
    public void testSameStation() {

        Station station = graph.getStation(0);

        Route route =
                finder.findRoute(graph, station, station).get();

        assertEquals(0, route.getTotalTime());
        assertEquals(1, route.getStations().size());
        assertEquals(0, route.getTransfersCount());
    }

    /**
     * Проверяет равенство времени прямого
     * и обратного маршрутов.
     */
    @Test
    public void testReverseRoute() {

        Station from = graph.getStation(0);
        Station to = graph.getStation(graph.size() - 1);

        Route direct =
                finder.findRoute(graph, from, to).get();

        Route reverse =
                finder.findRoute(graph, to, from).get();

        assertEquals(
                direct.getTotalTime(),
                reverse.getTotalTime()
        );
    }

    /**
     * Проверяет обработку отсутствующего графа.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNullGraph() {

        finder.findRoute(
                null,
                graph.getStation(0),
                graph.getStation(1)
        );
    }

    /**
     * Проверяет обработку отсутствующей начальной станции.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNullStartStation() {

        finder.findRoute(
                graph,
                null,
                graph.getStation(1)
        );
    }

    /**
     * Проверяет обработку отсутствующей конечной станции.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNullEndStation() {

        finder.findRoute(
                graph,
                graph.getStation(0),
                null
        );
    }

    /**
     * Проверяет обработку станции из другого графа.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testForeignStation() {

        MetroGraph anotherGraph =
                MetroGraphFactory.createDefault();

        finder.findRoute(
                graph,
                anotherGraph.getStation(0),
                graph.getStation(1)
        );
    }

    /**
     * Сравнивает результаты алгоритма Дейкстры
     * с алгоритмом Флойда — Уоршелла для всех пар станций.
     */
    @Test
    public void testAllRoutes() {

        int n = graph.size();
        int[][] distances = calculateReferenceDistances();

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {

                Optional<Route> result = finder.findRoute(
                        graph,
                        graph.getStation(i),
                        graph.getStation(j)
                );

                assertTrue(result.isPresent());

                assertEquals(
                        "Ошибка маршрута: " + i + " -> " + j,
                        distances[i][j],
                        result.get().getTotalTime()
                );
            }
        }
    }

    /**
     * Вычисляет эталонные расстояния между всеми
     * вершинами алгоритмом Флойда — Уоршелла.
     *
     * @return матрица кратчайших расстояний
     */
    private int[][] calculateReferenceDistances() {

        int n = graph.size();
        int inf = 1_000_000;

        int[][] distances = new int[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {

                if (i == j) {
                    distances[i][j] = 0;
                } else if (graph.hasEdge(i, j)) {
                    distances[i][j] = graph.getWeight(i, j);
                } else {
                    distances[i][j] = inf;
                }
            }
        }

        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {

                    distances[i][j] = Math.min(
                            distances[i][j],
                            distances[i][k] + distances[k][j]
                    );
                }
            }
        }

        return distances;
    }
}
