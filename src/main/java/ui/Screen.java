package ui;

import javafx.scene.layout.Pane;

public interface Screen {
    Pane root();
    default void onShow() {}
    default void onHide() {}
}
