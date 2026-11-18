public class Lineup {
    private int[] slots;
    private int head;
    private int size;

    public Lineup(int capacity) {
        slots = new int[Math.max(capacity, 1)];
        head = 0;
        size = 0;
    }

    public void enqueue(int value) {
        if (size == slots.length) {
            grow();
        }
        int tail = (head + size) % slots.length;
        slots[tail] = value;
        size++;
    }

    public int dequeue() {
        int value = slots[head];
        head = (head + 1) % slots.length;
        size--;
        return value;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    private void grow() {
        int[] bigger = new int[slots.length * 2];
        for (int i = 0; i < size; i++) {
            bigger[i] = slots[(head + i) % slots.length];
        }
        slots = bigger;
        head = 0;
    }
}