// Hand-built stack (LIFO) using linked nodes. No Java collections are used.
// Used in the game for the Undo button: every move pushes the old position.
public class MyStack<T> {

    private static class Node<T> {
        T data;
        Node<T> next;

        Node(T data, Node<T> next) {
            this.data = data;
            this.next = next;
        }
    }

    private Node<T> top;
    private int size;

    public void push(T item) {
        top = new Node<>(item, top);
        size++;
    }

    // Remove and return the top item. Caller checks isEmpty() first.
    public T pop() {
        T data = top.data;
        top = top.next;
        size--;
        return data;
    }

    public T peek() {
        return top.data;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    // Return up to max items as strings, top first (for the monitor panel).
    public String[] snapshot(int max) {
        int count = Math.min(size, max);
        String[] out = new String[count];
        Node<T> cur = top;
        for (int i = 0; i < count; i++) {
            out[i] = cur.data.toString();
            cur = cur.next;
        }
        return out;
    }
}
