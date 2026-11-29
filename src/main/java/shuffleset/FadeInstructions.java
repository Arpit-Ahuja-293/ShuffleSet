package shuffleset;

/**
 *   This program is the FadeInstructions class that helps give DJs
 *   tips on how to properly mix a pair of tracks. It uses the barFade
 *   method to quickly calculate how many bars to blend for based on
 *   the overall transition score and key score, with high transition scores
 *   meaning they can be played together for longer and shorter when the
 *   transition score is low. Energy change is another factor which is used by
 *   EQFade to give a tip on when to cut the bass of the original song so that the
 *   energy lands as more of a hit. effectFade has a couple stock suggestions for
 *   effects that it returns based on the first rule that matches it. It also
 *   has a method called fadeToString that combines these three
 *   fade tips into one string for OutputWriter to print.
 *   @author Arpit Ahuja, CS180
 *   @version November 29, 2026
 **/

public class FadeInstructions {
    // a BPM score under 25 means the tempos are more than 6% apart, past what a pitch fader can usually match
    private static final int LOW_BPM_SCORE = 25;

    public static int barFade(Track a, Track b) {
        int keyScore = CamelotKey.score(a, b);
        // a key clash or a big tempo gap sounds bad for the whole overlap, so cut instead of
        // blending no matter how good the rest is
        if(keyScore == 0) return 0;
        if(TransitionScore.bpmScore(a, b) < LOW_BPM_SCORE) return 0;
        int overall = TransitionScore.score(a, b);
        // Bar lengths of 32, 16, and 8 were chosen because dance tracks are built in phrases
        // of them so it sounds more natural than blending with 12 or 24 bars which would end
        // in the middle of a phrase. A two-step key change (key score 50) is capped at 16 bars
        // because the keys share fewer notes and start to clash over a long overlap, matching
        // CamelotKey's "use a shorter blend" tip.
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
        // I chose +- 10 because that is roughly the range at which listeners can notice
        // a change in energy between tracks.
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
