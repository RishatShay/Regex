package automata.compare;

import automata.convert.SubsetConstruction;
import automata.model.FSA;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;

/**
 * Checks whether two automata (NFA or DFA, over possibly different alphabets) accept the
 * same language. Both automata are first determinized, then compared with a synchronized
 * BFS over pairs of states, treating a missing transition as a move to an implicit dead state.
 */
public class EquivalenceChecker {
    private static final String DEAD = "\u2205";

    public boolean areEquivalent(FSA a, FSA b) {
        FSA dfaA = new SubsetConstruction().determinize(a);
        FSA dfaB = new SubsetConstruction().determinize(b);

        Set<String> alphabet = new HashSet<>(dfaA.alphabet);
        alphabet.addAll(dfaB.alphabet);

        Set<String> visited = new HashSet<>();
        Queue<String[]> queue = new LinkedList<>();

        String[] start = {dfaA.initialState, dfaB.initialState};
        queue.add(start);
        visited.add(pairKey(start));

        while (!queue.isEmpty()) {
            String[] pair = queue.poll();
            if (isAccepting(dfaA, pair[0]) != isAccepting(dfaB, pair[1])) {
                return false;
            }
            for (String symbol : alphabet) {
                String[] next = {step(dfaA, pair[0], symbol), step(dfaB, pair[1], symbol)};
                if (visited.add(pairKey(next))) {
                    queue.add(next);
                }
            }
        }
        return true;
    }

    private boolean isAccepting(FSA dfa, String state) {
        return !state.equals(DEAD) && dfa.isAccepting(state);
    }

    private String step(FSA dfa, String state, String symbol) {
        if (state.equals(DEAD)) return DEAD;
        Set<String> to = dfa.destinations(state, symbol);
        return to.isEmpty() ? DEAD : to.iterator().next();
    }

    private String pairKey(String[] pair) {
        return pair[0] + "|" + pair[1];
    }
}
