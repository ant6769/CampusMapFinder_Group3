import java.util.Scanner;

public class Terminal {
    private final Campus campus;
    private final Scanner input;

    public Terminal(Campus campus) {
        this.campus = campus;
        this.input = new Scanner(System.in);
    }

    public void run() {
        boolean running = true;
        while (running) {
            showMenu();
            int choice = readChoice();
            switch (choice) {
                case 1:
                    findRoute();
                    break;
                case 2:
                    listPlaces();
                    break;
                case 3:
                    searchPlace();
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
        System.out.println("1. Find a route");
        System.out.println("2. List all places");
        System.out.println("3. Search for a place");
        System.out.println("4. Exit");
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

    private void searchPlace() {
        int index = askForPlace("Input the name of the place you want to search: ");
        if (index == -1) {
            return;
        }
        System.out.println("Found: " + campus.nameOf(index));
        IntList next = campus.neighborsOf(index);
        System.out.println("Directly connected to:");
        for (int i = 0; i < next.size(); i++) {
            System.out.println("  - " + campus.nameOf(next.get(i)));
        }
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
        System.out.println();
        System.out.println("Route - " + (route.size() - 1) + " steps:");
        for (int i = 0; i < route.size(); i++) {
            String arrow = (i == 0) ? "  " : "-> ";
            System.out.println(arrow + campus.nameOf(route.get(i)));
        }
    }
}