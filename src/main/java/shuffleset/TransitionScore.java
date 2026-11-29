package shuffleset;

/**
 *   This program is a TransitionScore class that uses bpmScore to
 *   score how close two tempos are by working out the gap between
 *   BPMs as a percentage. isHalfOrDoubleTime is a helper method
 *   used to determine when a half-time mix or double-time mix
 *   is being used. The energyScore method loses 2 points per point
 *   of energy difference, and score combines CamelotKey score, bpmScore,
 *   and energyScore to create a transition score that is used by
 *   SetOrderMaker to find the optimal order.
 *   @author Arpit Ahuja, CS180
 *   @version November 29, 2026
 **/

public class TransitionScore {
    private static final int MAX_BPM_PERCENT = 8; // a gap above 8% should score a 0 because it exceeds the pitch fader range
    //The weights chosen here were derived through trial and error testing
    //using the csv's in the data folder.
    private static final double key = 0.4;
    private static final double BPM = 0.4;
    private static final double energy = 0.2;

    public static int bpmScore(Track a, Track b) {
        double bpmA = a.getBpm();
        double bpmB = b.getBpm();
        double[] targets = {bpmA, bpmA * 2, bpmA / 2};
        double smallestGap = Double.MAX_VALUE;
        for (double target : targets) {
            double gapPercent = Math.abs(bpmB - target) / target * 100;
            if (gapPercent < smallestGap) {
                smallestGap = gapPercent;
            }
        }

        double score = 100 - smallestGap * (100.0 / MAX_BPM_PERCENT); //loses 12.5 points per 1% of gap
        return (int) Math.round(Math.max(0, score));
    }

    // true when the BPMs only line up at x2 or /2 (e.g. 128 and 64), not straight across
    // this is important because a song a half or double the tempo still lines up beat for beat
    public static boolean isHalfOrDoubleTime(Track a, Track b) {
        double directGap = Math.abs(b.getBpm() - a.getBpm()) / (double) a.getBpm() * 100;
        return directGap >= MAX_BPM_PERCENT && bpmScore(a, b) > 0;
    }

    public static int energyScore(Track a, Track b) {
        int energyA = a.getEnergy();
        int energyB = b.getEnergy();
        int diff = Math.abs(energyA - energyB);
        return Math.max(0, 100 - diff * 2); // 2 isn't too harsh: only a gap of 50+ scores 0, smaller gaps still contribute
    }

    public static int score(Track a, Track b) {
        int camScore = CamelotKey.score(a, b);
        int bpmVal = bpmScore(a, b);
        int energyVal = energyScore(a, b);
        double total = camScore * key + bpmVal * BPM + energyVal * energy;
        return (int) Math.round(total);
    }
}
