package metro.ui;

import metro.model.Route;
import metro.model.Station;

import java.util.List;

/**
 * Преобразует маршрут в текстовое описание.
 */
final class RouteFormatter {

    /**
     * Запрещает создание экземпляров служебного класса.
     */
    private RouteFormatter() {
    }

    /**
     * Формирует текстовое описание маршрута.
     *
     * @param route маршрут
     * @return результат операции
     */
    static String format(Route route) {
        List<Station> st = route.getStations();
        Station start = route.getStart();
        Station end = route.getEnd();
        StringBuilder sb = new StringBuilder();

        sb.append("Маршрут: ").append(start).append(" → ").append(end).append("\n\n");
        sb.append("Время в пути: ").append(route.getTotalTime()).append(" мин\n");
        sb.append("Станций на пути: ").append(st.size()).append("\n");
        sb.append("Пересадок: ").append(route.getTransfersCount()).append("\n\n");

        sb.append("Посадка: ").append(start)
                .append(" — линия ").append(start.getLine().getName()).append("\n");
        for (int i = 0; i < st.size() - 1; i++) {
            if (route.isTransfer(i)) {
                sb.append("Пересадка: ").append(st.get(i)).append(" → ").append(st.get(i + 1))
                        .append(" (линия ").append(st.get(i + 1).getLine().getName())
                        .append(", ").append(route.getLegTime(i)).append(" мин)\n");
            }
        }
        sb.append("Выход: ").append(end).append("\n\n");

        sb.append("Все станции маршрута:\n");
        int total = 0;
        for (int i = 0; i < st.size(); i++) {
            if (i > 0) {
                total += route.getLegTime(i - 1);
            }
            sb.append(String.format("%2d. %s  [%d мин]%n", i + 1, st.get(i), total));
        }
        return sb.toString();
    }
}