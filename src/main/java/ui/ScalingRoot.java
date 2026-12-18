package ui;

import app.GameConfig;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.transform.Scale;

public final class ScalingRoot extends Region {
    private final Scale scale = new Scale(1, 1, 0, 0);
    private Pane content;

    public ScalingRoot() {
        setBackground(new Background(new BackgroundFill(Color.web("#0a0c0f"), null, null)));
    }

    public void setContent(Pane next) {
        if (content != null) { content.getTransforms().remove(scale); getChildren().remove(content); }
        content = next;
        content.getTransforms().add(scale);
        getChildren().add(content);
        requestLayout();
    }

    @Override protected void layoutChildren() {
        if (content == null) return;
        double s = Math.min(getWidth() / GameConfig.DESIGN_WIDTH, getHeight() / GameConfig.DESIGN_HEIGHT);
        scale.setX(s);
        scale.setY(s);
        content.resizeRelocate((getWidth() - GameConfig.DESIGN_WIDTH * s) / 2,
                (getHeight() - GameConfig.DESIGN_HEIGHT * s) / 2, GameConfig.DESIGN_WIDTH, GameConfig.DESIGN_HEIGHT);
    }
}
