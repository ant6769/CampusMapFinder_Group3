import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;


public class Main {
    public static void main(String[] args) {
        new Menu().run();
    }
}


class Menu {
    private static final String[] DEFAULT_PATHS = {
            "data/dlsu_map.txt",
            "../data/dlsu_map.txt",
            "CampusMapFinder_Group3/data/dlsu_map.txt"
    };

    private CampusGraph graph;
    private final Scanner sc = new Scanner(System.in);

    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = getChoice();
            switch (choice) {
                case 1:
                    loadFile();
                    break;
                case 2:
                    if (isLoaded()) {
                        printPlaces();
                    }
                    break;
                case 3:
                    if (isLoaded()) {
                        findPath();
                    }
                    break;
                case 4:
                    running = false;
                    System.out.println("Program Closing...");
                    break;
                default:
                    System.out.println("Error: please choose 1 to 4.");
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("DLSU Manila Campus Map Finder");
        System.out.println("1. Load the map file");
        System.out.println("2. Show all places in alphabetical order");
        System.out.println("3. Find a path between 2 places");
        System.out.println("4. Quit");
        System.out.print("Choice: ");
    }

    private int getChoice() {
        String line = sc.nextLine().trim();
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private boolean isLoaded() {
        if (graph == null) {
            System.out.println("Error: load the map file first (choice 1).");
            return false;
        }
        return true;
    }

    private String getDefaultPath() {
        for (int i = 0; i < DEFAULT_PATHS.length; i++) {
            if (new File(DEFAULT_PATHS[i]).exists()) {
                return DEFAULT_PATHS[i];
            }
        }
        return DEFAULT_PATHS[0];
    }

    private void loadFile() {
        String defaultFile = getDefaultPath();
        System.out.print("Map file: press enter again for " + defaultFile + ": ");
        String path = sc.nextLine().trim();
        if (path.isEmpty()) {
            path = defaultFile;
        }
        try {
            graph = FileLoader.load(path);
        } catch (IOException e) {
            System.out.println("Error: could not load the map. " + e.getMessage());
            return;
        }
        int roads = 0;
        for (int i = 0; i < graph.placeCount(); i++) {
            roads += graph.getNeighbors(i).size();
        }
        System.out.println("Loaded file: " + new File(path).getAbsolutePath());
        System.out.println("Map loaded: " + graph.placeCount() + " places, "
                + (roads / 2) + " roads.");
        MapPrinter.display(graph);
    }

    private void printPlaces() {
        PlaceList sorted = graph.placeList().copySorted();
        int[] numbers = MapPrinter.getNumbers(graph);
        System.out.println();
        for (int i = 0; i < sorted.size(); i++) {
            int number = numbers[graph.findIndex(sorted.get(i))];
            System.out.println(String.format("%2d. %s", number, sorted.get(i)));
        }
    }

    private int askPlace(String prompt) {
        System.out.print(prompt);
        String line = sc.nextLine().trim();
        if (line.isEmpty()) {
            System.out.println("Error: blank input.");
            return -1;
        }

        int[] numbers = MapPrinter.getNumbers(graph);
        try {
            int number = Integer.parseInt(line);
            for (int i = 0; i < numbers.length; i++) {
                if (numbers[i] == number) {
                    return i;
                }
            }
            System.out.println("Error: pick a number shown on the map.");
            return -1;
        } catch (NumberFormatException e) {
        }

        PlaceList sorted = graph.placeList().copySorted();

        int pos = sorted.binarySearch(line);
        if (pos != -1) {
            return graph.findIndex(sorted.get(pos));
        }

        int index = graph.placeList().find(line);
        if (index == -1) {
            System.out.println("Error: no place exists \"" + line + "\".");
        }
        return index;
    }

    private void findPath() {
        printPlaces();
        System.out.println();
        int start = askPlace("Where are you coming from?: ");
        if (start == -1) {
            return;
        }
        int end = askPlace("What is your destination?: ");
        if (end == -1) {
            return;
        }
        if (start == end) {
            System.out.println("Error: start and destination cannot be the same.");
            return;
        }
        IntList result = PathFinder.dijkstra(graph, start, end);
        if (result == null) {
            System.out.println("No route exists.");
            return;
        }
        int total = 0;
        System.out.println();
        System.out.println("Route - " + (result.size() - 1) + " paths:");
        for (int i = 0; i < result.size(); i++) {
            if (i == 0) {
                System.out.println("  " + graph.getName(result.get(i)));
            } else {
                int leg = graph.getDistance(result.get(i - 1), result.get(i));
                total += leg;
                System.out.println("--- " + graph.getName(result.get(i))
                        + " (" + leg + "m)");
            }
        }
        System.out.println("Total distance: " + total + "m");
    }
}


class FileLoader {

