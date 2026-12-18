package app;

import javafx.animation.FadeTransition;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.util.Duration;
import ui.ScalingRoot;
import ui.Screen;
import ui.Ui;

public class SceneManager {
    private final Stage stage;
    private final Scene scene;
    private final ScalingRoot root = new ScalingRoot();
    private Screen current;

    public SceneManager(Stage stage, double width, double height) {
        this.stage = stage;
        this.scene = new Scene(root, width, height, Ui.BG);
        stage.setScene(scene);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.F11) { stage.setFullScreen(!stage.isFullScreen()); e.consume(); }
        });
    }

    public void show(Screen screen) {
        if (current != null) current.onHide();
        current = screen;
        Pane content = screen.root();
        content.setOpacity(0);
        root.setContent(content);
        screen.onShow();
        FadeTransition fade = new FadeTransition(Duration.millis(220), content);
        fade.setToValue(1);
        fade.play();
    }

    public Scene scene() { return scene; }
    public Stage stage() { return stage; }
}
