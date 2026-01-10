package automata.convert;

import automata.model.FSA;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Converts an automaton into an equivalent regular expression using the state elimination
 * method (Kleene's theorem): R_ij^k = R_ik^(k-1) (R_kk^(k-1))* R_kj^(k-1) | R_ij^(k-1).
 * Works on both NFAs and DFAs.
 */
public class KleeneRegexBuilder {

    public String build(FSA fsa) {
        List<String> states = fsa.sortedStates();
        int size = states.size();

        String[][][] r = new String[size + 1][size][size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                r[0][i][j] = directPath(fsa, states, i, j);
            }
        }

        for (int k = 1; k <= size; k++) {
            for (int i = 0; i < size; i++) {
                for (int j = 0; j < size; j++) {
                    String rik = r[k - 1][i][k - 1];
                    String rkk = r[k - 1][k - 1][k - 1];
                    String rkj = r[k - 1][k - 1][j];
                    String rij = r[k - 1][i][j];
                    r[k][i][j] = "(" + rik + rkk + "*" + rkj + "|" + rij + ")";
                }
            }
        }

        int initialIndex = states.indexOf(fsa.initialState);
        List<String> terms = new ArrayList<>();
        for (String accepting : fsa.sortedAcceptingStates()) {
            int j = states.indexOf(accepting);
            if (j != -1) {
                terms.add(r[size][initialIndex][j]);
            }
        }

        if (terms.isEmpty()) return "({})";
        return String.join("|", terms);
    }

    private String directPath(FSA fsa, List<String> states, int i, int j) {
        String from = states.get(i);
        String to = states.get(j);

        List<String> symbols = new ArrayList<>();
        Map<String, Set<String>> paths = fsa.transitions.getOrDefault(from, Collections.emptyMap());
        for (Map.Entry<String, Set<String>> entry : paths.entrySet()) {
            if (entry.getValue().contains(to)) {
                symbols.add(entry.getKey());
            }
        }
        if (i == j && !symbols.contains(FSA.EPSILON)) {
            symbols.add(FSA.EPSILON);
        }
        if (symbols.isEmpty()) return "({})";

        if (symbols.remove(FSA.EPSILON)) {
            symbols.add(FSA.EPSILON);
        }
        return "(" + String.join("|", symbols) + ")";
    }
}