    public static CampusGraph load(String path) throws IOException {
        CampusGraph graph = new CampusGraph();
        int lineNo = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNo++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] cols = line.split("\\|");
                if (cols.length != 3 || cols[0].trim().isEmpty()
                        || cols[1].trim().isEmpty()
                        || cols[2].trim().isEmpty()) {
                    throw new IOException("Line " + lineNo
                            + " must look like: Place A|Place B|meters");
                }
                int a = graph.addPlace(cols[0]);
                int b = graph.addPlace(cols[1]);
                int dist;
                try {
                    dist = Integer.parseInt(cols[2].trim());
                } catch (NumberFormatException e) {
                    throw new IOException("Line " + lineNo
                            + ": distance must be a whole number of meters");
                }
                if (dist <= 0) {
                    throw new IOException("Line " + lineNo
                            + ": distance must be greater than 0");
                }
                graph.addEdge(a, b, dist);
            }
        }
        if (graph.placeCount() == 0) {
            throw new IOException("The map file has no places in it.");
        }
        return graph;
    }
}


class CampusGraph {
    private PlaceList places;
    private IntList[] adj;
    private IntList[] lens;
    private PlaceHash hashTable = new PlaceHash();

    public CampusGraph() {
        places = new PlaceList();
        adj = new IntList[4];
        lens = new IntList[4];
    }

    public int addPlace(String name) {
        int existing = hashTable.get(name);
        if (existing != -1) {
            return existing;
        }
        int index = places.size();
        places.add(name.trim());
        hashTable.put(name, index);
        if (index == adj.length) {
            resize();
        }
        adj[index] = new IntList();
        lens[index] = new IntList();
        return index;
    }

    public void addEdge(int a, int b, int len) {
        if (!adj[a].contains(b)) {
            adj[a].add(b);
            lens[a].add(len);
        }
        if (!adj[b].contains(a)) {
            adj[b].add(a);
            lens[b].add(len);
        }
    }

    public int findIndex(String name) {
        return hashTable.get(name);
    }

    public int getWeight(int index, int position) {
        return lens[index].get(position);
    }

    public int getDistance(int a, int b) {
        IntList next = adj[a];
        for (int i = 0; i < next.size(); i++) {
            if (next.get(i) == b) {
                return lens[a].get(i);
            }
        }
        return -1;
    }

    public int placeCount() {
        return places.size();
    }

    public String getName(int index) {
        return places.get(index);
    }

    public IntList getNeighbors(int index) {
        return adj[index];
    }

    public PlaceList placeList() {
        return places;
    }

    public void printGraph() {
        for (int i = 0; i < places.size(); i++) {
            StringBuilder line = new StringBuilder();
            line.append(places.get(i)).append(" -> ");
            IntList next = adj[i];
            for (int j = 0; j < next.size(); j++) {
                if (j > 0) {
                    line.append(", ");
                }
                line.append(places.get(next.get(j)))
                        .append(" (").append(lens[i].get(j)).append("m)");
            }
            System.out.println(line);
        }
    }

    private void resize() {
        IntList[] bigger = new IntList[adj.length * 2];
        for (int i = 0; i < adj.length; i++) {
            bigger[i] = adj[i];
        }
        adj = bigger;
        IntList[] biggerW = new IntList[lens.length * 2];
        for (int i = 0; i < lens.length; i++) {
            biggerW[i] = lens[i];
        }
        lens = biggerW;
    }
}


class PathFinder {

