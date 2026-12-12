package metro.model;

/**
 * Положение подписи станции относительно её значка на схеме.
 */
public enum LabelSide {
    RIGHT("R"), LEFT("L"), ABOVE("A"), BELOW("B"),
    RIGHT_ABOVE("RA"), RIGHT_BELOW("RB"),
    LEFT_ABOVE("LA"), LEFT_BELOW("LB");

    private final String code;

    /**
     * Создаёт и инициализирует объект LabelSide.
     *
     * @param code код положения подписи
     */
    LabelSide(String code) {
        this.code = code;
    }

    /**
     * Преобразует код положения подписи в значение перечисления.
     *
     * @param code код положения подписи
     * @return результат операции
     * @throws IllegalArgumentException если значение не найдено
     */
    public static LabelSide fromCode(String code) {
        for (LabelSide side : values()) {
            if (side.code.equals(code)) {
                return side;
            }
        }
        throw new IllegalArgumentException("Неизвестный код положения подписи: " + code);
    }
}