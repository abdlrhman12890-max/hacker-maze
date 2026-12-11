// The game rules, with no JavaFX code, so the logic can be tested headless.
// This is where the four hand-built data structures come together:
//   - 2D array    -> the maze grid (Maze class)
//   - MyStack     -> undo history of player positions
//   - MyQueue     -> the guard patrol route
//   - MyLinkedList-> the move log and the collected keys
public class GameModel {

    public enum State { PLAYING, WON, CAUGHT }

    private final Maze maze = new Maze();
    private Position player;
    private final Guard guard;

    private final MyStack<Position> undoStack = new MyStack<>();
    private final MyLinkedList<String> moveLog = new MyLinkedList<>();
    private final MyLinkedList<String> keys = new MyLinkedList<>();

    private State state = State.PLAYING;

    public GameModel() {
        player = maze.find(Maze.START);

        // The guard walks along the bottom corridor: right to the server,
        // then all the way back, forever.
        Position[] patrol = new Position[24];
        int i = 0;
        for (int c = 2; c <= 13; c++) patrol[i++] = new Position(9, c);
        for (int c = 12; c >= 1; c--) patrol[i++] = new Position(9, c);
        guard = new Guard(new Position(9, 1), patrol);

        log("Game started at " + player);
    }

    public Maze maze()      { return maze; }
    public Position player(){ return player; }
    public Guard guard()    { return guard; }
    public State state()    { return state; }
    public boolean hasKey() { return !keys.isEmpty(); }

    // Try to move the player one cell. Returns true if the player moved.
    public boolean move(int dRow, int dCol) {
        if (state != State.PLAYING) return false;

        Position target = new Position(player.row + dRow, player.col + dCol);
        if (maze.isWall(target.row, target.col)) return false;

        if (maze.get(target.row, target.col) == Maze.SERVER && !hasKey()) {
            log("Server is locked, find the key first");
            return false;
        }

        undoStack.push(player);          // remember where we were, for Undo
        player = target;
        log("Moved to " + player);

        if (maze.get(player.row, player.col) == Maze.KEY) {
            keys.addLast("Server key");
            maze.clearKey(player.row, player.col);
            log("Picked up the server key");
        }

        if (maze.get(player.row, player.col) == Maze.SERVER) {
            state = State.WON;
            log("Reached the server, you win");
        } else if (player.equals(guard.position())) {
            state = State.CAUGHT;
            log("Walked into the guard, caught");
        }
        return true;
    }

    // One guard patrol tick.
    public void tickGuard() {
        if (state != State.PLAYING) return;
        guard.step();
        if (guard.position().equals(player)) {
            state = State.CAUGHT;
            log("The guard caught you at " + player);
        }
    }

    // Step back to the previous position. Also revives you after getting caught.
    public boolean undo() {
        if (state == State.WON || undoStack.isEmpty()) return false;
        player = undoStack.pop();
        state = State.PLAYING;
        log("Undo, back to " + player);
        return true;
    }

    private void log(String entry) {
        moveLog.addLast(entry);
    }

    // Snapshots for the monitor panel.
    public String[] undoStackSnapshot(int max)  { return undoStack.snapshot(max); }
    public String[] patrolQueueSnapshot(int max){ return guard.routeSnapshot(max); }
    public String[] moveLogSnapshot(int max)    { return moveLog.snapshot(max); }
    public int undoStackSize()                  { return undoStack.size(); }
    public int moveLogSize()                    { return moveLog.size(); }
    public int patrolQueueSize()                { return guard.routeLength(); }
}
