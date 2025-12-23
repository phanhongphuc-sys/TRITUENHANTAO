
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class CoGanhPanel extends JPanel implements ActionListener {
    private final Game game = new Game();
    private final Timer timer = new Timer(1000 / CG.FPS, this);

    public CoGanhPanel() {
        setPreferredSize(new Dimension(CG.WIDTH + CG.MARGIN * 2, CG.WIDTH + CG.MARGIN * 2));
        setBackground(CG.WHITE);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int x = e.getX(), y = e.getY();
                int row = (int) Math.floor((y - CG.MARGIN / 2.0) / CG.ROWWIDTH);
                int col = (int) Math.floor((x - CG.MARGIN / 2.0) / CG.ROWWIDTH);
                if (row >= 0 && row < CG.ROWS && col >= 0 && col < CG.COLS) {
                    game.select(row, col);
                    repaint();
                }
            }
        });

        timer.start();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (game.findWinner()) {
            // Kết thúc game, dừng timer
            timer.stop();
        } else {
            // Lượt AI (Đỏ)
            if (game.turn.equals(CG.RED_COLOR)) {
                AI.Result res = AI.minimax(new Board(game.board), 3, true);
                if (res.board != null) {
                    game.moveOfAl(res.board);
                }
            }
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics gg) {
        super.paintComponent(gg);
        Graphics2D g = (Graphics2D) gg;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawGrid(g);
        drawPieces(g);
        drawValidMoves(g);
        drawStatus(g);
    }

    private void drawGrid(Graphics2D g) {
        g.setColor(CG.GREY);
        g.setStroke(new BasicStroke(2f));

        // Kẻ ngang, dọc
        for (int i = 0; i < CG.ROWS; i++) {
            int y = CG.MARGIN + i * CG.ROWWIDTH;
            g.drawLine(CG.MARGIN, y, CG.MARGIN + CG.WIDTH, y);
        }
        for (int i = 0; i < CG.COLS; i++) {
            int x = CG.MARGIN + i * CG.ROWWIDTH;
            g.drawLine(x, CG.MARGIN, x, CG.MARGIN + CG.WIDTH);
        }

        // Các đường chéo
        g.drawLine(CG.MARGIN, CG.MARGIN, CG.MARGIN + CG.ROWWIDTH * 2, CG.MARGIN + CG.ROWWIDTH * 2);
        g.drawLine(CG.MARGIN + CG.ROWWIDTH * 2, CG.MARGIN, CG.MARGIN + CG.ROWWIDTH * 4, CG.MARGIN + CG.ROWWIDTH * 2);
        g.drawLine(CG.MARGIN, CG.MARGIN + CG.ROWWIDTH * 2, CG.MARGIN + CG.ROWWIDTH * 2, CG.MARGIN);
        g.drawLine(CG.MARGIN + CG.ROWWIDTH * 2, CG.MARGIN + CG.ROWWIDTH * 2, CG.MARGIN + CG.ROWWIDTH * 4, CG.MARGIN);

        g.drawLine(CG.MARGIN, CG.MARGIN + CG.ROWWIDTH * 2, CG.MARGIN + CG.ROWWIDTH * 2, CG.MARGIN + CG.ROWWIDTH * 4);
        g.drawLine(CG.MARGIN + CG.ROWWIDTH * 2, CG.MARGIN + CG.ROWWIDTH * 2, CG.MARGIN + CG.ROWWIDTH * 4,
                CG.MARGIN + CG.ROWWIDTH * 4);
        g.drawLine(CG.MARGIN, CG.MARGIN + CG.ROWWIDTH * 4, CG.MARGIN + CG.ROWWIDTH * 2, CG.MARGIN + CG.ROWWIDTH * 2);
        g.drawLine(CG.MARGIN + CG.ROWWIDTH * 2, CG.MARGIN + CG.ROWWIDTH * 4, CG.MARGIN + CG.ROWWIDTH * 4,
                CG.MARGIN + CG.ROWWIDTH * 2);
    }

    private void drawPieces(Graphics2D g) {
        for (int r = 0; r < CG.ROWS; r++) {
            for (int c = 0; c < CG.COLS; c++) {
                Piece p = game.board.getPiece(r, c);
                if (p != null) {
                    int x = CG.MARGIN + c * CG.ROWWIDTH;
                    int y = CG.MARGIN + r * CG.ROWWIDTH;
                    int outer = CG.RADIUS + CG.OUTLINE;

                    // Viền
                    g.setColor(p.selected ? CG.PURPLE : CG.GREY);
                    g.fillOval(x - outer, y - outer, outer * 2, outer * 2);

                    // Thân quân
                    g.setColor(p.color);
                    g.fillOval(x - CG.RADIUS, y - CG.RADIUS, CG.RADIUS * 2, CG.RADIUS * 2);
                }
            }
        }
    }

    private void drawValidMoves(Graphics2D g) {
        List<Point> moves = game.validMoves;
        if (moves == null || moves.isEmpty())
            return;

        g.setColor(CG.YELLOW);
        int r = 15;
        for (Point m : moves) {
            int cx = CG.MARGIN + m.y * CG.ROWWIDTH;
            int cy = CG.MARGIN + m.x * CG.ROWWIDTH;
            g.fillOval(cx - r, cy - r, r * 2, r * 2);
        }
    }

    private void drawStatus(Graphics2D g) {
        g.setColor(CG.BLACK);

        String turnText = game.turn.equals(CG.BLUE_COLOR) ? "Lượt: Xanh" : "Lượt: Đỏ";
        String countsText = "  RedLeft: " + game.board.redLeft + "  BlueLeft: " + game.board.blueLeft;

        int baseX = 10;
        int baseY = 20; // một dòng duy nhất

        // Vẽ phần "Lượt: ..."
        g.drawString(turnText, baseX, baseY);

        // Đo độ rộng để đặt RedLeft/BlueLeft ngay sau "Lượt: ..."
        int turnWidth = g.getFontMetrics().stringWidth(turnText);

        // Khoảng cách nhỏ giữa hai cụm
        int gap = 12;

        // Vẽ RedLeft/BlueLeft cùng hàng
        g.drawString(countsText, baseX + turnWidth + gap, baseY);

        // Thông báo thắng, vẽ ở hàng kế tiếp (nếu có)
        if (game.winner != null) {
            String w = game.winner.equals(CG.RED_COLOR) ? "Đỏ thắng!" : "Xanh thắng!";
            int indentation = 250; // Khoảng cách thụt vào (có thể thay đổi giá trị này)
            g.drawString(w, baseX + indentation, baseY); // Thêm khoảng cách thụt dựa trên giá trị indentation
        }
    }}
