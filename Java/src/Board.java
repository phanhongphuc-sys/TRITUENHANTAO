
import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

public class Board {
    public Piece[][] board;
    public int redLeft = 8;
    public int blueLeft = 8;

    public Board() {
        board = new Piece[CG.ROWS][CG.COLS];
        createBoard();
    }

    // Copy constructor(deep copy)
    public Board(Board other) {
        this.board = new Piece[CG.ROWS][CG.COLS];
        for (int r = 0; r < CG.ROWS; r++) {
            for (int c = 0; c < CG.COLS; c++) {
                Piece p = other.board[r][c];
                if (p != null) {
                    this.board[r][c] = new Piece(p.row, p.col, p.color);
                    this.board[r][c].selected = p.selected;
                } else {
                    this.board[r][c] = null;
                }
            }
        }
        this.redLeft = other.redLeft;
        this.blueLeft = other.blueLeft;
    }

    //thiết lập vị trí quân màu
    public void createBoard() {
        for (int row = 0; row < CG.ROWS; row++) {
            for (int col = 0; col < CG.COLS; col++) {
                if (row == 0) {
                    board[row][col] = new Piece(row, col, CG.RED_COLOR);

                } else if (row == 1 && (col == 0 || col == CG.COLS - 1)) {
                    board[row][col] = new Piece(row, col, CG.RED_COLOR);

                } else if (row == 2 && col == CG.COLS - 1) {
                    board[row][col] = new Piece(row, col, CG.RED_COLOR);

                } else if (row == 2 && col == 0) {
                    board[row][col] = new Piece(row, col, CG.BLUE_COLOR);

                } else if (row == CG.ROWS - 2 && (col == 0 || col == CG.COLS - 1)) {
                    board[row][col] = new Piece(row, col, CG.BLUE_COLOR);

                } else if (row == CG.ROWS - 1) {
                    board[row][col] = new Piece(row, col, CG.BLUE_COLOR);

                } else {
                    board[row][col] = null;
                }
            }
        }
    }

    public Piece getPiece(int row, int col) {
        return board[row][col];
    }

    public void move(Piece piece, int row, int col) {
        board[piece.row][piece.col] = null;
        board[row][col] = piece;
        piece.move(row, col);
    }

    public List<Point> getValidMoves(Piece piece) {
        List<Point> moves = new ArrayList<>();
        int row = piece.row;
        int col = piece.col;

        // 4 hướng cơ bản
        if (row - 1 >= 0 && board[row - 1][col] == null)
            moves.add(new Point(row - 1, col)); //up

        if (row + 1 < CG.ROWS && board[row + 1][col] == null)
            moves.add(new Point(row + 1, col)); //down

        if (col - 1 >= 0 && board[row][col - 1] == null)
            moves.add(new Point(row, col - 1)); //left

        if (col + 1 < CG.COLS && board[row][col + 1] == null)
            moves.add(new Point(row, col + 1)); //right

        // Đường chéo (trừ CASEOF4)
        if (!CG.CASEOF4.contains(new Point(row, col))) {
            if (row - 1 >= 0 && col - 1 >= 0 && board[row - 1][col - 1] == null)
                moves.add(new Point(row - 1, col - 1));

            if (row - 1 >= 0 && col + 1 < CG.COLS && board[row - 1][col + 1] == null)
                moves.add(new Point(row - 1, col + 1));

            if (row + 1 < CG.ROWS && col - 1 >= 0 && board[row + 1][col - 1] == null)
                moves.add(new Point(row + 1, col - 1));

            if (row + 1 < CG.ROWS && col + 1 < CG.COLS && board[row + 1][col + 1] == null)
                moves.add(new Point(row + 1, col + 1));
        }
        return moves;
    }

    //heristic
    public int evaluation() {
        return redLeft - blueLeft;
    }

    //khi 1 bên win
    public boolean isTerminal() {
        return redLeft <= 0 || blueLeft <= 0;
    }

    //trả list các Piece của màu đỏ
    public List<Piece> getAllPieces(Color color) {
        List<Piece> res = new ArrayList<>();
        for (int r = 0; r < CG.ROWS; r++) {
            for (int c = 0; c < CG.COLS; c++) {
                Piece p = board[r][c];
                if (p != null && p.color.equals(color)) {
                    res.add(p);
                }
            }
        }
        return res;
    }

    // Thực hiện "gánh": lật màu hai quân kẹp và giảm đếm theo luật trong code
    public void ThucHienGanh(int row, int col, Color moverColor) {
        Color opponent = moverColor.equals(CG.BLUE_COLOR) ? CG.RED_COLOR : CG.BLUE_COLOR; //màu ngược lại

        // Ngang
        if (col - 1 >= 0 && col + 1 < CG.COLS) {
            Piece left = getPiece(row, col - 1);
            Piece right = getPiece(row, col + 1);
            if (left != null && right != null && left.color.equals(opponent) && right.color.equals(opponent)) {
                skip(left);
                skip(right);
            }
        }

        // Dọc
        if (row - 1 >= 0 && row + 1 < CG.ROWS) {
            Piece top = getPiece(row - 1, col);
            Piece bot = getPiece(row + 1, col);
            if (top != null && bot != null && top.color.equals(opponent) && bot.color.equals(opponent)) {
                skip(top);
                skip(bot);
            }
        }

        // Chéo (trừ CASEOF4)
        if (!CG.CASEOF4.contains(new Point(row, col))) {
            // Chéo trái
            if (row - 1 >= 0 && col - 1 >= 0 && row + 1 < CG.ROWS && col + 1 < CG.COLS) {
                Piece tl = getPiece(row - 1, col - 1);
                Piece br = getPiece(row + 1, col + 1);
                if (tl != null && br != null && tl.color.equals(opponent) && br.color.equals(opponent)) {
                    skip(tl);
                    skip(br);
                }
            }
            // Chéo phải
            if (row - 1 >= 0 && col + 1 < CG.COLS && row + 1 < CG.ROWS && col - 1 >= 0) {
                Piece tr = getPiece(row - 1, col + 1);
                Piece bl = getPiece(row + 1, col - 1);
                if (tr != null && bl != null && tr.color.equals(opponent) && bl.color.equals(opponent)) {
                    skip(tr);
                    skip(bl);
                }
            }

        }
    }

    //giảm số quân 2 bên tương ứng và chuyển màu
    private void skip(Piece piece) {
        if (piece.color.equals(CG.RED_COLOR)) {
            redLeft -= 1;
        } else {
            blueLeft -= 1;
        }
        piece.changeColor();
    }
}

