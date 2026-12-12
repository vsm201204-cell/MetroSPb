package metro.data;

/**
 * Описание пересадки между станциями разных линий.
 */
public final class TransferDefinition {
    private final String stationA;
    private final String stationB;
    private final int minutes;

    /**
     * Создаёт и инициализирует объект TransferDefinition.
     *
     * @param stationA название первой станции
     * @param stationB название второй станции
     * @param minutes  время пересадки в минутах
     */
    public TransferDefinition(String stationA, String stationB, int minutes) {
        this.stationA = stationA;
        this.stationB = stationB;
        this.minutes = minutes;
    }

    /**
     * Возвращает название первой станции пересадки.
     *
     * @return название первой станции пересадки
     */
    public String getStationA() {
        return stationA;
    }

    /**
     * Возвращает название второй станции пересадки.
     *
     * @return название второй станции пересадки
     */
    public String getStationB() {
        return stationB;
    }

    /**
     * Возвращает длительность пересадки в минутах.
     *
     * @return длительность пересадки в минутах
     */
    public int getMinutes() {
        return minutes;
    }
}