package shuffleset;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class OutputWriter {
    public static void write(ArrayList<Track> tracks, String inputPath, String outputPath, int originalTotal) throws IOException {
        File parent = new File(outputPath).getParentFile();
        if (parent != null) {
            parent.mkdirs();
        }
        try(PrintWriter out = new PrintWriter(new FileWriter(outputPath))) {
            out.println("ShuffleSet - Set List");
            out.println("Source:  " + inputPath);
            out.println("Tracks: " + tracks.size());
            out.println("#   Track                                   Artist                     BPM  Key  Energy");
            int count = 1;
            for(Track a : tracks) {
                out.printf("%-4d%-40s%-27s%-5d%-5s%d%n", count, fit(a.getName(), 38), fit(a.getArtist(), 25), a.getBpm(), a.getCamelot(), a.getEnergy());
                count++;
            }
            out.println();
            out.println("Transitions");
            int transitions = tracks.size() - 1;
            if (transitions < 1) {
                out.println("No transitions");
            } else {
                out.println("#         Keys         Score  Tip");
                for (int i = 0; i < transitions; ++i) {
                    Track a = tracks.get(i);
                    Track b = tracks.get(i + 1);
                    out.printf("%-10s%-13s%-7d%s%n", (i + 1) + " -> " + (i + 2), a.getCamelot() + " -> " + b.getCamelot(), TransitionScore.score(a, b), CamelotKey.tip(a, b));
                }
            }
            int newTotal = SetOrderMaker.total(tracks);
            out.println();
            out.println("Summary");
            out.println("Total score: " + newTotal);
            out.println("Before -> after: " + originalTotal + " -> " + newTotal);
            if (transitions >= 1) {
                out.printf("Average per transition: %.1f%n", (double) newTotal / transitions);
            }
            writeSetStats(out, tracks);

            out.println();
            out.println("Weak Spots (score below " + 50 + ")");
            boolean anyWeak = false;
            for (int i = 0; i < transitions; ++i) {
                Track a = tracks.get(i);
                Track b = tracks.get(i + 1);
                int score = TransitionScore.score(a, b);
                if (score < 50) {
                    out.println((i + 1) + " -> " + (i + 2) + " (score " + score + "): " + CamelotKey.tip(a, b));
                    anyWeak = true;
                }
            }
            if (!anyWeak) {
                out.println("No weak transitions");
            }
            out.println();
            out.println("Fade Plan");
            if(transitions < 1) {
                out.println("No transitions");
            } else {
                for (int i = 0; i < transitions; ++i) {
                    Track a = tracks.get(i);
                    Track b = tracks.get(i + 1);
                    //int score = TransitionScore.score(a, b);
                    out.println((i + 1) + " -> " + (i + 2) + ": "  + FadeInstructions.fadeToString(a, b));
                }
            }
            if (out.checkError()) {
                throw new IOException("Failed writing to " + outputPath);
            }
        }
    }

    private static void writeSetStats(PrintWriter out, ArrayList<Track> tracks) {
        LinkedHashMap<String, Integer> keyCounts = new LinkedHashMap<>();
        LinkedHashMap<String, Integer> artistCounts = new LinkedHashMap<>();
        int bpmSum = 0, minBpm = Integer.MAX_VALUE, maxBpm = Integer.MIN_VALUE;
        int energySum = 0, minEnergy = Integer.MAX_VALUE, maxEnergy = Integer.MIN_VALUE;
        long totalMs = 0;
        int knownLengths = 0;
        for (Track t : tracks) {
            keyCounts.merge(t.getCamelot(), 1, Integer::sum);
            artistCounts.merge(t.getArtist(), 1, Integer::sum);
            bpmSum += t.getBpm();
            minBpm = Math.min(minBpm, t.getBpm());
            maxBpm = Math.max(maxBpm, t.getBpm());
            energySum += t.getEnergy();
            minEnergy = Math.min(minEnergy, t.getEnergy());
            maxEnergy = Math.max(maxEnergy, t.getEnergy());
            if (t.getDurationMs() > 0) {
                totalMs += t.getDurationMs();
                knownLengths++;
            }
        }
        int n = tracks.size();
        out.println("Most used key: " + mostCommon(keyCounts));
        out.println("Most used artist: " + mostCommon(artistCounts));
        out.printf("Average BPM: %.1f (range %d-%d)%n", (double) bpmSum / n, minBpm, maxBpm);
        out.printf("Average energy: %.1f (range %d-%d)%n", (double) energySum / n, minEnergy, maxEnergy);
        if (knownLengths == 0) {
            out.println("Set length: unknown");
        } else {
            String line = "Set length: " + formatTime(totalMs) + " (average song " + formatTime(totalMs / knownLengths) + ")";
            if (knownLengths < n) {
                line += " - " + (n - knownLengths) + " track(s) missing length";
            }
            out.println(line);
        }
    }

    // ties go to whichever came first in the set
    private static String mostCommon(LinkedHashMap<String, Integer> counts) {
        String best = null;
        int bestCount = 0;
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            if (e.getValue() > bestCount) {
                best = e.getKey();
                bestCount = e.getValue();
            }
        }
        if (bestCount < 2) {
            return "none repeated";
        }
        return best + " (" + bestCount + " tracks)";
    }

    private static String formatTime(long ms) {
        long totalSeconds = ms / 1000;
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        if (hours > 0) {
            return String.format("%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format("%d:%02d", minutes, seconds);
    }

    private static String fit(String text, int width) {
        if (text.length() > width) {
            return text.substring(0, width - 3) + "...";
        }
        return text;
    }
}
