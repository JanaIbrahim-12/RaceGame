package ui;

import app.GameConfig;
import javafx.scene.Group;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import players.Player;
import race.RaceController;
import race.RaceTimer;
import tracks.Track;
import vehicles.Vehicle;
import java.util.List;

public final class HudView {
    private static final double PANEL_W = 470;
    private static final double H = GameConfig.HUD_HEIGHT;

    private final Pane root = new Pane();
    private final PlayerPanel[] panels = new PlayerPanel[2];
    private final Text timer;

    public HudView(Track track, List<Player> players, int laps) {
        root.setPrefSize(GameConfig.DESIGN_WIDTH, H);
        root.setMinSize(GameConfig.DESIGN_WIDTH, H);
        root.setMaxSize(GameConfig.DESIGN_WIDTH, H);
        Rectangle bg = new Rectangle(GameConfig.DESIGN_WIDTH, H, Color.web("#0c0e12"));
        root.getChildren().add(bg);

        panels[0] = new PlayerPanel(players.get(0), track.getCheckpoints().size(), false);
        panels[1] = new PlayerPanel(players.get(1), track.getCheckpoints().size(), true);
        panels[0].group.setLayoutX(0);
        panels[1].group.setLayoutX(GameConfig.DESIGN_WIDTH - PANEL_W);

        double cw = GameConfig.DESIGN_WIDTH - 2 * PANEL_W;
        Polygon center = new Polygon(0, 0, cw, 0, cw - 22, H, 22, H);
        center.setFill(Color.web("#161a20"));
        Group centerGroup = new Group(center);
        centerGroup.setLayoutX(PANEL_W);
        timer = Ui.text("00:00.00", Ui.mono(38), Ui.TEXT);
        Text sub = Ui.text(track.getTheme().display + "  \u00b7  " + laps + (laps == 1 ? " lap" : " laps"), Ui.text(13, false), Ui.MUTED);
        centerGroup.getChildren().addAll(timer, sub);
        timer.setX((cw - timer.getLayoutBounds().getWidth()) / 2); timer.setY(44);
        sub.setX((cw - sub.getLayoutBounds().getWidth()) / 2); sub.setY(66);

        root.getChildren().addAll(panels[0].group, centerGroup, panels[1].group);
    }

    public Pane getRoot() { return root; }

    public void update(RaceController race) {
        timer.setText(race.getTimer().format());
        for (PlayerPanel p : panels) p.update(race);
    }

    private static final class PlayerPanel {
        private static final double BAR_W = 121;
        private static final double PIPS_W = 84;

        private final Player player;
        private final Group group = new Group();
        private final Text pos, lap, speed, unit, status;
        private final Rectangle[] pips;
        private final Rectangle barFill, nitroFill, damageFill;
        private final Color color;
        private final double contentX, sx;

