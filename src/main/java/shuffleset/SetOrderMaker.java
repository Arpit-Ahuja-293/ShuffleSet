package shuffleset;

import java.util.ArrayList;

/**
 *   This program is a SetOrderMaker class that helps
 *   reorder input ArrayLists of type Track to maximize
 *   total transition score.
 *   @author Arpit Ahuja, CS193
 *   @version November 29, 2026
 **/

public class SetOrderMaker {
    /*
    * This method uses a greedy nearest neighbor approach from every starting track to
    * return a much higher transition total that can be made from the tracks. I chose a
    * greedy approach instead of trying every order because trying every order
    * would take n! iterations which is far too slow. Greedy can be thrown off by a bad
    * first pick, so it runs once from every starting track and keeps the best total.
    * The result is a strong order but isn't guaranteed to be the best possible one.
    **/
    public static ArrayList<Track> order(ArrayList<Track> tracks) {
        if (tracks.isEmpty()) {
            return new ArrayList<>();
        }
        ArrayList<Track> bestSet = null;
        int bestTotal = -1;

        for (int i = 0; i < tracks.size(); ++i) {
            ArrayList<Track> left = new ArrayList<>(tracks);
            ArrayList<Track> setlist = new ArrayList<>();
            setlist.add(left.remove(i));
            while (!left.isEmpty()) {
                Track last = setlist.get(setlist.size() - 1);
                int bestIndex = 0;
                int bestScore = -1;
                for (int j = 0; j < left.size(); ++j) {
                    int score = TransitionScore.score(last, left.get(j));
                    if (score > bestScore) {
                        bestScore = score;
                        bestIndex = j;
                    }
                }
                setlist.add(left.remove(bestIndex));
            }
            int total = total(setlist);

            if (total > bestTotal) {
                bestTotal = total;
                bestSet = setlist;
            }
        }
        return bestSet;
    }

    /*
    * Adds up the transition score of every neighbouring pair in a list of tracks, in order.
    * Main and OutputWriter use it to compare the set's total before and after reordering.
    **/
    public static int total(ArrayList<Track> tracks) {
        int sum = 0;
        for (int i = 0; i < tracks.size() - 1; ++i) {
            sum += TransitionScore.score(tracks.get(i), tracks.get(i + 1));
        }
        return sum;
    }
}
