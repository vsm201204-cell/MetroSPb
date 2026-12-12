package metro.graph;

import metro.model.Route;
import metro.model.Station;

import java.util.Optional;

/**
 * Стратегия поиска маршрута. Позволяет подменить алгоритм без изменения интерфейса.
 */
public interface RouteFinder {

    /**
     * Ищет маршрут с минимальным временем перемещения.
     *
     * @param graph граф метрополитена
     * @param from  начальная станция или положение начала участка
     * @param to    конечная станция или положение конца участка
     * @return кратчайший по времени маршрут или empty, если станции не связаны
     */
    Optional<Route> findRoute(MetroGraph graph, Station from, Station to);
}