package metro.model;

/**
 * Линия метрополитена. Хранит ломаную, по которой она рисуется на схеме.
 */
public final class Line {
    private final int index;
    private final String name;
    private final int[][] path; // вершины ломаной {x, y}

    /**
     * Создаёт и инициализирует объект Line.
     *
     * @param index индекс элемента
     * @param name  название
     * @param path  координаты ломаной
     */
    public Line(int index, String name, int[][] path) {
        this.index = index;
        this.name = name;
        this.path = new int[path.length][];
        for (int i = 0; i < path.length; i++) {
            this.path[i] = path[i].clone();
        }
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
     * Возвращает независимую копию геометрии линии.
     *
     * @return копия вершин ломаной {x, y}
     */
    public int[][] getPath() {
        int[][] copy = new int[path.length][];
        for (int i = 0; i < path.length; i++) {
            copy[i] = path[i].clone();
        }
        return copy;
    }

    /**
     * Возвращает название для текстового представления.
     *
     * @return название для текстового представления
     */
    @Override
    public String toString() {
        return name;
    }
}