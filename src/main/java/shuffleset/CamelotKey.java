package shuffleset;

/**
 * CamelotKey class that finds how well two songs' musical keys mix using two public
 * methods. Score returns the mix score between the two, and the tip method uses this
 * score to return an appropriate tip for the DJ.
 *   @author Arpit Ahuja, CS180
 *   @version November 29, 2026
 **/

public class CamelotKey {

    public static int score(Track a, Track b) {
        int numberA = a.getCamelotNumber();
        int numberB = b.getCamelotNumber();
        char letterA = a.getCamelotLetter();
        char letterB = b.getCamelotLetter();

        int difference = Math.abs(numberA - numberB);
        if(difference > 6) { // going the short way keeps the gap at 6 or less
            difference = 12 - difference;
        }

        boolean matchingLetters = (letterA == letterB);
        int steps = stepUp(a, b);
        // diagonal mixing only counts the standard move, one step up from minor to major (8A -> 9B),
        // and its reverse (9B -> 8A); the other diagonals are treated as clashes
        boolean diagonal = (letterA == 'A' && letterB == 'B' && steps == 1) || (letterA == 'B' && letterB == 'A' && steps == 11);

        if (difference == 0 && matchingLetters) return 100;
        else if (difference == 1 && matchingLetters) return 80;
        else if (difference == 0) return 80;
        else if (difference == 2 && matchingLetters) return 50;
        else if (diagonal) return 30;
        else return 0;
    }

    public static String tip(Track a, Track b) {
        int val = score(a, b);
        String clashTip = "Key clash - quick cut or mix on a drum break";
        String diagonalTip ="Diagonal - short blend, transition quickly";
        String energyBoost = "Energy lift - use a shorter blend";
        String energyDrop = "Energy drop - use a shorter blend";
        String minorToMajor = "Mood shift minor to major - blend on a quiet section";
        String majorToMinor = "Mood shift major to minor - blend on a quiet section";
        String neighbor = "Smooth - blend over 16-32 bars";
        String sameKey = "Perfect match - long blend works";

        if(val == 0) {
            return clashTip;
        } else if(val == 30) {
            return diagonalTip;
        } else if(val == 50) {
            if(stepUp(a, b) == 2) {
                return energyBoost;
            } else {
                return energyDrop;
            }
        } else if(val == 80) {
            if(a.getCamelotLetter() == b.getCamelotLetter()) {
                return neighbor;
            } else if(a.getCamelotLetter() == 'A') {
                return minorToMajor;
            } else {
                return majorToMinor;
            }
        } else if(val == 100) {
            return sameKey;
        } else {
            throw new IllegalStateException("Unexpected Score " + val);
        }
    }

    // how many steps clockwise from a's number to b's on the wheel (12 -> 1 is one step);
    // the + 12 keeps it positive, since Java's % can return a negative number
    private static int stepUp(Track a, Track b) {
        return (b.getCamelotNumber() - a.getCamelotNumber() + 12) % 12;
    }
}
