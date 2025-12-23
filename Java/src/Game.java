import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

public class Game {
    public Board board;
    public Piece selected;
    public Color turn; // lượt hiện tại
    public List<Point> validMoves;
    public Color winner;

    public Game() {
        _init();
    }

    private void _init() {
        this.board = new Board();
        this.selected = null;
        this.turn = CG.BLUE_COLOR; // BLUE đi trước
        this.validMoves = new ArrayList<>();
        this.winner = null;
    }

    public void resetGame() {
        _init();
    }

    public boolean findWinner() {
        if (board.blueLeft <= 0) {
            winner = CG.RED_COLOR;
            return true;
        } else if (board.redLeft <= 0) {
            winner = CG.BLUE_COLOR;
            return true;
        }
        return false;
    }

    public void changeTurn() {
        this.turn = this.turn.equals(CG.BLUE_COLOR) ? CG.RED_COLOR : CG.BLUE_COLOR;
    }

    //suy nghĩ chọn nước đi
    public void select(int row, int col) {
        if (row < 0 || row >= CG.ROWS || col < 0 || col >= CG.COLS)
            return;

        Piece piece = board.getPiece(row, col);
        boolean inValid = containsPoint(validMoves, row, col);

        if (selected != null) {
            // Di chuyển tới ô trống hợp lệ
            if (piece == null && inValid) {
                board.move(selected, row, col);
                selected.selected = false;
                selected = null;
                validMoves.clear();
                // Áp dụng nước gánh theo người vừa đi (turn hiện tại là người vừa di chuyển)
                board.ThucHienGanh(row, col, turn);
                changeTurn();
                return;
            } else if (piece != null) {
                // chọn sang quân khác
                selected.selected = false;
                selected = null;
                select(row, col);
                return;
            }
        } else {
            // Chọn quân theo lượt
            if (piece != null && piece.color.equals(turn)) {
                piece.selected = true;
                selected = piece;
                validMoves = board.getValidMoves(piece);
            }
        }
    }

    //kiểm tra tiện ích
    private boolean containsPoint(List<Point> list, int r, int c) {
        for (Point p : list) {
            if (p.x == r && p.y == c)
                return true;
        }
        return false;
    }

    //nước di chuyển của Al
    public void moveOfAl(Board newBoard) {
        this.board = newBoard;
        changeTurn();
    }
}
