# DLSU Manila Campus Map Finder

A console program that loads the DLSU Manila campus map and finds a route between two places. It shows two results: BFS (fewest roads) and Dijkstra (shortest distance in meters). All data structures are written by us. No ArrayList or HashMap is used (only Scanner and the file readers are imported).

## 1. How to Compile and Run

Requires Java JDK 8 or newer. No external libraries.

**IntelliJ IDEA**
1. Open the project folder.
2. Open `src/Main.java` and click the green run button beside `Main`.
3. Run from the project root so `data/dlsu_map.txt` can be found.

**Terminal**
1. Open a terminal in the project root (the folder with `data` and `src`).
2. Compile: `javac -d out src/Main.java`
3. Run: `java -cp out Main`

**Using the program**
1. Choose 1 to load the map file (press Enter for the default `data/dlsu_map.txt`).
2. Choose 2 to list all places in alphabetical order.
3. Choose 3 to find a path. Enter each place by its A-to-Z number, exact name, or part of its name. The program prints the BFS route and the Dijkstra route.
4. Choose 4 to quit.

**Map file format:** one road per line as `Place A|Place B|meters`. Distances must be whole numbers greater than 0.

## Data Structures

* **PlaceList**: resizable array of place names, with insertion sort, binary search, and exact and partial-name linear search.
* **IntList**: resizable int array for adjacency lists, edge distances, and the final path.
* **PlaceHash**: hash table with linear probing, case-insensitive, maps a place name to its graph index.
* **IntQueue**: circular-array queue used by BFS.
* **CampusGraph**: adjacency list (`adj` for neighbors, `lens` for distances in meters).

## 2. Who Wrote Each Part

| Part | Written by |
|------|-----------|
| PlaceList and IntList | Anthony Aquino |
| PlaceHash | Anthony Aquino |
| IntQueue | Anthony Aquino |
| CampusGraph | Anthony Aquino |
| FileLoader | Anthony Aquino |
| PathFinder (BFS and Dijkstra) | Anthony Aquino |
| Menu and Main | Anthony Aquino |
| Map data (dlsu_map.txt) | Anthony Aquino and Cassandra Mazo |
| Merging all classes into one Main.java | Cassandra Mazo |
| README and testing | Anthony Aquino and Cassandra Mazo |

## Group Members

- Anthony Aquino
- Cassandra Denise Mazo
- Mar Benedict Tanglao
