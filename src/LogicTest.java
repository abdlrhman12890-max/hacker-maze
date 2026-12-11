// Headless test of the game logic. Run it to prove the structures work:
//   javac src/*.java -d out   then   java -cp out LogicTest
// This class uses no JavaFX, so it runs anywhere, even without a display.
public class LogicTest {

    public static void main(String[] args) {
        testStructures();
        testQueueCycles();
        testUndo();
        testCaught();
        testFullWin();
        System.out.println("ALL TESTS PASS");
    }

    // Stack is LIFO, queue is FIFO, linked list keeps insertion order.
    static void testStructures() {
        MyStack<String> s = new MyStack<>();
        s.push("a"); s.push("b"); s.push("c");
        check(s.pop().equals("c"), "stack LIFO 1");
        check(s.pop().equals("b"), "stack LIFO 2");
        check(s.size() == 1, "stack size");

        MyQueue<Integer> q = new MyQueue<>();
        q.enqueue(1); q.enqueue(2); q.enqueue(3);
        check(q.dequeue() == 1, "queue FIFO 1");
        check(q.dequeue() == 2, "queue FIFO 2");
        check(q.size() == 1, "queue size");

        MyLinkedList<String> list = new MyLinkedList<>();
        list.addLast("x"); list.addLast("y");
        String[] snap = list.snapshot(10);
        check(snap.length == 2 && snap[1].equals("x") && snap[0].equals("y"),
              "linked list order, newest first");
    }

    // After a full patrol cycle the guard must be back where he started.
    static void testQueueCycles() {
        GameModel m = new GameModel();
        Position start = m.guard().position();
        int cycle = m.patrolQueueSize();
        for (int i = 0; i < cycle; i++) m.tickGuard();
        check(m.guard().position().equals(start), "guard patrol loops");
    }

    // One move then undo must return the player to the start.
    static void testUndo() {
        GameModel m = new GameModel();
        Position start = m.player();
        check(m.move(1, 0), "move down from start");
        check(!m.player().equals(start), "player moved");
        check(m.undo(), "undo works");
        check(m.player().equals(start), "player back at start");
    }

    // Walking down into the guard's start cell must end the game.
    static void testCaught() {
        GameModel m = new GameModel();
        for (int r = 1; r < 8; r++) check(m.move(1, 0), "walk down col 1");
        check(m.move(1, 0), "step into guard cell");
        check(m.state() == GameModel.State.CAUGHT, "caught by guard");
        check(m.undo(), "undo revives after caught");
        check(m.state() == GameModel.State.PLAYING, "playing again");
    }

    // Walk a real route: start -> key -> server, and win.
    // Guard never ticks here, so the route is safe.
    static void testFullWin() {
        GameModel m = new GameModel();
        Maze maze = m.maze();

        walkTo(m, maze.find(Maze.KEY));
        check(m.hasKey(), "key collected");

        // Go to the cell above the guard corridor, then cross it with the
        // guard ticking one step ahead: he sweeps right just in front of us.
        walkTo(m, new Position(8, 1));
        m.tickGuard();                 // guard steps right, opening his start cell
        check(m.move(1, 0), "drop into the guard corridor");
        for (int i = 0; i < 11; i++) {
            m.tickGuard();
            check(m.move(0, 1), "crossing guard corridor, step " + i);
        }
        // Final step onto the server: the win check comes before the caught
        // check, so reaching the server wins even if the guard is near.
        check(m.move(0, 1), "step onto the server");
        check(m.state() == GameModel.State.WON, "reached server and won");
    }

    // BFS over the maze (test helper only, not part of the game) and walk the path.
    static void walkTo(GameModel m, Position target) {
        Maze maze = m.maze();
        int rows = maze.rows(), cols = maze.cols();
        int[][] parentR = new int[rows][cols];
        int[][] parentC = new int[rows][cols];
        boolean[][] seen = new boolean[rows][cols];
        int[] qr = new int[rows * cols];
        int[] qc = new int[rows * cols];
        int head = 0, tail = 0;

        Position start = m.player();
        qr[tail] = start.row; qc[tail] = start.col; tail++;
        seen[start.row][start.col] = true;

        while (head < tail) {
            int r = qr[head], c = qc[head]; head++;
            if (r == target.row && c == target.col) break;
            int[][] dirs = {{1,0},{-1,0},{0,1},{0,-1}};
            for (int[] d : dirs) {
                int nr = r + d[0], nc = c + d[1];
                if (!seen[nr][nc] && !maze.isWall(nr, nc)) {
                    seen[nr][nc] = true;
                    parentR[nr][nc] = r; parentC[nr][nc] = c;
                    qr[tail] = nr; qc[tail] = nc; tail++;
                }
            }
        }
        check(seen[target.row][target.col], "path exists to " + target);

        // Rebuild the path from target back to start, then walk it forward.
        int[] pathR = new int[rows * cols];
        int[] pathC = new int[rows * cols];
        int len = 0, r = target.row, c = target.col;
        while (!(r == start.row && c == start.col)) {
            pathR[len] = r; pathC[len] = c; len++;
            int pr = parentR[r][c], pc = parentC[r][c];
            r = pr; c = pc;
        }
        for (int i = len - 1; i >= 0; i--) {
            m.move(pathR[i] - m.player().row, pathC[i] - m.player().col);
        }
        check(m.player().equals(target), "reached " + target);
    }

    static void check(boolean ok, String name) {
        if (!ok) {
            System.out.println("FAIL: " + name);
            System.exit(1);
        }
        System.out.println("ok: " + name);
    }
}
