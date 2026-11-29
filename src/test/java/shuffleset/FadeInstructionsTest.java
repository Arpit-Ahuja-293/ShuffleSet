package shuffleset;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *   JUnit tests for the FadeInstructions class that check bar
 *   lengths, EQ tips, effect tips and the combined fade line.
 *   @author Arpit Ahuja, CS193
 *   @version November 29, 2026
 **/

public class FadeInstructionsTest {

    @Test
    void perfectMatchGets32Bars() {
        assertEquals(32, FadeInstructions.barFade(track(128, "8A", 70), track(128, "8A", 70)));
    }

    @Test
    void keyScore50CappedAt16Bars() {
        assertEquals(16, FadeInstructions.barFade(track(128, "8A", 70), track(128, "10A", 70)));
    }

    @Test
    void keyClashIsCutEvenWithMatchingBpm() {
        assertEquals(0, FadeInstructions.barFade(track(128, "8A", 70), track(128, "2B", 70)));
    }

    @Test
    void lowOverallScoreIsCut() {
        assertEquals(0, FadeInstructions.barFade(track(128, "8A", 70), track(100, "9B", 20)));
    }

    @Test
    void bigTempoGapIsCutEvenWithGoodKey() {
        // 132 -> 123 is about 7% apart: compatible keys and energy, but too far to beatmatch
        Track a = track(132, "7A", 76);
        Track b = track(123, "8A", 77);
        assertTrue(TransitionScore.score(a, b) >= 40, "pair should score high enough to blend without the tempo check");
        assertEquals(0, FadeInstructions.barFade(a, b));
    }

    @Test
    void tempoGapAtCutoffStillBlends() {
        assertTrue(FadeInstructions.barFade(track(100, "8A", 70), track(106, "8A", 70)) > 0);
    }

    @Test
    void halfTimeIsNotTreatedAsTempoGap() {
        assertTrue(FadeInstructions.barFade(track(128, "8A", 70), track(64, "8A", 70)) > 0);
    }

    @Test
    void energyChangeOf10IsBassSwap() {
        assertTrue(FadeInstructions.EQFade(track(128, "8A", 70), track(128, "8A", 80)).startsWith("Swap the bass"));
    }

    @Test
    void energyRiseOver10IsBigRise() {
        assertTrue(FadeInstructions.EQFade(track(128, "8A", 70), track(128, "8A", 81)).startsWith("Big rise"));
    }

    @Test
    void energyDropOver10IsBigDrop() {
        assertTrue(FadeInstructions.EQFade(track(128, "8A", 81), track(128, "8A", 70)).startsWith("Big drop"));
    }

    @Test
    void keyClashBeatsBadBpm() {
        assertTrue(FadeInstructions.effectFade(track(128, "8A", 70), track(100, "2B", 70)).startsWith("Key clash"));
    }

    @Test
    void bpmScore24IsTempoGap() {
        Track a = track(115, "8A", 70);
        Track b = track(122, "8A", 70);
        assertEquals(24, TransitionScore.bpmScore(a, b), "test pair should sit just under the cutoff");
        assertTrue(FadeInstructions.effectFade(a, b).startsWith("Big tempo gap"));
    }

    @Test
    void bpmScore25IsNotTempoGap() {
        Track a = track(100, "8A", 70);
        Track b = track(106, "8A", 70);
        assertEquals(25, TransitionScore.bpmScore(a, b), "test pair should sit exactly on the cutoff");
        assertEquals("No effects needed", FadeInstructions.effectFade(a, b));
    }

    @Test
    void smallBpmGapIsNotTempoGap() {
        // 121 -> 126 is about 4% apart, normal beatmatching range
        assertEquals("No effects needed", FadeInstructions.effectFade(track(121, "8A", 70), track(126, "8A", 70)));
    }

    @Test
    void halfTimeDetected() {
        assertTrue(FadeInstructions.effectFade(track(128, "8A", 70), track(64, "8A", 70)).startsWith("Half-time"));
    }

    @Test
    void closeBpmIsNotHalfTime() {
        assertEquals("No effects needed", FadeInstructions.effectFade(track(128, "8A", 70), track(126, "8A", 70)));
    }

    @Test
    void blendFormat() {
        assertEquals("32 bar blend | Swap the bass halfway through the blend | No effects needed",
                FadeInstructions.fadeToString(track(128, "8A", 70), track(128, "8A", 70)));
    }

    @Test
    void cutHasNoBlendEq() {
        String fade = FadeInstructions.fadeToString(track(128, "8A", 70), track(128, "2B", 70));
        assertTrue(fade.startsWith("Quick cut"));
        assertFalse(fade.contains("halfway through the blend"));
    }

    private Track track(int bpm, String camelot, int energy) {
        return new Track("uri", "Song", "Artist", bpm, camelot, energy);
    }
}
