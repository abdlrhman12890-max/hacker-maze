// A cell coordinate in the maze grid.
public class Position {
    public final int row;
    public final int col;

    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public boolean equals(Position other) {
        return other != null && this.row == other.row && this.col == other.col;
    }

    public String toString() {
        return "(" + row + ", " + col + ")";
    }
}
