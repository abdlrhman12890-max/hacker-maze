// Hand-built queue (FIFO) using linked nodes. No Java collections are used.
// Used in the game for the guard patrol: steps are dequeued and enqueued
// back, so the route loops forever.
public class MyQueue<T> {

    private static class Node<T> {
        T data;
        Node<T> next;

        Node(T data) {
            this.data = data;
        }
    }

    private Node<T> front;
    private Node<T> back;
    private int size;

    public void enqueue(T item) {
        Node<T> node = new Node<>(item);
        if (back == null) {        // empty queue
            front = node;
            back = node;
        } else {
            back.next = node;
            back = node;
        }
        size++;
    }

    // Remove and return the front item. Caller checks isEmpty() first.
    public T dequeue() {
        T data = front.data;
        front = front.next;
        if (front == null) {
            back = null;
        }
        size--;
        return data;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    // Return up to max items as strings, front first (for the monitor panel).
    public String[] snapshot(int max) {
        int count = Math.min(size, max);
        String[] out = new String[count];
        Node<T> cur = front;
        for (int i = 0; i < count; i++) {
            out[i] = cur.data.toString();
            cur = cur.next;
        }
        return out;
    }
}
