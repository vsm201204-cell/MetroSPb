
package metro.graph;

import metro.data.MetroGraphFactory;
import metro.model.Station;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Модульные тесты графа метрополитена.
 */
public class MetroGraphTest {

    private MetroGraph graph;

    /**
     * Создает граф перед каждым тестом.
     */
    @Before
    public void setUp() {
        graph = MetroGraphFactory.createDefault();
    }

    /**
     * Проверяет количество станций.
     */
    @Test
    public void testStationCount() {
        assertEquals(75, graph.size());
    }

    /**
     * Проверяет количество линий.
     */
    @Test
    public void testLineCount() {
        assertEquals(6, graph.getLines().size());
    }

    /**
     * Проверяет поиск существующей станции.
     */
    @Test
    public void testFindExistingStation() {
        assertTrue(
                graph.findByName("Девяткино").isPresent()
        );
    }

    /**
     * Проверяет поиск несуществующей станции.
     */
    @Test
    public void testFindUnknownStation() {
        assertFalse(
                graph.findByName("Несуществующая станция")
                        .isPresent()
        );
    }

    /**
     * Проверяет симметричность матрицы смежности.
     */
    @Test
    public void testAdjacencySymmetry() {

        for (int i = 0; i < graph.size(); i++) {
            for (int j = 0; j < graph.size(); j++) {

                assertEquals(
                        graph.getWeight(i, j),
                        graph.getWeight(j, i)
                );
            }
        }
    }

    /**
     * Проверяет отсутствие петель в графе.
     */
    @Test
    public void testNoSelfLoops() {

        for (int i = 0; i < graph.size(); i++) {
            assertEquals(0, graph.getWeight(i, i));
        }
    }

    /**
     * Проверяет количество ребер графа.
     */
    @Test
    public void testEdgeCount() {

        int edges = 0;

        for (int i = 0; i < graph.size(); i++) {
            for (int j = i + 1; j < graph.size(); j++) {

                if (graph.hasEdge(i, j)) {
                    edges++;
                }
            }
        }

        assertEquals(79, edges);
    }

    /**
     * Проверяет обработку отрицательного веса.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNegativeWeight() {

        graph.connect(
                graph.getStation(0),
                graph.getStation(1),
                -5
        );
    }

    /**
     * Проверяет обработку нулевого веса.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testZeroWeight() {

        graph.connect(
                graph.getStation(0),
                graph.getStation(1),
                0
        );
    }

    /**
     * Проверяет обработку некорректного индекса.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testInvalidIndex() {
        graph.getStation(-1);
    }

    /**
     * Проверяет обработку отсутствующей станции.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNullStation() {

        graph.connect(
                null,
                graph.getStation(0),
                3
        );
    }

    /**
     * Проверяет запрет соединения станции с собой.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testSelfConnection() {

        Station station = graph.getStation(0);

        graph.connect(station, station, 3);
    }
}
