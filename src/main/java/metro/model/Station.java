package metro.model;

/**
 * Станция метро: вершина графа. Неизменяемый объект.
 */
public final class Station {
    private final int index;   // номер строки/столбца в матрице смежности
    private final String name;
    private final Line line;
    private final int x;       // координаты на схеме
    private final int y;
    private final LabelSide labelSide;

    /**
     * Создаёт и инициализирует объект Station.
     *
     * @param index     индекс элемента
     * @param name      название
     * @param line      линия метрополитена
     * @param x         горизонтальная координата
     * @param y         вертикальная координата
     * @param labelSide положение подписи
     */
    public Station(int index, String name, Line line, int x, int y, LabelSide labelSide) {
        this.index = index;
        this.name = name;
        this.line = line;
        this.x = x;
        this.y = y;
        this.labelSide = labelSide;
    }

    /**
     * Возвращает индекс объекта.
     *
     * @return индекс объекта
     */
    public int getIndex() {
        return index;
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
     * Возвращает линию станции.
     *
     * @return линию станции
     */
    public Line getLine() {
        return line;
    }

    /**
     * Возвращает горизонтальную координату.
     *
     * @return горизонтальную координату
     */
    public int getX() {
        return x;
    }

    /**
     * Возвращает вертикальную координату.
     *
     * @return вертикальную координату
     */
    public int getY() {
        return y;
    }

    /**
     * Возвращает положение подписи станции.
     *
     * @return положение подписи станции
     */
    public LabelSide getLabelSide() {
        return labelSide;
    }

    /**
     * Используется выпадающими списками для отображения.
     *
     * @return название для текстового представления
     */
    @Override
    public String toString() {
        return name;
    }
}