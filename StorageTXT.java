import java.io.*;
import java.util.*;

public class StorageTXT {

    private static final String FILE_NAME = "mygames.txt";

    // Save all entries to text file
    public static void save(ArrayList<MyEntry> list) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (MyEntry e : list) {
                pw.println(e.id + "|" + e.title + "|" + e.status + "|" +
                           e.rating + "|" + e.review);
            }
            System.out.println("Data saved successfully!");
        } catch (IOException ex) {
            System.out.println("Save error: " + ex.getMessage());
        }
    }

    // Load entries from text file
    public static ArrayList<MyEntry> load() {
        ArrayList<MyEntry> list = new ArrayList<>();
        File file = new File(FILE_NAME);

        if (!file.exists()) {
            System.out.println("No saved data found. Starting fresh.");
            return list;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|"); 
                if (parts.length >= 3) {
                    int id = Integer.parseInt(parts[0]);
                    String title = parts[1];
                    String status = parts[2];

                    MyEntry entry = new MyEntry(id, title, status);

                    if (parts.length >= 4) {
                        entry.rating = Integer.parseInt(parts[3]);
                    }
                    if (parts.length >= 5) {
                        entry.review = parts[4];
                    }

                    list.add(entry);
                }
            }
            System.out.println("Loaded " + list.size() + " games from storage.");
        } catch (IOException ex) {
            System.out.println("Load error: " + ex.getMessage());
        }

        return list;
    }
}
