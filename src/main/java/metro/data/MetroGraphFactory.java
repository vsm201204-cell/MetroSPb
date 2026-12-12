package metro.data;

import metro.graph.MetroGraph;
import metro.model.Line;
import metro.model.Station;

import java.util.ArrayList;
import java.util.List;

/**
 * Собирает граф (матрицу смежности) из описаний линий и пересадок.
 */
public final class MetroGraphFactory {

    /**
     * Запрещает создание экземпляров служебного класса.
     */
    private MetroGraphFactory() {
    }

    /**
     * Создаёт граф по встроенным данным метрополитена.
     *
     * @return результат операции
     */
    public static MetroGraph createDefault() {
        return create(MetroData.lines(), MetroData.transfers());
    }

    /**
     * Формирует граф из описаний линий и пересадок.
     *
     * @param lineDefs  описания линий
     * @param transfers описания пересадок
     * @return результат операции
     */
    public static MetroGraph create(List<LineDefinition> lineDefs, List<TransferDefinition> transfers) {
        List<Line> lines = new ArrayList<>();
        List<Station> stations = new ArrayList<>();
        List<Integer> offsets = new ArrayList<>();

        // 1. Создаём линии и станции
        int index = 0;
        for (int l = 0; l < lineDefs.size(); l++) {
            LineDefinition def = lineDefs.get(l);
            Line line = new Line(l, def.getName(), def.getPath());
            lines.add(line);
            offsets.add(index);
            for (int i = 0; i < def.getStationCount(); i++) {
                stations.add(new Station(index++, def.getStationName(i), line,
                        def.getX(i), def.getY(i), def.getLabelSide(i)));
            }
        }

        MetroGraph graph = new MetroGraph(lines, stations);

        // 2. Перегоны внутри линий
        for (int l = 0; l < lineDefs.size(); l++) {
            LineDefinition def = lineDefs.get(l);
            int offset = offsets.get(l);
            for (int i = 0; i < def.getStationCount() - 1; i++) {
                graph.connect(stations.get(offset + i), stations.get(offset + i + 1),
                        def.getTravelTime(i));
            }
        }

        // 3. Пересадки между линиями
        for (TransferDefinition tr : transfers) {
            graph.connect(require(graph, tr.getStationA()),
                    require(graph, tr.getStationB()),
                    tr.getMinutes());
        }
        return graph;
    }

    /**
     * Находит станцию по имени или сообщает об ошибке данных.
     *
     * @param graph граф метрополитена
     * @param name  название
     * @return результат операции
     * @throws IllegalArgumentException если значение не найдено
     */
    private static Station require(MetroGraph graph, String name) {
        return graph.findByName(name).orElseThrow(
                () -> new IllegalArgumentException("Неизвестная станция в данных: " + name));
    }
}