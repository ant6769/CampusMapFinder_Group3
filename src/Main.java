import java.io.IOException;

public class Main {
    private static final String MAP_PATH = "data/dlsu_map.txt";

    public static void main(String[] args) {
        Campus campus;
        try {
            campus = MapLoader.load(MAP_PATH);
        } catch (IOException e) {
            System.out.println("Error: could not load the map. "
                    + e.getMessage());
            return;
        }

        System.out.println("Map loaded: " + campus.spotCount() + " places.");
        System.out.println();
        campus.printGraph();

        new Terminal(campus).run();
    }
}
