package fx;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public final class SkidMarks {
    private final Canvas canvas;
    private final double[] lastX = new double[8], lastY = new double[8];
    private final boolean[] has = new boolean[8];

    public SkidMarks(Canvas canvas) {
        this.canvas = canvas;
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setLineWidth(4);
        gc.setStroke(Color.web("#050505"));
    }

    public void mark(int id, double x, double y, double heading, double halfTrack, double rearOffset, double alpha) {
        double nx = -Math.sin(heading), ny = Math.cos(heading);
        double rx = x - Math.cos(heading) * rearOffset, ry = y - Math.sin(heading) * rearOffset;
        int slot = id * 2;
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setGlobalAlpha(alpha);
        for (int w = 0; w < 2; w++) {
            double side = w == 0 ? -1 : 1;
            double px = rx + nx * halfTrack * side, py = ry + ny * halfTrack * side;
            if (has[slot + w]) gc.strokeLine(lastX[slot + w], lastY[slot + w], px, py);
            lastX[slot + w] = px; lastY[slot + w] = py; has[slot + w] = true;
        }
        gc.setGlobalAlpha(1);
    }

    public void lift(int id) { has[id * 2] = false; has[id * 2 + 1] = false; }

    public void clear() {
        canvas.getGraphicsContext2D().clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        java.util.Arrays.fill(has, false);
    }
}
