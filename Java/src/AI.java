
import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

public final class AI {
    private AI() {
    }

    //hàm chứa điểm đánh giá và board tương ứng
    public static class Result {
        public final int score;
        public final Board board;

        public Result(int score, Board board) {
            this.score = score;
            this.board = board;
        }
    }

    //đệ quy
    public static Result minimax(Board currentBoard, int depth, boolean maxPlayer) {
        if (depth == 0 || currentBoard.isTerminal()) {
            return new Result(currentBoard.evaluation(), currentBoard);
        }

        if (maxPlayer) {
            int maxEval = Integer.MIN_VALUE;
            Board bestMove = null;
            for (Board move : getAllMovesOfBoard(currentBoard, CG.RED_COLOR)) {
                Result res = minimax(move, depth - 1, false);
                if (res.score >= maxEval) {
                    maxEval = res.score;
                    bestMove = move;
                }
            }
            return new Result(maxEval, bestMove);
        } else {
            int minEval = Integer.MAX_VALUE;
            Board bestMove = null;
            for (Board move : getAllMovesOfBoard(currentBoard, CG.BLUE_COLOR)) {
                Result res = minimax(move, depth - 1, true);
                if (res.score <= minEval) {
                    minEval = res.score;
                    bestMove = move;
                }
            }
            return new Result(minEval, bestMove);
        }
    }

    //tạo ra danh sách cho tất cả các nước đi hợp lệ
    private static List<Board> getAllMovesOfBoard(Board board, Color color) {
        List<Board> moves = new ArrayList<>();
        List<Piece> pieces = board.getAllPieces(color);

        for (Piece p : pieces) {
            List<Point> valids = board.getValidMoves(p);
            for (Point mv : valids) {
                Board tempBoard = new Board(board); // deep copy
                Piece tempPiece = tempBoard.getPiece(p.row, p.col);
                tempBoard.move(tempPiece, mv.x, mv.y);
                tempBoard.ThucHienGanh(mv.x, mv.y, color);
                moves.add(tempBoard);
            }
        }
        return moves;
    }
}
