package metro.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import metro.data.MetroGraphFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Управляет жизненным циклом JavaFX.
 */
public final class MetroApplication extends Application {
    private static final Logger LOG = LogManager.getLogger(MetroApplication.class);

    /**
     * Создаёт главное окно, подключает стили и обрабатывает ошибки запуска.
     *
     * @param stage основное окно приложения
     */
    @Override
    public void start(Stage stage) {
        try {
            LOG.info("Запуск приложения MetroSPb");
            Scene scene = new Scene(new MainFrame(MetroGraphFactory.createDefault()), 1280, 850);
            scene.getStylesheets().add(getClass().getResource("/metro.css").toExternalForm());
            stage.setTitle("MetroSPb — поиск маршрута");
            stage.setMinWidth(850);
            stage.setMinHeight(600);
            stage.setScene(scene);
            stage.show();
        } catch (RuntimeException ex) {
            LOG.error("Ошибка запуска", ex);
            new Alert(Alert.AlertType.ERROR, "Не удалось запустить приложение. Проверьте журнал.").showAndWait();
            javafx.application.Platform.exit();
        }
    }
}