    public static IntList dijkstra(CampusGraph graph, int src, int dest) {
        int n = graph.placeCount();
        int[] dist = new int[n];
        int[] prev = new int[n];
        boolean[] visited = new boolean[n];
        for (int i = 0; i < n; i++) {
            dist[i] = Integer.MAX_VALUE;
            prev[i] = -1;
        }
        dist[src] = 0;

        for (int step = 0; step < n; step++) {
            int curr = -1;
            for (int i = 0; i < n; i++) {
                if (!visited[i] && dist[i] != Integer.MAX_VALUE
                        && (curr == -1 || dist[i] < dist[curr])) {
                    curr = i;
                }
            }
            if (curr == -1 || curr == dest) {
                break;
            }
            visited[curr] = true;
            IntList next = graph.getNeighbors(curr);
            for (int j = 0; j < next.size(); j++) {
                int v = next.get(j);
                int alt = dist[curr] + graph.getWeight(curr, j);
                if (alt < dist[v]) {
                    dist[v] = alt;
                    prev[v] = curr;
                }
            }
        }

        if (dist[dest] == Integer.MAX_VALUE) {
            return null;
        }

        IntList rev = new IntList();
        for (int at = dest; at != -1; at = prev[at]) {
            rev.add(at);
        }
        return rev.flip();
    }
}


class PlaceList {
    private String[] names;
    private int len;

    public PlaceList() {
        names = new String[4];
        len = 0;
    }

    public void add(String name) {
        if (len == names.length) {
            expand();
        }
        names[len] = name;
        len++;
    }

    public String get(int index) {
        return names[index];
    }

    public int size() {
        return len;
    }

    public int exactIndex(String name) {
        String wanted = name.trim();
        for (int i = 0; i < len; i++) {
            if (names[i].equalsIgnoreCase(wanted)) {
                return i;
            }
        }
        return -1;
    }

    public int binarySearch(String name) {
        String wanted = name.trim();
        int lo = 0;
        int hi = len - 1;
        while (lo <= hi) {
            int mid = (lo + hi) / 2;
            int c = names[mid].compareToIgnoreCase(wanted);
            if (c == 0) {
                return mid;
            }
            if (c < 0) {
                lo = mid + 1;
            } else {
                hi = mid - 1;
            }
        }
        return -1;
    }

    public int find(String text) {
        int exact = exactIndex(text);
        if (exact != -1) {
            return exact;
        }
        String part = text.trim().toLowerCase();
        if (part.isEmpty()) {
            return -1;
        }
        for (int i = 0; i < len; i++) {
            if (names[i].toLowerCase().contains(part)) {
                return i;
            }
        }
        return -1;
    }

    public PlaceList copySorted() {
        PlaceList copy = new PlaceList();
        for (int i = 0; i < len; i++) {
            copy.add(names[i]);
        }
        for (int i = 1; i < copy.len; i++) {
            String key = copy.names[i];
            int j = i - 1;
            while (j >= 0 && copy.names[j].compareToIgnoreCase(key) > 0) {
                copy.names[j + 1] = copy.names[j];
                j--;
            }
            copy.names[j + 1] = key;
        }
        return copy;
    }

    private void expand() {
        String[] bigger = new String[names.length * 2];
        for (int i = 0; i < len; i++) {
            bigger[i] = names[i];
        }
        names = bigger;
    }
}


class IntList {
    private int[] arr;
    private int len;

    public IntList() {
        arr = new int[4];
        len = 0;
    }

    public void add(int value) {
        if (len == arr.length) {
            expand();
        }
        arr[len] = value;
        len++;
    }

    public int get(int index) {
        return arr[index];
    }

    public int size() {
        return len;
    }

    public boolean contains(int value) {
        for (int i = 0; i < len; i++) {
            if (arr[i] == value) {
                return true;
            }
        }
        return false;
    }

    public IntList flip() {
        IntList flipped = new IntList();
        for (int i = len - 1; i >= 0; i--) {
            flipped.add(arr[i]);
        }
        return flipped;
    }

    private void expand() {
        int[] bigger = new int[arr.length * 2];
        for (int i = 0; i < len; i++) {
            bigger[i] = arr[i];
        }
        arr = bigger;
    }
}


class IntQueue {
    private int[] buf;
    private int head;
    private int cnt;

    public IntQueue(int capacity) {
        buf = new int[Math.max(capacity, 1)];
        head = 0;
        cnt = 0;
    }

