package metro.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Найденный маршрут: последовательность станций и время каждого перегона.
 */
public final class Route {
    private final List<Station> stations;
    private final List<Integer> legTimes; // legTimes.get(i) — время между i-й и (i+1)-й станциями

    /**
     * Создаёт и инициализирует объект Route.
     *
     * @param stations список станций
     * @param legTimes времена переходов
     */
    public Route(List<Station> stations, List<Integer> legTimes) {
        if (stations == null || legTimes == null || stations.isEmpty()) {
            throw new IllegalArgumentException("Маршрут не может быть пустым");
        }
        if (legTimes.size() != stations.size() - 1) {
            throw new IllegalArgumentException("Число перегонов должно быть на 1 меньше числа станций");
        }
        if (stations.stream().anyMatch(java.util.Objects::isNull) || legTimes.stream().anyMatch(t -> t == null || t <= 0)) {
            throw new IllegalArgumentException("Некорректные данные маршрута");
        }
        if (legTimes.stream().mapToLong(Integer::longValue).sum() > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Время маршрута превышает допустимое значение");
        }
        this.stations = Collections.unmodifiableList(new ArrayList<>(stations));
        this.legTimes = Collections.unmodifiableList(new ArrayList<>(legTimes));
    }

    /**
     * Возвращает неизменяемую последовательность станций маршрута.
     *
     * @return неизменяемую последовательность станций маршрута
     */
    public List<Station> getStations() {
        return stations;
    }

    /**
     * Возвращает первую станцию маршрута.
     *
     * @return первую станцию маршрута
     */
    public Station getStart() {
        return stations.get(0);
    }

    /**
     * Возвращает последнюю станцию маршрута.
     *
     * @return последнюю станцию маршрута
     */
    public Station getEnd() {
        return stations.get(stations.size() - 1);
    }

    /**
     * Время перегона между станциями i и i+1.
     *
     * @param i индекс элемента или перехода
     * @return время отдельного перехода
     */
    public int getLegTime(int i) {
        return legTimes.get(i);
    }


    /**
     * Вычисляет суммарное время маршрута
     * с использованием Stream API.
     *
     * @return общее время перемещения в минутах
     */
    public int getTotalTime() {

        return legTimes.stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    /**
     * Является ли переход между станциями i и i+1 пересадкой на другую линию.
     *
     * @param i индекс элемента или перехода
     * @return результат операции
     */
    public boolean isTransfer(int i) {
        return stations.get(i).getLine() != stations.get(i + 1).getLine();
    }

    /**
     * Вычисляет количество пересадок между линиями
     * с использованием Stream API.
     *
     * @return количество пересадок
     */
    public int getTransfersCount() {

        return (int) IntStream
                .range(0, stations.size() - 1)
                .filter(this::isTransfer)
                .count();
    }
}