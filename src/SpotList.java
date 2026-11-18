public class SpotList {
    private String[] items;
    private int count;

    public SpotList() {
        items = new String[4];
        count = 0;
    }

    public void add(String name) {
        if (count == items.length) {
            grow();
        }
        items[count] = name;
        count++;
    }

    public String get(int index) {
        return items[index];
    }

    public int size() {
        return count;
    }

    public int indexOfExact(String name) {
        String wanted = name.trim();
        for (int i = 0; i < count; i++) {
            if (items[i].equalsIgnoreCase(wanted)) {
                return i;
            }
        }
        return -1;
    }

    public int find(String text) {
        int exact = indexOfExact(text);
        if (exact != -1) {
            return exact;
        }
        String part = text.trim().toLowerCase();
        if (part.isEmpty()) {
            return -1;
        }
        for (int i = 0; i < count; i++) {
            if (items[i].toLowerCase().contains(part)) {
                return i;
            }
        }
        return -1;
    }

    public SpotList sortedCopy() {
        SpotList copy = new SpotList();
        for (int i = 0; i < count; i++) {
            copy.add(items[i]);
        }
        for (int i = 1; i < copy.count; i++) {
            String key = copy.items[i];
            int j = i - 1;
            while (j >= 0 && copy.items[j].compareToIgnoreCase(key) > 0) {
                copy.items[j + 1] = copy.items[j];
                j--;
            }
            copy.items[j + 1] = key;
        }
        return copy;
    }

    private void grow() {
        String[] bigger = new String[items.length * 2];
        for (int i = 0; i < count; i++) {
            bigger[i] = items[i];
        }
        items = bigger;
    }
}
