package ui;

import app.GameManager;
import app.Settings;
import audio.AudioManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.Node;

public final class SettingsScreen implements Screen {
    private final Pane root = Ui.screenBase();

    public SettingsScreen(GameManager gm) {
        AudioManager audio = AudioManager.get();
        VBox panel = new VBox(6);
        panel.setLayoutX(280);
        panel.setLayoutY(150);
        panel.setPrefWidth(720);
        panel.setPadding(new Insets(26, 36, 26, 36));
        panel.setStyle("-fx-background-color: #1b2026; -fx-border-color: #ffc21a; -fx-border-width: 0 0 0 6;");

        panel.getChildren().addAll(
                row("Music volume", "Plays only if you add music files", new SliderBar(audio.getMusicVolume(), audio::setMusicVolume, null)),
                row("Effects volume", "Engines, crashes and countdown", new SliderBar(audio.getSfxVolume(), audio::setSfxVolume, () -> audio.playSfx("checkpoint"))),
                row("Mute everything", "", new ToggleSwitch(audio.isMuted(), audio::setMuted)),
                row("Screen shake", "Camera kick on crashes", new ToggleSwitch(Settings.isScreenShake(), Settings::setScreenShake)),
                row("Smoke and sparks", "Turn off if the game runs slowly", new ToggleSwitch(Settings.isParticles(), Settings::setParticles)),
                row("Show controls before the race", "", new ToggleSwitch(Settings.isControlsHint(), Settings::setControlsHint)));

        Node back = new SkewButton("Back", true, 260, 58, gm::showMainMenu);
        back.setLayoutX(280);
        back.setLayoutY(650);
        root.getChildren().addAll(
                place(Ui.text("Settings", Ui.display(54), Ui.TEXT), 60, 96),
                place(Ui.text("Changes are saved automatically.", Ui.text(15, false), Ui.MUTED), 62, 124),
                panel, back);
    }

    private static javafx.scene.text.Text place(javafx.scene.text.Text t, double x, double y) {
        t.setX(x);
        t.setY(y);
        return t;
    }

    private static HBox row(String title, String sub, Node control) {
        VBox text = new VBox(2, Ui.text(title, Ui.text(19, true), Ui.TEXT));
        if (!sub.isEmpty()) text.getChildren().add(Ui.text(sub, Ui.text(13, false), Ui.MUTED));
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox r = new HBox(text, gap, control);
        r.setAlignment(Pos.CENTER_LEFT);
        r.setMinHeight(70);
        r.setStyle("-fx-border-color: #262d36; -fx-border-width: 0 0 1 0;");
        return r;
    }

    @Override public Pane root() { return root; }
}
