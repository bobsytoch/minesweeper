import java.io.*;
import java.util.*;

public class Leaderboard {
    private static final String LEADERBOARD_FILE = "leaderboard.save";
    private static final int MAX_ENTRIES = 10;

    private static class Entry implements Comparable<Entry>, Serializable {
        String name;
        int time;

        public Entry(String name, int time) { this.name = name; this.time = time; }

        @Override
        public int compareTo(Entry other) { return Integer.compare(this.time, other.time); }

        @Override
        public String toString() { return String.format("%s - Time: %ds", name, time); }
    }

    public static List<Entry> loadLeaderboard() {
        List<Entry> leaderboard = new ArrayList<>();
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(LEADERBOARD_FILE))) { leaderboard = (List<Entry>) in.readObject(); } 
        catch (IOException | ClassNotFoundException ignored) {}
        return leaderboard;
    }

    public static void saveLeaderboard(List<Entry> leaderboard) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(LEADERBOARD_FILE))) { out.writeObject(leaderboard); } 
        catch (IOException e) { e.printStackTrace(); }
    }

    public static void addEntry(String name, int time) {
        List<Entry> leaderboard = loadLeaderboard();
        leaderboard.add(new Entry(name, time));
        Collections.sort(leaderboard);
        if (leaderboard.size() > MAX_ENTRIES) 
            leaderboard = leaderboard.subList(0, MAX_ENTRIES); 
        saveLeaderboard(leaderboard);
    }

    public static String displayLeaderboard() {
        List<Entry> leaderboard = loadLeaderboard();
        StringBuilder sb = new StringBuilder("Leaderboard:\n");
        for (int i = 0; i < leaderboard.size(); i++)
            sb.append((i + 1)).append(". ").append(leaderboard.get(i)).append("\n");
        return sb.toString();
    }
}