    public void enqueue(int value) {
        if (cnt == buf.length) {
            expand();
        }
        int tail = (head + cnt) % buf.length;
        buf[tail] = value;
        cnt++;
    }

    public int dequeue() {
        int value = buf[head];
        head = (head + 1) % buf.length;
        cnt--;
        return value;
    }

    public boolean isEmpty() {
        return cnt == 0;
    }

    private void expand() {
        int[] bigger = new int[buf.length * 2];
        for (int i = 0; i < cnt; i++) {
            bigger[i] = buf[(head + i) % buf.length];
        }
        buf = bigger;
        head = 0;
    }
}


class PriorityHeap {
    private final long[] heap;
    private int size;

    public PriorityHeap(int capacity) {
        heap = new long[capacity];
        size = 0;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void add(long value) {
        int i = size++;
        heap[i] = value;
        while (i > 0 && heap[(i - 1) / 2] > heap[i]) {
            long t = heap[i];
            heap[i] = heap[(i - 1) / 2];
            heap[(i - 1) / 2] = t;
            i = (i - 1) / 2;
        }
    }

    public long poll() {
        long top = heap[0];
        size--;
        heap[0] = heap[size];
        int i = 0;
        while (true) {
            int l = 2 * i + 1;
            int r = l + 1;
            int m = i;
            if (l < size && heap[l] < heap[m]) {
                m = l;
            }
            if (r < size && heap[r] < heap[m]) {
                m = r;
            }
            if (m == i) {
                break;
            }
            long t = heap[i];
            heap[i] = heap[m];
            heap[m] = t;
            i = m;
        }
        return top;
    }
}


class PlaceHash {
    private String[] keys = new String[32];
    private int[] values = new int[32];
    private int filled = 0;

    private int hashOf(String key) {
        int h = 0;
        for (int i = 0; i < key.length(); i++) {
            h = h * 31 + Character.toLowerCase(key.charAt(i));
        }
        return (h & 0x7fffffff) % keys.length;
    }

    public void put(String name, int value) {
        if (filled * 2 >= keys.length) {
            rehash();
        }
        String key = name.trim();
        int i = hashOf(key);
        while (keys[i] != null && !keys[i].equalsIgnoreCase(key)) {
            i = (i + 1) % keys.length;
        }
        if (keys[i] == null) {
            filled++;
        }
        keys[i] = key;
        values[i] = value;
    }

    public int get(String name) {
        String key = name.trim();
        int i = hashOf(key);
        while (keys[i] != null) {
            if (keys[i].equalsIgnoreCase(key)) {
                return values[i];
            }
            i = (i + 1) % keys.length;
        }
        return -1;
    }

    private void rehash() {
        String[] oldKeys = keys;
        int[] oldValues = values;
        keys = new String[oldKeys.length * 2];
        values = new int[oldKeys.length * 2];
        filled = 0;
        for (int i = 0; i < oldKeys.length; i++) {
            if (oldKeys[i] != null) {
                put(oldKeys[i], oldValues[i]);
            }
        }
    }
}

class MapPrinter {
    private static final int WIDTH = 126;
    private static final int HEIGHT = 35;
    private static final int BOX_W = 13;
    private static final int BOX_H = 4;
    private static final int[][] COORDS = {
            {19, 25}, {0, 25}, {0, 14}, {19, 14}, {36, 0}, {55, 0}, {46, 7}, {74, 7},
            {55, 14}, {38, 18}, {55, 25}, {74, 14}, {93, 7}, {112, 7}, {93, 18}, {112, 18}
    };
    private static final String[] KEYWORDS = {
            "la salle", "john", "connon", "yuchengco", "faculty", "william", "joseph", "mutien",
            "bloemen", "henry sy", "velasco", "miguel", "science", "razon", "gokongwei", "gonzalez"
    };
    private static final String[] SHORT_NAMES = {
            "La Salle", "Br. John", "Connon", "Yuchengco", "Faculty", "Br. William", "St. Joseph",
            "Mutien", "Bloemen", "Henry Sy", "Velasco", "St. Miguel", "STRC", "Razon",
            "Gokongwei", "Andrew"
    };
    private static final String CHARS = " │─└││┌├─┘─┴┐┤┬┼";
    private static final int[] DX = {0, 1, 0, -1};
    private static final int[] DY = {-1, 0, 1, 0};
    private static final int[] OFFSETS = {0, -3, 3, -4, 4};

