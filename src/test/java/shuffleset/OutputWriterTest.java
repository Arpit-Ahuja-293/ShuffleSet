package shuffleset;

import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.util.List;

/**
 *   JUnit tests for the OutputWriter class that check each
 *   section of the set list txt file.
 *   @author Arpit Ahuja, CS180
 *   @version November 29, 2026
 **/

public class OutputWriterTest {
    @TempDir
    Path tempDirectory;

    @Test
    void headerTest() throws IOException {
        Path out = tempDirectory.resolve("set.txt");
        ArrayList<Track> tracks = new ArrayList<>();
        tracks.add(new Track("uri", "La Mouche", "Cassius", 131, "5A", 68));

        OutputWriter.write(tracks, "data/samples/main.csv", out.toString(), SetOrderMaker.total(tracks));
        List<String> lines = Files.readAllLines(out);

        assertLinesMatch(List.of(
                "ShuffleSet - Set List",
                "Source:  data/samples/main.csv",
                "Tracks: 1",
                "#   Track                                   Artist                     BPM  Key  Energy"),
                lines.subList(0, 4));
    }

    @Test
    void rowFormat() throws IOException {
        ArrayList<Track> tracks = new ArrayList<>();
        tracks.add(new Track("uri", "La Mouche", "Cassius", 131, "5A", 68));
        ArrayList<String> lines = writeAndRead(tracks);
        assertEquals("1   La Mouche                               Cassius                    131  5A   68", lines.get(4));
        assertEquals("", lines.get(5), "table should end after one row");
    }

    @Test
    void titleBoundaryNotTruncated() throws IOException {
        ArrayList<Track> tracks = new ArrayList<>();
        tracks.add(new Track("uri", "A".repeat(38), "Artist", 120, "8A", 50));
        assertEquals("A".repeat(38), writeAndRead(tracks).get(4).substring(4, 44).trim());
    }

    @Test
    void titleLimitTruncated() throws IOException {
        ArrayList<Track> tracks = new ArrayList<>();
        tracks.add(new Track("uri", "A".repeat(39), "Artist", 120, "8A", 50));
        assertEquals("A".repeat(35) + "...", writeAndRead(tracks).get(4).substring(4, 44).trim());
    }

    @Test
    void creatingMissingFolder() throws IOException {
        Path out = tempDirectory.resolve("a/b/set.txt");
        ArrayList<Track> tracks = new ArrayList<>();
        tracks.add(new Track("uri", "La Mouche", "Cassius", 131, "5A", 68));
        OutputWriter.write(tracks, "data/samples/main.csv", out.toString(), SetOrderMaker.total(tracks));
        assertTrue(Files.exists(out));
    }

    @Test
    void overwritingExistingFile() throws IOException {
        ArrayList<Track> tracks = new ArrayList<>();
        tracks.add(new Track("u1", "First", "A", 120, "8A", 50));
        tracks.add(new Track("u2", "Second", "B", 122, "9A", 60));
        writeAndRead(tracks);

        tracks.remove(1);
        ArrayList<String> lines = writeAndRead(tracks);
        assertEquals("Tracks: 1", lines.get(2));
        assertEquals("", lines.get(5), "old second row should be gone");
        assertTrue(lines.contains("No transitions"));
    }

    @Test
    void transitionCountTest() throws IOException {
        ArrayList<Track> tracks = new ArrayList<>();
        tracks.add(new Track("u1", "First", "A", 128, "8A", 70));
        tracks.add(new Track("u2", "Second", "B", 128, "9A", 70));
        tracks.add(new Track("u3", "Third", "C", 128, "10A", 70));
        ArrayList<String> lines = writeAndRead(tracks);

        int start = lines.indexOf("Transitions");
        assertTrue(start >= 0, "missing Transitions heading");
        assertEquals("#         Keys         Score  Tip", lines.get(start + 1));
        assertTrue(lines.get(start + 2).startsWith("1 -> 2    8A -> 9A     92"));
        assertTrue(lines.get(start + 3).startsWith("2 -> 3    9A -> 10A    92"));
        assertEquals("", lines.get(start + 4), "expected exactly 2 transitions");
    }

