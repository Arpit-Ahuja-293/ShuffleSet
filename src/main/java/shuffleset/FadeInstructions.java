package shuffleset;

public class FadeInstructions {
    private static final int LOW_BPM_SCORE = 25;

    public static int barFade(Track a, Track b) {
        int keyScore = CamelotKey.score(a, b);
        if(keyScore == 0) return 0;
        if(TransitionScore.bpmScore(a, b) < LOW_BPM_SCORE) return 0;
        int overall = TransitionScore.score(a, b);
        if(overall >= 80 && keyScore != 50) return 32;
        else if(overall >= 60) return 16;
        else if(overall >= 40) return 8;
        else {
            return 0;
        }
    }

    public static String EQFade(Track a, Track b) {
        int currentEnergy = a.getEnergy();
        int nextEnergy = b.getEnergy();
        int diff = nextEnergy - currentEnergy;
        if(diff >= -10 && diff <= 10) {
            return "Swap the bass halfway through the blend";
        } else if(diff > 10) {
            return "Big rise - keep the incoming bass cut until the last 4 bars, then swap";
        } else {
            return "Big drop - cut the outgoing highs first, then swap the bass early";
        }
    }

    public static String effectFade(Track a, Track b) {
        int score = CamelotKey.score(a, b);
        int bpmScore = TransitionScore.bpmScore(a, b);
        int aBpm = a.getBpm(), bBpm = b.getBpm();
        if(score == 0) {
            return "Key clash - echo out the outgoing track (1/2 beat), drop the next track on the downbeat";
        } else if(bpmScore < LOW_BPM_SCORE) {
            return "Big tempo gap - filter sweep the outgoing track, or loop it while you change tempo";
        } else if(TransitionScore.isHalfOrDoubleTime(a, b)) {
            if(bBpm < aBpm) {
                return "Half-time mix - next track feels half as fast, line its kick up with every other beat";
            } else {
                return "Double-time mix - next track feels twice as fast, line every other kick up with the beat";
            }
        } else {
            return "No effects needed";
        }
    }

    public static String fadeToString(Track a, Track b) {
        int bar = barFade(a, b);
        String eq = EQFade(a, b), effect = effectFade(a, b);
        if(bar == 0) {
            return "Quick cut on a drum break | Cut the outgoing bass on the downbeat | " + effect;
        } else {
            return bar + " bar blend | " + eq + " | " + effect;
        }
    }
}