    public static void display(CampusGraph graph) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        int n = graph.placeCount();
        int[] slot = getSlots(graph);
        int[] num = getNumbers(graph);
        int[] x = new int[n];
        int[] y = new int[n];
        for (int i = 0; i < n; i++) {
            if (slot[i] <= KEYWORDS.length) {
                x[i] = COORDS[slot[i] - 1][0];
                y[i] = COORDS[slot[i] - 1][1];
            } else {
                x[i] = ((slot[i] - KEYWORDS.length - 1) % 8) * 15;
                y[i] = HEIGHT - BOX_H;
            }
        }

        boolean[][] taken = new boolean[HEIGHT][WIDTH];
        for (int i = 0; i < n; i++) {
            for (int r = 0; r < BOX_H; r++) {
                for (int c = 0; c < BOX_W; c++) {
                    if (y[i] + r < HEIGHT && x[i] + c < WIDTH) {
                        taken[y[i] + r][x[i] + c] = true;
                    }
                }
            }
        }

        int[][] lines = new int[HEIGHT][WIDTH];
        char[][] canvas = new char[HEIGHT][WIDTH];
        int[][] used = new int[n][4];
        int[][][] edges = new int[n][n][];

        for (int i = 0; i < n; i++) {
            IntList next = graph.getNeighbors(i);
            for (int j = 0; j < next.size(); j++) {
                int nb = next.get(j);
                if (nb > i) {
                    int[] p = routeEdge(i, nb, x, y, used, taken);
                    edges[i][nb] = p;
                    if (p != null) {
                        drawLine(lines, p);
                    }
                }
            }
        }

        for (int i = 0; i < n; i++) {
            String name = slot[i] <= KEYWORDS.length ? SHORT_NAMES[slot[i] - 1] : graph.getName(i);
            drawBox(canvas, x[i], y[i], num[i], name);
        }

        for (int i = 0; i < n; i++) {
            IntList next = graph.getNeighbors(i);
            for (int j = 0; j < next.size(); j++) {
                int nb = next.get(j);
                if (nb > i && edges[i][nb] != null) {
                    String w = String.valueOf(graph.getWeight(i, j));
                    putWeight(canvas, taken, edges[i][nb], w);
                }
            }
        }

        out.println();
        out.println("Note: numbers in display are in meters");
        String[] rows = new String[HEIGHT];
        int last = -1;
        for (int r = 0; r < HEIGHT; r++) {
            StringBuilder row = new StringBuilder();
            for (int c = 0; c < WIDTH; c++) {
                if (canvas[r][c] != 0) {
                    row.append(canvas[r][c]);
                } else {
                    row.append(CHARS.charAt(lines[r][c]));
                }
            }
            int end = row.length();
            while (end > 0 && row.charAt(end - 1) == ' ') {
                end--;
            }
            rows[r] = row.substring(0, end);
            if (end > 0) {
                last = r;
            }
        }
        for (int r = 0; r <= last; r++) {
            out.println(rows[r]);
        }

        String[] byNum = new String[n + KEYWORDS.length + 2];
        for (int i = 0; i < n; i++) {
            byNum[num[i]] = graph.getName(i);
        }
        out.println();
        int shown = 0;
        for (int k = 1; k < byNum.length; k++) {
            if (byNum[k] != null) {
                String cell = String.format("%2d  %-52s", k, byNum[k]);
                if (shown % 2 == 0) {
                    out.print(cell);
                } else {
                    out.println(cell);
                }
                shown++;
            }
        }
        if (shown % 2 == 1) {
            out.println();
        }
    }

    public static int[] getNumbers(CampusGraph graph) {
        int n = graph.placeCount();
        int[] rank = new int[n];
        for (int i = 0; i < n; i++) {
            rank[i] = 1;
            for (int j = 0; j < n; j++) {
                int c = graph.getName(j).compareToIgnoreCase(graph.getName(i));
                if (c < 0 || (c == 0 && j < i)) {
                    rank[i]++;
                }
            }
        }
        return rank;
    }

