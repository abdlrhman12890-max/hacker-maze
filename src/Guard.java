// The security guard. His patrol route lives in a hand-built queue:
// every tick he dequeues the next step and enqueues it back at the end,
// so the same route repeats forever.
public class Guard {

    private final MyQueue<Position> route = new MyQueue<>();
    private Position current;

    // start: where he stands before the first tick.
    // patrol: the cells he walks through, in order.
    public Guard(Position start, Position[] patrol) {
        this.current = start;
        for (Position p : patrol) {
            route.enqueue(p);
        }
    }

    public Position position() {
        return current;
    }

    public int routeLength() {
        return route.size();
    }

    // Walk one step along the patrol route.
    public void step() {
        current = route.dequeue(); // take the next step from the front
        route.enqueue(current);    // put it back at the end for later
    }

    // Show the upcoming patrol steps (for the monitor panel).
    public String[] routeSnapshot(int max) {
        return route.snapshot(max);
    }
}
