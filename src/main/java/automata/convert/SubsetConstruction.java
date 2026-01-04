package automata.convert;

import automata.model.FSA;
import automata.model.FsaType;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/** Turns an NFA into an equivalent DFA using the standard subset construction. */
public class SubsetConstruction {

    public FSA determinize(FSA nfa) {
        FSA dfa = new FSA();
        dfa.type = FsaType.DETERMINISTIC;
        dfa.alphabet = new HashSet<>(nfa.alphabet);
        dfa.alphabet.remove(FSA.EPSILON);

        Map<Set<String>, String> nameOf = new HashMap<>();
        Queue<Set<String>> queue = new LinkedList<>();

        Set<String> startSubset = epsilonClosure(nfa, Set.of(nfa.initialState));
        dfa.initialState = nameFor(startSubset, nameOf);
        dfa.states.add(dfa.initialState);
        markAcceptingIfNeeded(dfa, nfa, startSubset, dfa.initialState);
        queue.add(startSubset);

        while (!queue.isEmpty()) {
            Set<String> subset = queue.poll();
            String fromName = nameOf.get(subset);

            for (String symbol : dfa.alphabet) {
                Set<String> moved = new HashSet<>();
                for (String state : subset) {
                    moved.addAll(nfa.destinations(state, symbol));
                }
                if (moved.isEmpty()) continue;

                Set<String> nextSubset = epsilonClosure(nfa, moved);
                boolean isNew = !nameOf.containsKey(nextSubset);
                String toName = nameFor(nextSubset, nameOf);
                if (isNew) {
                    dfa.states.add(toName);
                    markAcceptingIfNeeded(dfa, nfa, nextSubset, toName);
                    queue.add(nextSubset);
                }
                dfa.addTransition(fromName, symbol, toName);
            }
        }
        return dfa;
    }

    private Set<String> epsilonClosure(FSA nfa, Set<String> from) {
        Set<String> closure = new HashSet<>(from);
        Queue<String> queue = new LinkedList<>(from);
        while (!queue.isEmpty()) {
            String state = queue.poll();
            for (String next : nfa.destinations(state, FSA.EPSILON)) {
                if (closure.add(next)) {
                    queue.add(next);
                }
            }
        }
        return closure;
    }

    private void markAcceptingIfNeeded(FSA dfa, FSA nfa, Set<String> subset, String name) {
        for (String state : subset) {
            if (nfa.isAccepting(state)) {
                dfa.acceptingStates.add(name);
                return;
            }
        }
    }

    private String nameFor(Set<String> subset, Map<Set<String>, String> nameOf) {
        return nameOf.computeIfAbsent(subset, s -> "s" + nameOf.size());
    }
}
