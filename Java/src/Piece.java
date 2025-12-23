

import java.awt.Color;



public class Piece {
    public int row, col;
    public Color color;
    public boolean selected = false;

    public Piece(int row, int col, Color color) {
        this.row = row;
        this.col = col;
        this.color = color;
    }

    public void move(int row, int col) {
        this.row = row;
        this.col = col;
    }

    //đổi màu khi skip
    public void changeColor() {
        this.color = this.color.equals(CG.RED_COLOR) ? CG.BLUE_COLOR : CG.RED_COLOR;
    }
}

