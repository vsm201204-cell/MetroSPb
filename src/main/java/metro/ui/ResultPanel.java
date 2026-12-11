package metro.ui;

import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;
import metro.model.Route;

/** Отображает статистику, пересадки и последовательность станций. */
final class ResultPanel extends VBox {
    private static final String[] COLORS={"#dc1e1e","#005adc","#00963c","#ff8c00","#8c28aa","#8b5a2b"};
    private final VBox content = new VBox(10);
    private final FadeTransition fade = new FadeTransition(Duration.millis(220),content);
    ResultPanel() {
        super(8); setPadding(new Insets(10)); setPrefWidth(350); setMinWidth(280);
        getStyleClass().add("card");
        Label title = new Label("Ваш маршрут"); title.getStyleClass().add("heading");
        ScrollPane scroll = new ScrollPane(content); scroll.setFitToWidth(true); scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(scroll, Priority.ALWAYS); getChildren().addAll(title,scroll);
        message("Выберите станции на карте или в списках.");
    }
    private Label label(String text,String style) { Label l=new Label(text); l.setWrapText(true); l.getStyleClass().add(style); return l; }
    private VBox card(String title) { VBox b=new VBox(8); b.getStyleClass().add("section"); b.getChildren().add(label(title,"section-title")); return b; }
    void message(String text) { fade.stop(); content.setOpacity(1); content.getChildren().setAll(label(text,"message")); }
    private VBox metric(String value,String title) {
        VBox b=new VBox(2,label(value,"metric-value"),label(title,"metric-label")); b.setAlignment(Pos.CENTER); b.getStyleClass().add("metric"); b.setMaxWidth(Double.MAX_VALUE); HBox.setHgrow(b,Priority.ALWAYS); return b;
    }
    void showRoute(Route route) {
        fade.stop(); content.getChildren().clear();
        VBox summary=card("ПОЕЗДКА"); summary.getChildren().addAll(label(route.getStart()+" → "+route.getEnd(),"route-title"),new HBox(5,metric(""+route.getTotalTime(),"мин"),metric(""+route.getStations().size(),"станций"),metric(""+route.getTransfersCount(),"пересадок")));
        content.getChildren().add(summary);
        VBox transfers=card("ПЕРЕСАДКИ");
        for(int i=1;i<route.getStations().size();i++) if(route.isTransfer(i-1)) {
            var a=route.getStations().get(i-1); var b=route.getStations().get(i);
            transfers.getChildren().add(label(a.getName()+" → "+b.getName()+" · "+route.getLegTime(i-1)+" мин\n"+a.getLine().getName()+" → "+b.getLine().getName(),"message"));
        }
        if(route.getTransfersCount()==0) transfers.getChildren().add(label("Без пересадок","message"));
        content.getChildren().add(transfers);
        VBox steps=card("ВСЕ СТАНЦИИ МАРШРУТА"); int elapsed=0;
        for(int i=0;i<route.getStations().size();i++) {
            if(i>0) elapsed+=route.getLegTime(i-1); var s=route.getStations().get(i);
            Label name=label(s.getName()+(i>0&&route.isTransfer(i-1)?" · пересадка":""),"message"); name.setMaxWidth(Double.MAX_VALUE); HBox.setHgrow(name,Priority.ALWAYS);
            Label time=label(elapsed+" мин","metric-label"); time.setMinWidth(50);
            HBox row=new HBox(8,name,time); row.setAlignment(Pos.CENTER_LEFT); row.setPadding(new Insets(6,0,6,9));
            row.setStyle("-fx-border-color: transparent transparent transparent "+COLORS[s.getLine().getIndex()%COLORS.length]+"; -fx-border-width: 0 0 0 4;"); steps.getChildren().add(row);
        }
        content.getChildren().add(steps); fade.setFromValue(.35); fade.setToValue(1); fade.playFromStart();
    }
}
