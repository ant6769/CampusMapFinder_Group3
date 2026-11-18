public class IntList {
    private int[] items;
    private int count;

    public IntList() {
        items = new int[4];
        count = 0;
    }

    public void add(int value) {
        if (count == items.length) {
            grow();
        }
        items[count] = value;
        count++;
    }

    public int get(int index) {
        return items[index];
    }

    public int size() {
        return count;
    }

    public boolean contains(int value) {
        for (int i = 0; i < count; i++) {
            if (items[i] == value) {
                return true;
            }
        }
        return false;
    }

    public IntList reversed() {
        IntList flipped = new IntList();
        for (int i = count - 1; i >= 0; i--) {
            flipped.add(items[i]);
        }
        return flipped;
    }

    private void grow() {
        int[] bigger = new int[items.length * 2];
        for (int i = 0; i < count; i++) {
            bigger[i] = items[i];
        }
        items = bigger;
    }
}