        PlayerPanel(Player player, int checkpoints, boolean mirrored) {
            this.player = player;
            this.color = Ui.playerColor(player.getIndex());
            contentX = mirrored ? 30 : 76;
            sx = contentX + 175;

            Polygon bg = mirrored ? new Polygon(0, 0, PANEL_W, 0, PANEL_W, H, 22, H) : new Polygon(0, 0, PANEL_W, 0, PANEL_W - 22, H, 0, H);
            bg.setFill(Color.web("#161a20"));
            Rectangle underline = new Rectangle(mirrored ? 22 : 0, H - 4, PANEL_W - 22, 4);
            underline.setFill(color);
            double tabW = 60;
            Polygon tab = mirrored ? new Polygon(PANEL_W - tabW, 0, PANEL_W, 0, PANEL_W, H, PANEL_W - tabW - 14, H)
                    : new Polygon(0, 0, tabW, 0, tabW - 14, H, 0, H);
            tab.setFill(color);
            double tabX = mirrored ? PANEL_W - tabW + 2 : 8;
            Text number = Ui.text("P" + (player.getIndex() + 1), Ui.display(26), Color.web("#0c0e12"));
            number.setX(tabX); number.setY(36);
            pos = Ui.text("1ST", Ui.text(13, true), Color.web("#0c0e12"));
            pos.setX(tabX + 2); pos.setY(58);

            Text name = Ui.text(player.getName(), Ui.text(20, true), Ui.TEXT);
            name.setX(contentX); name.setY(26);
            Text vehicle = Ui.text(player.getVehicle().getName(), Ui.text(13, false), Ui.MUTED);
            vehicle.setX(contentX); vehicle.setY(44);
            lap = Ui.text("LAP 1/1", Ui.text(17, true), Ui.ACCENT);
            lap.setX(contentX); lap.setY(68);

            pips = new Rectangle[checkpoints];
            double gap = 3;
            double pipW = Math.max(3, (PIPS_W - gap * Math.max(0, checkpoints - 1)) / Math.max(1, checkpoints));
            for (int i = 0; i < checkpoints; i++) {
                pips[i] = new Rectangle(contentX + 76 + i * (pipW + gap), 58, pipW, 6);
                pips[i].setFill(Ui.LINE);
            }

            Text nitroLabel = Ui.text("NITRO", Ui.text(10, true), Ui.MUTED);
            nitroLabel.setX(sx); nitroLabel.setY(15);
            Rectangle nitroBack = new Rectangle(sx + 44, 8, BAR_W, 7);
            nitroBack.setFill(Ui.LINE);
            nitroFill = new Rectangle(sx + 44, 8, BAR_W, 7);
            nitroFill.setFill(Ui.BOOST);
            Text damageLabel = Ui.text("DAMAGE", Ui.text(10, true), Ui.MUTED);
            damageLabel.setX(sx); damageLabel.setY(29);
            Rectangle damageBack = new Rectangle(sx + 44, 22, BAR_W, 7);
            damageBack.setFill(Ui.LINE);
            damageFill = new Rectangle(sx + 44, 22, 0, 7);
            damageFill.setFill(Color.web("#fb7185"));

            status = Ui.text("", Ui.text(12, true), Ui.MUTED);
            status.setX(sx); status.setY(48);
            speed = Ui.text("0", Ui.mono(32), Ui.TEXT);
            speed.setY(58);
            unit = Ui.text("km/h", Ui.text(12, false), Ui.MUTED);
            unit.setY(58);
            Rectangle barBack = new Rectangle(sx, 66, 165, 6);
            barBack.setFill(Ui.LINE);
            barFill = new Rectangle(sx, 66, 0, 6);
            barFill.setFill(Ui.ACCENT);

            group.getChildren().addAll(bg, underline, tab, number, pos, name, vehicle, lap,
                    nitroLabel, nitroBack, nitroFill, damageLabel, damageBack, damageFill,
                    status, speed, unit, barBack, barFill);
            group.getChildren().addAll(pips);
        }

        void update(RaceController race) {
            Vehicle v = player.getVehicle();
            lap.setText("LAP " + Math.min(player.getCompletedLaps() + 1, player.getRequiredLaps()) + "/" + player.getRequiredLaps());

            int passed = player.isFinishArmed() ? pips.length : player.getNextCheckpoint();
            for (int i = 0; i < pips.length; i++) pips[i].setFill(i < passed ? color : Ui.LINE);

            double top = v.getMaxSpeed() * GameConfig.SPEED_SCALE;
            double kmh = Math.abs(v.getSpeed()) / GameConfig.SPEED_SCALE * GameConfig.KMH_PER_UNIT;
            speed.setText(String.valueOf((int) Math.round(kmh)));
            double right = sx + 120;
            speed.setX(right - speed.getLayoutBounds().getWidth());
            unit.setX(right + 6);
            boolean boosting = v.getBoostTimer() > 0;
            barFill.setWidth(165 * Math.min(1, Math.abs(v.getSpeed()) / (top * Vehicle.BOOST_SPEED_MULTIPLIER)));
            barFill.setFill(boosting ? Ui.BOOST : Ui.ACCENT);

            nitroFill.setWidth(BAR_W * Math.max(0, Math.min(1, v.getNitroCharge() / 100.0)));
            nitroFill.setFill(player.isNitroActive() ? Color.WHITE : Ui.BOOST);
            double damage = Math.max(0, Math.min(1, v.getDamage() / 100.0));
            damageFill.setWidth(BAR_W * damage);
            damageFill.setFill(damage >= 0.55 ? Color.web("#ef4444") : Color.web("#fb923c"));

            int place = race.getPosition(player);
            pos.setText(place == 1 ? "1ST" : "2ND");

            if (v.getOilTimer() > 0) {
                status.setText("SLICK " + String.format("%.1f", v.getOilTimer()));
                status.setFill(Color.web("#c084fc"));
            } else if (boosting) {
                status.setText("BOOST " + String.format("%.1f", v.getBoostTimer()));
                status.setFill(Ui.BOOST);
            } else if (player.isNitroActive()) {
                status.setText("NITRO ON");
                status.setFill(Ui.BOOST);
            } else {
                status.setText("");
            }
        }
    }
}
