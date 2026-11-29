package shuffleset;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

/**
 *   This program is the Main class that contains the main method to run the
 *   entire program itself. It asks the user for the filename and then parses
 *   that respective file to optimize the setlist and uses output writer to
 *   display the new setlist and a little summary as well. It also shows
 *   a quick comparison of the original total transition scores versus the
 *   optimized transition scores.
 *   @author Arpit Ahuja, CS180
 *   @version November 29, 2026
 **/

public class Main {
    public static void main(String[] args) {
        try {
            Scanner scanner = new Scanner(System.in);
            System.out.println("Enter filename: ");
            // hasNextLine guards against Ctrl+D or piped empty input, which would crash nextLine
            if (!scanner.hasNextLine()) {
                System.err.println("Error: no filename entered");
                System.exit(1);
            }
            String filename = scanner.nextLine().trim();
            if (filename.isEmpty()) {
                System.err.println("Error: no filename entered");
                System.exit(1);
            }
            ArrayList<Track> tracks = TrackParser.parse(filename);
            System.out.println("Loaded " + tracks.size() + " tracks.");
            ArrayList<Track> orderedTracks = SetOrderMaker.order(tracks);
            System.out.println("Set Order: ");
            for(int i = 0; i < orderedTracks.size(); ++i) {
                System.out.println(orderedTracks.get(i).toString());
            }
            String baseName = new File(filename).getName().replace(".csv", "");
            String outputPath = "output/" + baseName + "-setlist.txt";
            int originalTotal = SetOrderMaker.total(tracks);
            OutputWriter.write(orderedTracks, filename, outputPath, originalTotal);
            System.out.println("Set list written to " + outputPath);
            System.out.println("Score: " + originalTotal + " -> " + SetOrderMaker.total(orderedTracks));
            scanner.close();
        } catch (IOException e) { // handles any problems with reading or writing a file
            System.err.println("Error: file problem - " + e.getMessage());
            System.exit(1);
        } catch (IllegalArgumentException e) { // handles any problems with file contents
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }
}
