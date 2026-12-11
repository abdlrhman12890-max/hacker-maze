// Hand-built singly linked list. No Java collections are used here.
// Used in the game for the move log and the collected keys.
public class MyLinkedList<T> {

    private static class Node<T> {
        T data;
        Node<T> next;

        Node(T data) {
            this.data = data;
        }
    }

    private Node<T> head;
    private Node<T> tail;
    private int size;

    // Add a new item at the end of the list.
    public void addLast(T item) {
        Node<T> node = new Node<>(item);
        if (tail == null) {        // empty list
            head = node;
            tail = node;
        } else {
            tail.next = node;
            tail = node;
        }
        size++;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    // Return up to max items as strings, newest first (for the monitor panel).
    public String[] snapshot(int max) {
        int count = Math.min(size, max);
        String[] out = new String[count];
        // Walk from the head, writing into the array from the end,
        // so the newest item lands at index 0.
        Node<T> cur = head;
        int i = size - 1;
        while (cur != null) {
            if (i < count) {
                out[i] = cur.data.toString();
            }
            i--;
            cur = cur.next;
        }
        return out;
    }
}
