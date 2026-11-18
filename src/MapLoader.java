import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class MapLoader {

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
                if (parts.length != 2 || parts[0].trim().isEmpty()
                        || parts[1].trim().isEmpty()) {
                    throw new IOException("Line " + lineNumber
                            + " must look like: Place A|Place B");
                }
                int a = campus.addSpot(parts[0]);
                int b = campus.addSpot(parts[1]);
                campus.connect(a, b);
            }
        }
        if (campus.spotCount() == 0) {
            throw new IOException("The map file has no places in it.");
        }
        return campus;
    }
}
