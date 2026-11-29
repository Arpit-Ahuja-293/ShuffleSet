package shuffleset;

/**
 *   This program is a Track class that has private final fields for a
 *   specific tracks uri, name, artist, bpm, camelot, energy and duration.
 *   It has one constructor that doesn't take into account duration and
 *   an overloaded one that does. This is done so because some csv's or rows
 *   within csv's do not contain the duration, and this should not cause the
 *   program to fail. There are getters for all these fields and a toString
 *   that quickly summarizes the information about a track.
 *   @author Arpit Ahuja, CS180
 *   @version November 29, 2026
 **/

public class Track {
    private final String uri;
    private final String name;
    private final String artist;
    private final int bpm;
    private final String camelot;
    private final int energy;
    private final int durationMs;

    public Track(String uri, String name, String artist, int bpm, String camelot, int energy) {
        this(uri, name, artist, bpm, camelot, energy, 0);
    }

    public Track(String uri, String name, String artist, int bpm, String camelot, int energy, int durationMs) {
        this.uri = uri;
        this.name = name;
        this.artist = artist;
        this.bpm = bpm;
        this.camelot = camelot;
        this.energy = energy;
        this.durationMs = durationMs;
    }

    public int getCamelotNumber() {
        String num = camelot.substring(0, camelot.length() - 1);
        return Integer.parseInt(num);
    }

    public char getCamelotLetter() {
        char letter = camelot.charAt(camelot.length() - 1);
        return letter;
    }

    public int getBpm() {
        return bpm;
    }

    public String getName() {
        return name;
    }

    public String getUri() {
        return uri;
    }

    public String getArtist() {
        return artist;
    }

    public String getCamelot() {
        return camelot;
    }

    public int getEnergy() {
        return energy;
    }

    // 0 means the length is unknown
    public int getDurationMs() {
        return durationMs;
    }

    @Override
    public String toString() {
        return name + " - " + artist + " (" + bpm + " BPM, " + camelot + ", " + "energy " + energy + ")";
    }
}
