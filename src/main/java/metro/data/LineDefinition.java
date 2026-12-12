package metro.data;

import metro.model.LabelSide;

/**
 * Описание линии в исходных данных: станции, время перегонов и геометрия схемы.
 */
public final class LineDefinition {
    private final String name;
    private final String[] stationNames;
    private final int[] travelTimes;        // между соседними станциями, длина = станций - 1
    private final int[][] path;             // вершины ломаной линии {x, y}
    private final int[][] coordinates;      // координаты каждой станции {x, y}
    private final LabelSide[] labelSides;   // положение подписи каждой станции

    /**
     * Создаёт и инициализирует объект LineDefinition.
     *
     * @param labelCodes   коды положения подписей через пробел, по одному на станцию:
     *                     R, L, A, B, RA, RB, LA, LB
     * @param name         название
     * @param stationNames названия станций
     * @param travelTimes  время перегонов
     * @param path         координаты ломаной
     * @param coordinates  координаты станций
     */
    public LineDefinition(String name, String[] stationNames, int[] travelTimes,
                          int[][] path, int[][] coordinates, String labelCodes) {
        if (travelTimes.length != stationNames.length - 1) {
            throw new IllegalArgumentException(
                    "Линия «" + name + "»: число перегонов должно быть на 1 меньше числа станций");
        }
        if (coordinates.length != stationNames.length) {
            throw new IllegalArgumentException(
                    "Линия «" + name + "»: координаты нужны для каждой станции");
        }
        if (path.length < 2) {
            throw new IllegalArgumentException(
                    "Линия «" + name + "»: в ломаной должно быть минимум 2 точки");
        }
        String[] codes = labelCodes.trim().split("\\s+");
        if (codes.length != stationNames.length) {
            throw new IllegalArgumentException(
                    "Линия «" + name + "»: подписей " + codes.length
                            + ", а станций " + stationNames.length);
        }

        this.name = name;
        this.stationNames = stationNames.clone();
        this.travelTimes = travelTimes.clone();
        this.path = deepCopy(path);
        this.coordinates = deepCopy(coordinates);
        this.labelSides = new LabelSide[codes.length];
        for (int i = 0; i < codes.length; i++) {
            this.labelSides[i] = LabelSide.fromCode(codes[i]);
        }
    }

    /**
     * Создаёт независимую копию двумерного массива.
     *
     * @param source исходный массив
     * @return результат операции
     */
    private static int[][] deepCopy(int[][] source) {
        int[][] copy = new int[source.length][];
        for (int i = 0; i < source.length; i++) {
            copy[i] = source[i].clone();
        }
        return copy;
    }

    /**
     * Возвращает название объекта.
     *
     * @return название объекта
     */
    public String getName() {
        return name;
    }

    /**
     * Возвращает число станций линии.
     *
     * @return число станций линии
     */
    public int getStationCount() {
        return stationNames.length;
    }

    /**
     * Возвращает название станции по индексу.
     *
     * @param i индекс элемента или перехода
     * @return название станции по индексу
     */
    public String getStationName(int i) {
        return stationNames[i];
    }

    /**
     * Возвращает время перегона по индексу.
     *
     * @param i индекс элемента или перехода
     * @return время перегона по индексу
     */
    public int getTravelTime(int i) {
        return travelTimes[i];
    }

    /**
     * Возвращает копию координат ломаной линии.
     *
     * @return копию координат ломаной линии
     */
    public int[][] getPath() {
        return deepCopy(path);
    }

    /**
     * Возвращает горизонтальную координату.
     *
     * @param i индекс элемента или перехода
     * @return горизонтальную координату
     */
    public int getX(int i) {
        return coordinates[i][0];
    }

    /**
     * Возвращает вертикальную координату.
     *
     * @param i индекс элемента или перехода
     * @return вертикальную координату
     */
    public int getY(int i) {
        return coordinates[i][1];
    }

    /**
     * Возвращает положение подписи станции.
     *
     * @param i индекс элемента или перехода
     * @return положение подписи станции
     */
    public LabelSide getLabelSide(int i) {
        return labelSides[i];
    }
}