package automata.convert;

import automata.model.FSA;
import automata.model.FsaType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/**
 * Minimizes a DFA using Moore's partition refinement algorithm.
 * Missing transitions are treated as going to an implicit dead (rejecting) state,
 * so the algorithm also works on partial DFAs.
 */
public class DfaMinimizer {
    private static final String DEAD = "\u2205";

    public FSA minimize(FSA dfa) {
        List<String> alphabet = sorted(dfa.alphabet);
        Set<String> allStates = new HashSet<>(dfa.states);
        if (usesDead(dfa, alphabet)) {
            allStates.add(DEAD);
        }

        Map<String, Integer> group = initialPartition(dfa, allStates);
        while (true) {
            Map<String, Integer> refined = refine(dfa, alphabet, allStates, group);
            if (refined.equals(group)) break;
            group = refined;
        }

        return buildMinimized(dfa, alphabet, group);
    }

    private boolean usesDead(FSA dfa, List<String> alphabet) {
        for (String state : dfa.states) {
            for (String symbol : alphabet) {
                if (dfa.destinations(state, symbol).isEmpty()) return true;
            }
        }
        return false;
    }

    private Map<String, Integer> initialPartition(FSA dfa, Set<String> allStates) {
        Map<String, Integer> group = new HashMap<>();
        for (String state : allStates) {
            group.put(state, dfa.isAccepting(state) ? 0 : 1);
        }
        return group;
    }

    private String destinationOf(FSA dfa, String state, String symbol) {
        if (state.equals(DEAD)) return DEAD;
        Set<String> to = dfa.destinations(state, symbol);
        return to.isEmpty() ? DEAD : to.iterator().next();
    }

    private Map<String, Integer> refine(FSA dfa, List<String> alphabet, Set<String> allStates, Map<String, Integer> group) {
        Map<List<Integer>, Integer> idBySignature = new LinkedHashMap<>();
        Map<String, Integer> nextGroup = new HashMap<>();

        List<String> orderedStates = new ArrayList<>(allStates);
        Collections.sort(orderedStates);

        for (String state : orderedStates) {
            List<Integer> signature = new ArrayList<>();
            signature.add(group.get(state));
            for (String symbol : alphabet) {
                signature.add(group.get(destinationOf(dfa, state, symbol)));
            }
            int id = idBySignature.computeIfAbsent(signature, s -> idBySignature.size());
            nextGroup.put(state, id);
        }
        return nextGroup;
    }

    private FSA buildMinimized(FSA dfa, List<String> alphabet, Map<String, Integer> group) {
        Map<Integer, String> representative = new HashMap<>();
        for (Map.Entry<String, Integer> entry : group.entrySet()) {
            representative.putIfAbsent(entry.getValue(), entry.getKey());
        }

        FSA result = new FSA();
        result.type = FsaType.DETERMINISTIC;
        result.alphabet = new HashSet<>(dfa.alphabet);

        int deadGroup = group.getOrDefault(DEAD, -1);
        Map<Integer, String> nameOf = new HashMap<>();
        Queue<Integer> queue = new LinkedList<>();

        int initialGroup = group.get(dfa.initialState);
        addGroup(result, nameOf, initialGroup, dfa.isAccepting(representative.get(initialGroup)));
        queue.add(initialGroup);

        while (!queue.isEmpty()) {
            int g = queue.poll();
            String fromName = nameOf.get(g);
            String stateInGroup = representative.get(g);

            for (String symbol : alphabet) {
                String to = destinationOf(dfa, stateInGroup, symbol);
                int toGroup = group.get(to);
                if (toGroup == deadGroup) continue;

                if (!nameOf.containsKey(toGroup)) {
                    addGroup(result, nameOf, toGroup, dfa.isAccepting(representative.get(toGroup)));
                    queue.add(toGroup);
                }
                result.addTransition(fromName, symbol, nameOf.get(toGroup));
            }
        }
        return result;
    }

    private void addGroup(FSA result, Map<Integer, String> nameOf, int group, boolean accepting) {
        String name = "m" + nameOf.size();
        nameOf.put(group, name);
        result.states.add(name);
        if (result.initialState == null) {
            result.initialState = name;
        }
        if (accepting) {
            result.acceptingStates.add(name);
        }
    }

    private List<String> sorted(Set<String> items) {
        List<String> result = new ArrayList<>(items);
        Collections.sort(result);
        return result;
    }
}
