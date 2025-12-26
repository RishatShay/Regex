package automata.model;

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
 * A finite state automaton, deterministic or not.
 * Transitions are stored as: from state -> symbol -> set of reachable states.
 * The symbol "eps" is reserved for epsilon transitions.
 */
public class FSA {
    public static final String EPSILON = "eps";

    public FsaType type;
    public Set<String> states = new HashSet<>();
    public Set<String> alphabet = new HashSet<>();
    public String initialState;
    public Set<String> acceptingStates = new HashSet<>();
    public Map<String, Map<String, Set<String>>> transitions = new LinkedHashMap<>();

    public void addTransition(String from, String symbol, String to) {
        transitions.computeIfAbsent(from, k -> new LinkedHashMap<>())
                .computeIfAbsent(symbol, k -> new HashSet<>())
                .add(to);
    }

    public boolean hasTransition(String from, String symbol, String to) {
        Map<String, Set<String>> bySymbol = transitions.get(from);
        if (bySymbol == null) return false;
        Set<String> destinations = bySymbol.get(symbol);
        return destinations != null && destinations.contains(to);
    }

    public Set<String> destinations(String from, String symbol) {
        Map<String, Set<String>> bySymbol = transitions.get(from);
        if (bySymbol == null) return Collections.emptySet();
        return bySymbol.getOrDefault(symbol, Collections.emptySet());
    }

    public List<String> sortedStates() {
        List<String> sorted = new ArrayList<>(states);
        Collections.sort(sorted);
        return sorted;
    }

    public List<String> sortedAcceptingStates() {
        List<String> sorted = new ArrayList<>(acceptingStates);
        Collections.sort(sorted);
        return sorted;
    }

    /** True if the automaton has epsilon transitions or a state with two transitions on the same symbol. */
    public boolean isNonDeterministic() {
        for (Map<String, Set<String>> bySymbol : transitions.values()) {
            for (Map.Entry<String, Set<String>> entry : bySymbol.entrySet()) {
                if (entry.getKey().equals(EPSILON) || entry.getValue().size() > 1) {
                    return true;
                }
            }
        }
        return false;
    }

    /** True if some state cannot be reached from the initial state. */
    public boolean hasUnreachableStates() {
        Set<String> reachable = new HashSet<>();
        Queue<String> queue = new LinkedList<>();
        reachable.add(initialState);
        queue.add(initialState);

        while (!queue.isEmpty()) {
            String current = queue.poll();
            Map<String, Set<String>> bySymbol = transitions.get(current);
            if (bySymbol == null) continue;
            for (Set<String> nextStates : bySymbol.values()) {
                for (String next : nextStates) {
                    if (reachable.add(next)) {
                        queue.add(next);
                    }
                }
            }
        }
        return reachable.size() < states.size();
    }

    public boolean isAccepting(String state) {
        return acceptingStates.contains(state);
    }
}
