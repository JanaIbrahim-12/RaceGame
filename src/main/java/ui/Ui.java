package ui;

import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import app.GameConfig;
import java.util.Set;

public final class Ui {
    public static final Color BG = Color.web("#12151a");
    public static final Color PANEL = Color.web("#1b2026");
    public static final Color PANEL_2 = Color.web("#262d36");
    public static final Color LINE = Color.web("#343c48");
    public static final Color TEXT = Color.web("#f2f4f7");
    public static final Color MUTED = Color.web("#98a2b1");
    public static final Color ACCENT = Color.web("#ffc21a");
    public static final Color P1 = Color.web("#38a8ff");
    public static final Color P2 = Color.web("#ff4d6d");
    public static final Color GOOD = Color.web("#5ee08a");
    public static final Color BOOST = Color.web("#5fd4ff");

    private static final String DISPLAY_FAMILY = pick("Bahnschrift", "Impact", "Haettenschweiler", "Oswald",
            "Arial Black", "Helvetica Neue", "Liberation Sans", "DejaVu Sans");
    private static final String TEXT_FAMILY = pick("Segoe UI", "SF Pro Text", "Helvetica Neue", "Inter",
            "Ubuntu", "Roboto", "Liberation Sans", "DejaVu Sans");
    private static final String MONO_FAMILY = pick("Consolas", "Menlo", "SF Mono", "DejaVu Sans Mono",
            "Liberation Mono", "Courier New");

    private Ui() {}

    private static String pick(String... families) {
        Set<String> installed = Set.copyOf(Font.getFamilies());
        for (String f : families) if (installed.contains(f)) return f;
        return Font.getDefault().getFamily();
    }

    public static Color playerColor(int index) { return index == 0 ? P1 : P2; }

    public static Font display(double size) {
        return Font.font(DISPLAY_FAMILY, FontWeight.BLACK, FontPosture.ITALIC, size);
    }

    public static Font text(double size, boolean bold) {
        return Font.font(TEXT_FAMILY, bold ? FontWeight.BOLD : FontWeight.NORMAL, size);
    }

    public static Font mono(double size) { return Font.font(MONO_FAMILY, FontWeight.BOLD, size); }

    public static Text text(String s, Font font, Color color) {
        Text t = new Text(s);
        t.setFont(font);
        t.setFill(color);
        return t;
    }

    public static Label label(String s, Font font, Color color) {
        Label l = new Label(s);
        l.setFont(font);
        l.setTextFill(color);
        return l;
    }

    public static String hex(Color c) {
        return String.format("#%02x%02x%02x", (int) Math.round(c.getRed() * 255),
                (int) Math.round(c.getGreen() * 255), (int) Math.round(c.getBlue() * 255));
    }

    public static Polygon slant(double w, double h, double skew) {
        return new Polygon(skew, 0, w, 0, w - skew, h, 0, h);
    }

    public static StackPane keyCap(String label) {
        double w = Math.max(36, 16 + label.length() * 11);
        Rectangle base = new Rectangle(w, 36, Color.web("#0d1014"));
        base.setArcWidth(8); base.setArcHeight(8);
        Rectangle top = new Rectangle(w, 32, PANEL_2);
        top.setArcWidth(8); top.setArcHeight(8);
        top.setStroke(LINE);
        StackPane cap = new StackPane(base, top, text(label, mono(16), TEXT));
        cap.setAlignment(Pos.TOP_CENTER);
        top.setTranslateY(0);
        ((Text) cap.getChildren().get(2)).setTranslateY(6);
        cap.setMaxSize(w, 36);
        cap.setMinSize(w, 36);
        return cap;
    }

    public static Pane screenBase() {
        Pane p = new Pane();
        p.setPrefSize(GameConfig.DESIGN_WIDTH, GameConfig.DESIGN_HEIGHT);
        p.setMinSize(GameConfig.DESIGN_WIDTH, GameConfig.DESIGN_HEIGHT);
        p.setMaxSize(GameConfig.DESIGN_WIDTH, GameConfig.DESIGN_HEIGHT);
        Canvas c = new Canvas(GameConfig.DESIGN_WIDTH, GameConfig.DESIGN_HEIGHT);
        GraphicsContext gc = c.getGraphicsContext2D();
        gc.setFill(BG);
        gc.fillRect(0, 0, c.getWidth(), c.getHeight());
        gc.setFill(Color.web("#ffffff", 0.025));
        for (double x = -800; x < c.getWidth(); x += 90)
            gc.fillPolygon(new double[]{x, x + 34, x + 34 + 800, x + 800}, new double[]{800, 800, 0, 0}, 4);
        int cell = 14;
        for (int i = 0; i < GameConfig.DESIGN_WIDTH / cell + 1; i++)
            for (int r = 0; r < 2; r++) {
                gc.setFill((i + r) % 2 == 0 ? Color.web("#ffffff", 0.10) : Color.web("#000000", 0.25));
                gc.fillRect(i * cell, GameConfig.DESIGN_HEIGHT - 2 * cell + r * cell, cell, cell);
            }
        p.getChildren().add(c);
        return p;
    }
}
