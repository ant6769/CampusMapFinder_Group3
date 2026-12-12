import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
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
        printConnections();
    }

    private void printConnections() {
        PlaceList sorted = graph.placeList().copySorted();
        System.out.println();
        System.out.println("Direct connections:");
        for (int i = 0; i < sorted.size(); i++) {
            int id = graph.findIndex(sorted.get(i));
            System.out.println();
            System.out.println(sorted.get(i));
            IntList next = graph.getNeighbors(id);
            for (int j = 0; j < next.size(); j++) {
                System.out.println("   " + graph.getName(next.get(j))
                        + " (" + graph.getWeight(id, j) + "m)");
            }
        }
    }

    private void printPlaces() {
        PlaceList sorted = graph.placeList().copySorted();
        int[] numbers = graph.getNumbers();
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

        int[] numbers = graph.getNumbers();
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
        IntList bfsPath = PathFinder.bfs(graph, start, end);
        IntList dijkstraPath = PathFinder.dijkstra(graph, start, end);
        if (bfsPath == null || dijkstraPath == null) {
            System.out.println("No route exists.");
            return;
        }
        System.out.println();
        System.out.println("BFS (fewest paths):");
        printRoute(bfsPath);
        System.out.println();
        System.out.println("Dijkstra (shortest distance):");
        printRoute(dijkstraPath);
    }

    private void printRoute(IntList result) {
        int total = 0;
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

    public int[] getNumbers() {
        int n = places.size();
        int[] rank = new int[n];
        for (int i = 0; i < n; i++) {
            rank[i] = 1;
            for (int j = 0; j < n; j++) {
                int c = places.get(j).compareToIgnoreCase(places.get(i));
                if (c < 0 || (c == 0 && j < i)) {
                    rank[i]++;
                }
            }
        }
        return rank;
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

    public static IntList bfs(CampusGraph graph, int src, int dest) {
        int n = graph.placeCount();
        int[] prev = new int[n];
        boolean[] seen = new boolean[n];
        for (int i = 0; i < n; i++) {
            prev[i] = -1;
        }
        IntQueue queue = new IntQueue(n);
        seen[src] = true;
        queue.enqueue(src);
        while (!queue.isEmpty()) {
            int curr = queue.dequeue();
            if (curr == dest) {
                break;
            }
            IntList next = graph.getNeighbors(curr);
            for (int j = 0; j < next.size(); j++) {
                int v = next.get(j);
                if (!seen[v]) {
                    seen[v] = true;
                    prev[v] = curr;
                    queue.enqueue(v);
                }
            }
        }
        if (!seen[dest]) {
            return null;
        }
        IntList rev = new IntList();
        for (int at = dest; at != -1; at = prev[at]) {
            rev.add(at);
        }
        return rev.flip();
    }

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