    @Test
    void singleTrackSummaryTest() throws IOException {
        ArrayList<Track> tracks = new ArrayList<>();
        tracks.add(new Track("uri", "La Mouche", "Cassius", 131, "5A", 68));
        ArrayList<String> lines = writeAndRead(tracks);

        assertTrue(lines.contains("No transitions"));
        assertTrue(lines.contains("Total score: 0"));
        assertTrue(lines.contains("No weak transitions"));
        for (String line : lines) {
            assertFalse(line.startsWith("Average per transition"), "no average with zero transitions");
        }
    }

    @Test
    void beforeAfterTest() throws IOException {
        Path out = tempDirectory.resolve("set.txt");
        ArrayList<Track> tracks = new ArrayList<>();
        tracks.add(new Track("u1", "First", "A", 128, "8A", 70));
        tracks.add(new Track("u2", "Second", "B", 128, "8A", 70));
        OutputWriter.write(tracks, "data/samples/main.csv", out.toString(), 40);
        List<String> lines = Files.readAllLines(out);

        assertTrue(lines.contains("Total score: 100"));
        assertTrue(lines.contains("Before -> after: 40 -> 100"));
        assertTrue(lines.contains("Average per transition: 100.0"));
    }

    @Test
    void weakSpotTest() throws IOException {
        ArrayList<Track> tracks = new ArrayList<>();
        tracks.add(new Track("u1", "First", "A", 128, "8A", 70));
        tracks.add(new Track("u2", "Second", "B", 90, "2B", 20));
        ArrayList<String> lines = writeAndRead(tracks);
        assertTrue(lines.contains("Weak Spots (score below 50)"));
        assertTrue(lines.contains("1 -> 2 (score 0): Key clash - quick cut or mix on a drum break"));
        assertFalse(lines.contains("No weak transitions"));
    }

    @Test
    void noWeakSpotsTest() throws IOException {
        ArrayList<Track> tracks = new ArrayList<>();
        tracks.add(new Track("u1", "First", "A", 128, "8A", 70));
        tracks.add(new Track("u2", "Second", "B", 128, "9A", 70));
        ArrayList<String> lines = writeAndRead(tracks);
        assertTrue(lines.contains("No weak transitions"));
    }

    @Test
    void filenameNoFolder() throws IOException {
        Path out = Path.of("outputwriter-test.txt");
        try {
            ArrayList<Track> tracks = new ArrayList<>();
            tracks.add(new Track("uri", "La Mouche", "Cassius", 131, "5A", 68));
            OutputWriter.write(tracks, "data/samples/main.csv", out.toString(), SetOrderMaker.total(tracks));
            assertTrue(Files.exists(out));
        } finally {
            Files.deleteIfExists(out);
        }
    }

    @Test
    void setStatsTest() throws IOException {
        ArrayList<Track> tracks = new ArrayList<>();
        tracks.add(new Track("u1", "First", "A", 120, "8A", 60, 240000));
        tracks.add(new Track("u2", "Second", "B", 124, "9A", 70, 180000));
        tracks.add(new Track("u3", "Third", "B", 128, "8A", 80, 300000));
        ArrayList<String> lines = writeAndRead(tracks);
        assertTrue(lines.contains("Most used key: 8A (2 tracks)"));
        assertTrue(lines.contains("Most used artist: B (2 tracks)"));
        assertTrue(lines.contains("Average BPM: 124.0 (range 120-128)"));
        assertTrue(lines.contains("Average energy: 70.0 (range 60-80)"));
        assertTrue(lines.contains("Set length: 12:00 (average song 4:00)"));
    }

    @Test
    void statsTieGoesToFirstInSet() throws IOException {
        ArrayList<Track> tracks = new ArrayList<>();
        tracks.add(new Track("u1", "First", "Zed", 120, "11B", 60));
        tracks.add(new Track("u2", "Second", "Amy", 120, "2A", 60));
        tracks.add(new Track("u3", "Third", "Amy", 120, "2A", 60));
        tracks.add(new Track("u4", "Fourth", "Zed", 120, "11B", 60));
        ArrayList<String> lines = writeAndRead(tracks);
        assertTrue(lines.contains("Most used key: 11B (2 tracks)"));
        assertTrue(lines.contains("Most used artist: Zed (2 tracks)"));
    }