    private static int[] getSlots(CampusGraph graph) {
        int n = graph.placeCount();
        int[] num = new int[n];
        boolean[] used = new boolean[KEYWORDS.length];
        for (int i = 0; i < n; i++) {
            String name = graph.getName(i).toLowerCase();
            for (int k = 0; k < KEYWORDS.length; k++) {
                if (!used[k] && name.contains(KEYWORDS[k])) {
                    used[k] = true;
                    num[i] = k + 1;
                    break;
                }
            }
        }
        int extra = 0;
        for (int i = 0; i < n; i++) {
            if (num[i] == 0) {
                num[i] = KEYWORDS.length + 1 + extra;
                extra++;
            }
        }
        return num;
    }

    private static int limit(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private static int[] routeEdge(int a, int b, int[] x, int[] y, int[][] used,
                                   boolean[][] taken) {
        int ax = x[a];
        int ay = y[a];
        int bx = x[b];
        int by = y[b];
        int cl = Math.max(ax, bx) + 1;
        int ch = Math.min(ax, bx) + BOX_W - 2;
        boolean xOverlap = cl <= ch;
        boolean yOverlap = Math.max(ay, by) <= Math.min(ay, by) + BOX_H - 1;
        boolean vertical;
        if (xOverlap && !yOverlap) {
            vertical = true;
        } else if (yOverlap && !xOverlap) {
            vertical = false;
        } else {
            vertical = Math.abs(ax - bx) < Math.abs(ay - by) * 2;
        }

        int sa;
        int sb;
        int pax;
        int pay;
        int pbx;
        int pby;
        if (vertical) {
            sa = by > ay ? 2 : 0;
            sb = (sa + 2) % 4;
            int ka = used[a][sa];
            int kb = used[b][sb];
            int ca;
            int cb;
            if (xOverlap) {
                int c = (cl + ch) / 2 + OFFSETS[Math.max(ka, kb) % OFFSETS.length];
                c = limit(c, cl, ch);
                ca = c;
                cb = c;
            } else {
                ca = limit(ax + BOX_W / 2 + OFFSETS[ka % OFFSETS.length], ax + 1, ax + BOX_W - 2);
                cb = limit(bx + BOX_W / 2 + OFFSETS[kb % OFFSETS.length], bx + 1, bx + BOX_W - 2);
            }
            pax = ca;
            pay = sa == 2 ? ay + BOX_H : ay - 1;
            pbx = cb;
            pby = sb == 2 ? by + BOX_H : by - 1;
        } else {
            sa = bx > ax ? 1 : 3;
            sb = (sa + 2) % 4;
            pay = ay + 1 + used[a][sa] % 2;
            pby = by + 1 + used[b][sb] % 2;
            pax = sa == 1 ? ax + BOX_W : ax - 1;
            pbx = sb == 1 ? bx + BOX_W : bx - 1;
        }
        used[a][sa]++;
        used[b][sb]++;

        if (pax < 0 || pax >= WIDTH || pay < 0 || pay >= HEIGHT
                || pbx < 0 || pbx >= WIDTH || pby < 0 || pby >= HEIGHT) {
            return null;
        }
        int[] mid = searchPath(taken, pax, pay, sa, pbx, pby, (sb + 2) % 4);
        if (mid == null) {
            return null;
        }
        int[] full = new int[mid.length + 2];
        full[0] = (pay - DY[sa]) * WIDTH + (pax - DX[sa]);
        for (int i = 0; i < mid.length; i++) {
            full[i + 1] = mid[i];
        }
        full[full.length - 1] = (pby - DY[sb]) * WIDTH + (pbx - DX[sb]);
        return full;
    }

    private static int[] searchPath(boolean[][] taken, int sx, int sy, int sd,
                                    int tx, int ty, int td) {
        int total = WIDTH * HEIGHT * 4;
        int[] dist = new int[total];
        int[] prev = new int[total];
        for (int i = 0; i < total; i++) {
            dist[i] = Integer.MAX_VALUE;
            prev[i] = -1;
        }
        PriorityHeap heap = new PriorityHeap(total * 4);
        int start = (sy * WIDTH + sx) * 4 + sd;
        dist[start] = 0;
        heap.add(start);
        int goal = -1;
        while (!heap.isEmpty()) {
            long top = heap.poll();
            int cost = (int) (top >> 32);
            int s = (int) (top & 0xffffffffL);
            if (cost > dist[s]) {
                continue;
            }
            int d = s % 4;
            int cell = s / 4;
            int cx = cell % WIDTH;
            int cy = cell / WIDTH;
            if (cx == tx && cy == ty && d == td) {
                goal = s;
                break;
            }
            for (int nd = 0; nd < 4; nd++) {
                if (nd == (d + 2) % 4) {
                    continue;
                }
                int nx = cx + DX[nd];
                int ny = cy + DY[nd];
                if (nx < 0 || ny < 0 || nx >= WIDTH || ny >= HEIGHT || taken[ny][nx]) {
                    continue;
                }
                int ns = (ny * WIDTH + nx) * 4 + nd;
                int nc = cost + 1 + (nd != d ? 4 : 0);
                if (nc < dist[ns]) {
                    dist[ns] = nc;
                    prev[ns] = s;
                    heap.add(((long) nc << 32) | ns);
                }
            }
        }
        if (goal == -1) {
            return null;
        }
        int count = 0;
        for (int s = goal; s != -1; s = prev[s]) {
            count++;
        }
        int[] cells = new int[count];
        int k = count;
        for (int s = goal; s != -1; s = prev[s]) {
            k--;
            cells[k] = s / 4;
        }
        return cells;
    }

    private static int dirOf(int a, int b) {
        int dx = b % WIDTH - a % WIDTH;
        int dy = b / WIDTH - a / WIDTH;
        if (dy < 0) {
            return 0;
        }
        if (dx > 0) {
            return 1;
        }
        if (dy > 0) {
            return 2;
        }
        return 3;
    }

    private static void drawLine(int[][] grid, int[] p) {
        for (int k = 0; k + 1 < p.length; k++) {
            int d = dirOf(p[k], p[k + 1]);
            grid[p[k] / WIDTH][p[k] % WIDTH] |= 1 << d;
            grid[p[k + 1] / WIDTH][p[k + 1] % WIDTH] |= 1 << ((d + 2) % 4);
        }
    }

    private static void putWeight(char[][] canvas, boolean[][] taken, int[] p, String s) {
        int best = -1;
        int mid = p[p.length / 2];
        int runStart = 0;
        int curDir = dirOf(p[0], p[1]);
        for (int k = 2; k <= p.length; k++) {
            int nd = k < p.length ? dirOf(p[k - 1], p[k]) : -1;
            if (nd != curDir) {
                int len = k - 1 - runStart;
                if (len > best) {
                    best = len;
                    mid = p[(runStart + k - 1) / 2];
                }
                runStart = k - 1;
                curDir = nd;
            }
        }
        int mx = mid % WIDTH;
        int my = mid / WIDTH;
        int src = mx - s.length() / 2;
        for (int i = 0; i < s.length(); i++) {
            int c = src + i;
            if (c >= 0 && c < WIDTH && !taken[my][c]) {
                canvas[my][c] = s.charAt(i);
            }
        }
    }

    private static String padCenter(String s, int width) {
        if (s.length() > width) {
            s = s.substring(0, width);
        }
        int left = (width - s.length()) / 2;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < left; i++) {
            sb.append(' ');
        }
        sb.append(s);
        while (sb.length() < width) {
            sb.append(' ');
        }
        return sb.toString();
    }

    private static void drawBox(char[][] canvas, int x, int y, int number, String name) {
        char tl = '┌';
        char tr = '┐';
        char bl = '└';
        char br = '┘';
        char h = '─';
        char v = '│';
        int inner = BOX_W - 2;
        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < inner; i++) {
            bar.append(h);
        }
        setText(canvas, x, y, tl + bar.toString() + tr);
        setText(canvas, x, y + 1, v + padCenter(String.valueOf(number), inner) + v);
        setText(canvas, x, y + 2, v + padCenter(name, inner) + v);
        setText(canvas, x, y + 3, bl + bar.toString() + br);
    }

    private static void setText(char[][] grid, int x, int y, String s) {
        if (y < 0 || y >= HEIGHT) {
            return;
        }
        for (int i = 0; i < s.length(); i++) {
            int c = x + i;
            if (c >= 0 && c < WIDTH) {
                grid[y][c] = s.charAt(i);
            }
        }
    }
}