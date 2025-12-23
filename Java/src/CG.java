
import java.awt.Color;
import java.awt.Point;
import java.util.HashSet;
import java.util.Set;

public final class CG {
    // Kích thước, tham số UI
    public static final int WIDTH = 600;
    public static final int MARGIN = 50;
    public static final int ROWS = 5;
    public static final int COLS = 5;
    public static final int ROWWIDTH = WIDTH / (ROWS - 1); // vẽ lưới
    public static final int RADIUS = 20;
    public static final int OUTLINE = 4;
    public static final int FPS = 60;

    // Màu sắc
    public static final Color ORANGE = new Color(255, 165, 0);
    public static final Color TURQUOISE = new Color(64, 224, 208);
    public static final Color WHITE = Color.WHITE;
    public static final Color BLACK = Color.BLACK;
    public static final Color RED_COLOR = new Color(255, 0, 0); // Đỏ
    public static final Color PURPLE = new Color(128, 0, 128);
    public static final Color GREEN = new Color(0, 255, 0);
    public static final Color GREY = new Color(128, 128, 128);
    public static final Color YELLOW = new Color(255, 255, 0);
    public static final Color BLUE_COLOR = new Color(0, 0, 255); // Blue

    // Các vị trí chỉ có tối đa 4 hướng đi (không cho đi chéo)
    public static final Set<Point> CASEOF4 = new HashSet<>();
    static {
        int[][] pts = { { 0, 1 }, { 0, 3 }, { 1, 0 }, { 1, 4 }, { 3, 0 }, { 3, 4 }, { 4, 1 }, { 4, 3 }, { 1, 2 },
                { 2, 1 }, { 2, 3 }, { 3, 2 } };
        for (int[] p : pts) {
            CASEOF4.add(new Point(p[0], p[1]));
        }
    }

    private CG() {

    }
}
