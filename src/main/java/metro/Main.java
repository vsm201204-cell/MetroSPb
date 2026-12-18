package metro;

import javafx.application.Application;
import metro.ui.MetroApplication;

/**
 * Точка входа, независимая от механизма запуска JavaFX.
 */
public final class Main {
    /**
     * Предотвращает создание экземпляров класса Main.
     */
    private Main() {
    }

    /**
     * Запускает графическое приложение.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        Application.launch(MetroApplication.class, args);
    }
}