    @Test
    void statsNoRepeats() throws IOException {
        ArrayList<Track> tracks = new ArrayList<>();
        tracks.add(new Track("u1", "First", "Zed", 120, "11B", 60));
        tracks.add(new Track("u2", "Second", "Amy", 120, "2A", 60));
        ArrayList<String> lines = writeAndRead(tracks);
        assertTrue(lines.contains("Most used key: none repeated"));
        assertTrue(lines.contains("Most used artist: none repeated"));
    }

    @Test
    void setLengthUnknownTest() throws IOException {
        ArrayList<Track> tracks = new ArrayList<>();
        tracks.add(new Track("uri", "La Mouche", "Cassius", 131, "5A", 68));
        assertTrue(writeAndRead(tracks).contains("Set length: unknown"));
    }

    @Test
    void setLengthPartialAndHoursTest() throws IOException {
        ArrayList<Track> tracks = new ArrayList<>();
        tracks.add(new Track("u1", "Long", "A", 120, "8A", 60, 3_725_000));
        tracks.add(new Track("u2", "NoLength", "B", 120, "8A", 60));
        assertTrue(writeAndRead(tracks).contains("Set length: 1:02:05 (average song 1:02:05) - 1 track(s) missing length"));
    }

    @Test
    void fadePlanBlendTest() throws IOException {
        ArrayList<Track> tracks = new ArrayList<>();
        tracks.add(new Track("u1", "First", "A", 128, "8A", 70));
        tracks.add(new Track("u2", "Second", "B", 128, "9A", 70));
        ArrayList<String> lines = writeAndRead(tracks);
        int start = lines.indexOf("Fade Plan");
        assertTrue(start >= 0, "missing Fade Plan heading");
        assertEquals("1 -> 2: 32 bar blend | Swap the bass halfway through the blend | No effects needed", lines.get(start + 1));
        assertEquals(start + 2, lines.size(), "expected exactly 1 fade line");
    }

    @Test
    void fadePlanKeyClashTest() throws IOException {
        ArrayList<Track> tracks = new ArrayList<>();
        tracks.add(new Track("u1", "First", "A", 128, "8A", 70));
        tracks.add(new Track("u2", "Second", "B", 90, "2B", 20));
        ArrayList<String> lines = writeAndRead(tracks);
        int start = lines.indexOf("Fade Plan");
        assertTrue(start >= 0, "missing Fade Plan heading");
        assertEquals("1 -> 2: Quick cut on a drum break | Cut the outgoing bass on the downbeat | "
                + "Key clash - echo out the outgoing track (1/2 beat), drop the next track on the downbeat", lines.get(start + 1));
    }

    @Test
    void fadePlanCoversEveryPair() throws IOException {
        ArrayList<Track> tracks = new ArrayList<>();
        tracks.add(new Track("u1", "First", "A", 128, "8A", 70));
        tracks.add(new Track("u2", "Second", "B", 128, "9A", 70));
        tracks.add(new Track("u3", "Third", "C", 90, "3B", 20));
        ArrayList<String> lines = writeAndRead(tracks);
        int start = lines.indexOf("Fade Plan");
        assertTrue(lines.get(start + 1).startsWith("1 -> 2: "), "strong pair should get a fade plan");
        assertTrue(lines.get(start + 2).startsWith("2 -> 3: "), "weak pair should get a fade plan");
        assertEquals(start + 3, lines.size(), "expected exactly 2 fade lines");
    }

    @Test
    void fadePlanSingleTrackTest() throws IOException {
        ArrayList<Track> tracks = new ArrayList<>();
        tracks.add(new Track("uri", "La Mouche", "Cassius", 131, "5A", 68));
        ArrayList<String> lines = writeAndRead(tracks);
        int start = lines.indexOf("Fade Plan");
        assertTrue(start >= 0, "missing Fade Plan heading");
        assertEquals("No transitions", lines.get(start + 1));
        assertEquals(start + 2, lines.size(), "nothing else under Fade Plan");
    }

    //helper method
    private ArrayList<String> writeAndRead(ArrayList<Track> tracks) throws IOException {
        Path out = tempDirectory.resolve("set.txt");
        OutputWriter.write(tracks, "data/samples/main.csv", out.toString(), SetOrderMaker.total(tracks));
        return new ArrayList<>(Files.readAllLines(out));
    }
}
