import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        new Terminal().run();
    }
}

class Terminal {
    private static final String[] DEFAULT_PATHS = {
            "data/dlsu_map.txt",
            "../data/dlsu_map.txt",
            "CampusMapFinder_Group3/data/dlsu_map.txt"
    };

    private Campus campus;
    private final Scanner input = new Scanner(System.in);

    public void run() {
        boolean running = true;
        while (running) {
            showMenu();
            int choice = readChoice();
            switch (choice) {
                case 1:
                    loadMap();
                    break;
                case 2:
                    if (mapReady()) {
                        listPlaces();
                    }
                    break;
                case 3:
                    if (mapReady()) {
                        findRoute();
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

    private void showMenu() {
        System.out.println();
        System.out.println("DLSU Manila Campus Map Finder");
        System.out.println("1. Load the map file");
        System.out.println("2. Show all places (A to Z)");
        System.out.println("3. Find a path between 2 places");
        System.out.println("4. Quit");
        System.out.print("Choice: ");
    }

    private int readChoice() {
        String text = input.nextLine().trim();
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private boolean mapReady() {
        if (campus == null) {
            System.out.println("Error: load the map file first (choice 1).");
            return false;
        }
        return true;
    }

    private String defaultPath() {
        for (int i = 0; i < DEFAULT_PATHS.length; i++) {
            if (new File(DEFAULT_PATHS[i]).exists()) {
                return DEFAULT_PATHS[i];
            }
        }
        return DEFAULT_PATHS[0];
    }

    private void loadMap() {
        String fallback = defaultPath();
        System.out.print("Map file (press Enter for " + fallback + "): ");
        String path = input.nextLine().trim();
        if (path.isEmpty()) {
            path = fallback;
        }
        try {
            campus = MapLoader.load(path);
        } catch (IOException e) {
            System.out.println("Error: could not load the map. " + e.getMessage());
            return;
        }
        int roads = 0;
        for (int i = 0; i < campus.spotCount(); i++) {
            roads += campus.neighborsOf(i).size();
        }
        System.out.println("Map loaded: " + campus.spotCount() + " places, "
                + (roads / 2) + " roads.");
        MapView.show();
    }

    private void listPlaces() {
        SpotList sorted = campus.spotList().sortedCopy();
        System.out.println();
        for (int i = 0; i < sorted.size(); i++) {
            System.out.println((i + 1) + ". " + sorted.get(i));
        }
    }

    private int askForPlace(String prompt) {
        System.out.print(prompt);
        String text = input.nextLine().trim();
        if (text.isEmpty()) {
            System.out.println("Error: blank input.");
            return -1;
        }

        SpotList sorted = campus.spotList().sortedCopy();
        try {
            int number = Integer.parseInt(text);
            if (number >= 1 && number <= sorted.size()) {
                return campus.spotList().indexOfExact(sorted.get(number - 1));
            }
            System.out.println("Error: pick a number from 1 to "
                    + sorted.size() + ".");
            return -1;
        } catch (NumberFormatException e) {
        }

        int index = campus.spotList().find(text);
        if (index == -1) {
            System.out.println("Error: no place exists \"" + text + "\".");
        }
        return index;
    }

    private void findRoute() {
        listPlaces();
        System.out.println();
        int from = askForPlace("Where are you coming from?: ");
        if (from == -1) {
            return;
        }
        int to = askForPlace("What is your destination?: ");
        if (to == -1) {
            return;
        }
        if (from == to) {
            System.out.println("Error: start and destination cannot be the same.");
            return;
        }
        IntList route = Wayfinder.shortestRoute(campus, from, to);
        if (route == null) {
            System.out.println("No route exists.");
            return;
        }
        int total = 0;
        System.out.println();
        System.out.println("Route - " + (route.size() - 1) + " stops:");
        for (int i = 0; i < route.size(); i++) {
            if (i == 0) {
                System.out.println("  " + campus.nameOf(route.get(i)));
            } else {
                int leg = campus.distanceBetween(route.get(i - 1), route.get(i));
                total += leg;
                System.out.println("-> " + campus.nameOf(route.get(i))
                        + " (" + leg + "m)");
            }
        }
        System.out.println("Total distance: " + total + "m");
    }
}

class MapLoader {

    public static Campus load(String path) throws IOException {
        Campus campus = new Campus();
        int lineNumber = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|");
                if (parts.length != 3 || parts[0].trim().isEmpty()
                        || parts[1].trim().isEmpty()
                        || parts[2].trim().isEmpty()) {
                    throw new IOException("Line " + lineNumber
                            + " must look like: Place A|Place B");
                }
                int a = campus.addSpot(parts[0]);
                int b = campus.addSpot(parts[1]);
                int meters;
                try {
                    meters = Integer.parseInt(parts[2].trim());
                } catch (NumberFormatException e) {
                    throw new IOException("Line " + lineNumber
                            + ": distance must be a whole number of meters");
                }
                if (meters <= 0) {
                    throw new IOException("Line " + lineNumber
                            + ": distance must be greater than 0");
                }
                campus.connect(a, b, meters);
            }
        }
        if (campus.spotCount() == 0) {
            throw new IOException("The map file has no places in it.");
        }
        return campus;
    }
}

class MapView {

    public static void show() {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        String[] map = {
                "  N \u2191",
                "                                                          \u250c\u2500\u2500\u2500\u2510",
                "                                          \u250c\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2510   \u2502   \u2502  \u250c\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2510",
                "                                          \u2502           \u2502   \u2502 6 \u2502  \u2502        \u2502",
                "                                          \u2502     5     \u2502   \u2502   \u2502  \u2502   8    \u2502",
                "                                          \u2502           \u2502   \u2502   \u2502  \u2502        \u2502",
                "                                     \u250c\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2510  \u2502        \u2502",
                "                                     \u2502           7            \u2502  \u2514\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2518                             \u250c\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2510",
                "                                     \u2514\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2518                         \u250c\u2500\u2500\u2500\u2500\u2500\u2510         \u2502         \u2502",
                "                                                                  \u250c\u2500\u2500\u2500\u2500\u2500\u2500\u2510              \u2502     \u2502         \u2502         \u2502",
                "                     \u250c\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2510                   \u250c\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2510 \u2502      \u2502              \u2502     \u2502         \u2502   14    \u2502",
                "                     \u2502             \u2502                   \u2502   9    \u2502 \u2502  12  \u2502              \u2502 13  \u2502         \u2502         \u2502",
                "             \u250c\u2500\u2500\u2500\u2500\u2500\u2510 \u2502      4      \u2502   \u250c\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2510\u2502        \u2502 \u2502      \u2502              \u2502     \u2502         \u2502         \u2502",
                " \u250c\u2500\u2500\u2500\u2510       \u2502  3  \u2502 \u2502             \u2502   \u2502              \u2502\u2514\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2518 \u2502      \u2502              \u2502     \u2502         \u2502         \u2502",
                " \u2502   \u2502       \u2514\u2500\u2500\u2500\u2500\u2500\u2518 \u2514\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2518   \u2502              \u2502           \u2514\u2500\u2500\u2500\u2500\u2500\u2500\u2518              \u2502     \u2502         \u2514\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2518",
                " \u2502 2 \u2502                                 \u2502              \u2502\u250c\u2500\u2500\u2500\u2500\u2500\u2510                          \u2514\u2500\u2500\u2500\u2500\u2500\u2518",
                " \u2502   \u2502\u250c\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2510\u2502      10      \u2502\u2502     \u2502    \u2550\u2550 FIDEL REYES ST. / CALLEAGNO \u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550",
                " \u2502   \u2502\u2502                               \u2502\u2502              \u2502\u2502     \u2502                          \u2551           \u250c\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2510",
                " \u2514\u2500\u2500\u2500\u2518\u2502                               \u2502\u2502              \u2502\u2502     \u2502          \u250c\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2510       \u2551           \u2502         \u2502",
                "      \u2502                               \u2502\u2502              \u2502\u2502 11  \u2502          \u2502       \u2502       \u2551           \u2502         \u2502",
                "      \u2502               1               \u2502\u2514\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2518\u2502     \u2502          \u2502       \u2502       \u2551           \u2502         \u2502",
                "      \u2502                               \u2502                \u2502     \u2502          \u2502  15   \u2502       \u2551           \u2502   16    \u2502",
                "      \u2502                               \u2502                \u2502     \u2502          \u2502       \u2502       \u2551           \u2502         \u2502",
                "      \u2502                               \u2502                \u2502     \u2502          \u2502       \u2502       \u2551 CASTRO ST.\u2502         \u2502",
                "      \u2514\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2518                \u2514\u2500\u2500\u2500\u2500\u2500\u2518          \u2502       \u2502       \u2551           \u2502         \u2502",
                "                                                                        \u2514\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2518       \u2551           \u2514\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2518",
                "                                                                                        \u2551",
                "                                                                                        \u2551",
                "\u2550\u2550 TAFT AVENUE \u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550\u2550",
                "",
                "",
                " 1 - St. La Salle Hall                          2 - Br. John Hall                              3 - Br. Connon Hall",
                " 4 - Don Enrique T. Yuchengco Hall              5 - Faculty Center                             6 - Br. William Hall",
                " 7 - St. Joseph Hall                            8 - Mutien Marie Hall                          9 - Bloemen Hall",
                "10 - Henry Sy Sr. Hall                         11 - Velasco Hall                              12 - Miguel Hall",
                "13 - Science and Technology Research Center    14 - Enrique M. Razon Sports Center            15 - Gokongwei Hall",
                "16 - Br. Andrew Gonzalez Hall"
        };
        out.println();
        out.println("DLSU MANILA CAMPUS MAP (schematic)");
        for (int i = 0; i < map.length; i++) {
            out.println(map[i]);
        }
    }
}

class Campus {
    private SpotList spots;
    private IntList[] links;
    private IntList[] weights; // weights[i].get(j) = meters from i to links[i].get(j)

    public Campus() {
        spots = new SpotList();
        links = new IntList[4];
        weights = new IntList[4];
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
        weights[index] = new IntList();
        return index;
    }

    public void connect(int a, int b, int meters) {
        if (!links[a].contains(b)) {
            links[a].add(b);
            weights[a].add(meters);
        }
        if (!links[b].contains(a)) {
            links[b].add(a);
            weights[b].add(meters);
        }
    }

    public int weightAt(int index, int position) {
        return weights[index].get(position);
    }

    public int distanceBetween(int a, int b) {
        IntList next = links[a];
        for (int i = 0; i < next.size(); i++) {
            if (next.get(i) == b) {
                return weights[a].get(i);
            }
        }
        return -1;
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
                line.append(spots.get(next.get(j)))
                        .append(" (").append(weights[i].get(j)).append("m)");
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
        IntList[] biggerW = new IntList[weights.length * 2];
        for (int i = 0; i < weights.length; i++) {
            biggerW[i] = weights[i];
        }
        weights = biggerW;
    }
}

class Wayfinder {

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

class SpotList {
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

class IntList {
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

class Lineup {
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