// The maze, stored as a 2D array of ints (the "array" part of the project).
// The map is written as text below so it is easy to read and change.
public class Maze {

    public static final int FLOOR = 0;
    public static final int WALL = 1;
    public static final int START = 2;
    public static final int SERVER = 3;
    public static final int KEY = 4;

    private static final String[] MAP = {
        "###############",
        "#P....#......K#",
        "#.###.#.#####.#",
        "#.#...#.....#.#",
        "#.#.#####.#.#.#",
        "#.#.......#.#.#",
        "#.#######.###.#",
        "#.......#.....#",
        "#.#############",
        "#G...........S#",
        "###############",
    };

    private final int[][] grid;

    public Maze() {
        grid = new int[MAP.length][MAP[0].length()];
        for (int r = 0; r < MAP.length; r++) {
            for (int c = 0; c < MAP[r].length(); c++) {
                char ch = MAP[r].charAt(c);
                switch (ch) {
                    case '#': grid[r][c] = WALL;   break;
                    case 'P': grid[r][c] = START;  break;
                    case 'S': grid[r][c] = SERVER; break;
                    case 'K': grid[r][c] = KEY;    break;
                    default:  grid[r][c] = FLOOR;  break; // '.' and 'G'
                }
            }
        }
    }

    public int rows() {
        return grid.length;
    }

    public int cols() {
        return grid[0].length;
    }

    public int get(int row, int col) {
        return grid[row][col];
    }

    public boolean isWall(int row, int col) {
        return grid[row][col] == WALL;
    }

    // Remove the key from the map once the player picks it up.
    public void clearKey(int row, int col) {
        grid[row][col] = FLOOR;
    }

    // Find the first cell of a given type (used to locate the start cell).
    public Position find(int type) {
        for (int r = 0; r < rows(); r++) {
            for (int c = 0; c < cols(); c++) {
                if (grid[r][c] == type) {
                    return new Position(r, c);
                }
            }
        }
        return null;
    }
}
