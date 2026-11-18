public class Wayfinder {

    public static IntList shortestRoute(Campus campus, int from, int to) {
        int total = campus.spotCount();
        int[] parent = new int[total];
        boolean[] seen = new boolean[total];
        for (int i = 0; i < total; i++) {
            parent[i] = -1;
        }

        Lineup line = new Lineup(total);
        seen[from] = true;
        line.enqueue(from);

        while (!line.isEmpty()) {
            int current = line.dequeue();
            if (current == to) {
                break;
            }
            IntList next = campus.neighborsOf(current);
            for (int i = 0; i < next.size(); i++) {
                int neighbor = next.get(i);
                if (!seen[neighbor]) {
                    seen[neighbor] = true;
                    parent[neighbor] = current;
                    line.enqueue(neighbor);
                }
            }
        }

        if (!seen[to]) {
            return null;
        }

        IntList backwards = new IntList();
        for (int at = to; at != -1; at = parent[at]) {
            backwards.add(at);
        }
        return backwards.reversed();
    }
}
