package shuffleset;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import java.io.*;
import java.util.*;

/**
 *   This program is a TrackParser class that first makes sure
 *   the csv is in proper order by checking if it contains
 *   the required columns. After this it checks if the csv contains
 *   the duration column as well for summaries later. It uses a hashset
 *   to keep track of rows already seen, and checks for valid uri's,
 *   artist names, camelot letters/numbers, and energy level. Each new
 *   URI is added to the hashset, and if it's a duplicate then it
 *   prints the appropriate warning and skips the row.
 *   @author Arpit Ahuja, CS193
 *   @version November 29, 2026
 **/

public class TrackParser {
    private static final String[] requiredColumns = {
            "Track URI", "Track Name", "Artist Name(s)", "BPM", "Camelot", "Energy"};
    private static final String durationColumn = "Track Duration (ms)";

    public static ArrayList<Track> parse(String filePath) throws IOException {
        ArrayList<Track> tracks = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath));
             CSVParser csvParser = CSVFormat.DEFAULT.builder()
                     .setHeader().setSkipHeaderRecord(true).get()
                     .parse(reader)) {
            for (String column : requiredColumns) {
                if (!csvParser.getHeaderMap().containsKey(column)) {
                    throw new IllegalArgumentException("Missing required column: " + column);
                }
            }

            boolean hasDuration = csvParser.getHeaderMap().containsKey(durationColumn);
            HashSet<String> seenUris = new HashSet<>();
            for (CSVRecord record : csvParser) {
                if (!record.isConsistent()) { // helps skip rows with missing or extra columns
                    System.err.println("Warning: row " + record.getRecordNumber() + " skipped - wrong number of columns");
                    continue;
                }
                String name = record.get("Track Name").trim();
                String bpmValue = record.get("BPM").trim();
                Integer bpm = parseIntOrNull(bpmValue);
                if (bpm == null || bpm <= 0) {
                    System.err.println("Warning: row " + record.getRecordNumber() + " \"" + name + "\" skipped - invalid BPM \"" + bpmValue + "\"");
                    continue;
                }
                String uriValue = record.get("Track URI").trim();
                String artist = record.get("Artist Name(s)").trim().replace("\\,", ","); //exportify escapes commas inside an artist's name so I unescaped it.
                String camelotVal = record.get("Camelot").trim().toUpperCase(); // this is so that lowercase A doesn't throw an error.
                boolean validCamelot = false;
                if (camelotVal.length() >= 2) {
                    char letter = camelotVal.charAt(camelotVal.length() - 1);
                    Integer number = parseIntOrNull(camelotVal.substring(0, camelotVal.length() - 1));
                    validCamelot = (letter == 'A' || letter == 'B') && number != null && number >= 1 && number <= 12;
                }

                if (!validCamelot) {
                    System.err.println("Warning: row " + record.getRecordNumber() + " \"" + name + "\" skipped - invalid Camelot \"" + camelotVal + "\"");
                    continue;
                }
                String energyLevel = record.get("Energy").trim();
                Integer energy = parseIntOrNull(energyLevel);
                if (energy == null || energy < 0 || energy > 100) {System.err.println("Warning: row " + record.getRecordNumber() + " \"" + name + "\" skipped - invalid Energy \"" + energyLevel + "\"");
                    continue;
                }
                if (!seenUris.add(uriValue)) { // duplicates are detected by URI instead of song name, since two different tracks can share a name (e.g. a remix)
                    System.err.println("Warning: row " + record.getRecordNumber()
                            + " \"" + name + "\" skipped - duplicate track");
                    continue;
                }
                // song length is only used for the summary, so a bad value doesn't skip the row
                int duration = 0;
                if (hasDuration) {
                    Integer parsed = parseIntOrNull(record.get(durationColumn).trim());
                    if (parsed != null && parsed > 0) {
                        duration = parsed;
                    }
                }
                tracks.add(new Track(uriValue, name, artist, bpm, camelotVal, energy, duration));
            }
        }
        if (tracks.isEmpty()) {
            throw new IllegalArgumentException("No valid tracks found in " + filePath);
        }
        return tracks;
    }

    //helper method that parses a valid integer from a String or catches NumberFormatException if invalid
    private static Integer parseIntOrNull(String text) {
        try {
            return Integer.parseInt(text);
        } catch(NumberFormatException e) {
            return null;
        }
    }
}
