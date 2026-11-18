public class Campus {
    private SpotList spots;
    private IntList[] links;

    public Campus() {
        spots = new SpotList();
        links = new IntList[4];
    }

    public int addSpot(String name) {
        int existing = spots.indexOfExact(name);
        if (existing != -1) {
            return existing;
        }
        int index = spots.size();
        spots.add(name.trim());
        if (index == links.length) {
            growLinks();
        }
        links[index] = new IntList();
        return index;
    }

    public void connect(int a, int b) {
        if (!links[a].contains(b)) {
            links[a].add(b);
        }
        if (!links[b].contains(a)) {
            links[b].add(a);
        }
    }

    public int spotCount() {
        return spots.size();
    }

    public String nameOf(int index) {
        return spots.get(index);
    }

    public IntList neighborsOf(int index) {
        return links[index];
    }

    public SpotList spotList() {
        return spots;
    }

    public void printGraph() {
        for (int i = 0; i < spots.size(); i++) {
            StringBuilder line = new StringBuilder();
            line.append(spots.get(i)).append(" -> ");
            IntList next = links[i];
            for (int j = 0; j < next.size(); j++) {
                if (j > 0) {
                    line.append(", ");
                }
                line.append(spots.get(next.get(j)));
            }
            System.out.println(line);
        }
    }

    private void growLinks() {
        IntList[] bigger = new IntList[links.length * 2];
        for (int i = 0; i < links.length; i++) {
            bigger[i] = links[i];
        }
        links = bigger;
    }
}
