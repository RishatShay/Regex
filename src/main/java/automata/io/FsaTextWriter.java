package automata.io;

import automata.model.FSA;
import automata.model.FsaType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Writes an FSA back into the same text format that {@link FsaTextParser} reads. */
public class FsaTextWriter {

    public static String write(FSA fsa) {
        StringBuilder out = new StringBuilder();
        out.append("type=[").append(fsa.type == FsaType.DETERMINISTIC ? "deterministic" : "non-deterministic").append("]\n");
        out.append("states=[").append(String.join(",", fsa.sortedStates())).append("]\n");
        out.append("alphabet=[").append(String.join(",", sorted(fsa.alphabet))).append("]\n");
        out.append("initial=[").append(fsa.initialState).append("]\n");
        out.append("accepting=[").append(String.join(",", fsa.sortedAcceptingStates())).append("]\n");
        out.append("transitions=[").append(String.join(",", transitionList(fsa))).append("]\n");
        return out.toString();
    }

    private static List<String> transitionList(FSA fsa) {
        List<String> result = new ArrayList<>();
        for (String from : fsa.sortedStates()) {
            Map<String, Set<String>> bySymbol = fsa.transitions.get(from);
            if (bySymbol == null) continue;
            for (String symbol : sorted(bySymbol.keySet())) {
                for (String to : sorted(bySymbol.get(symbol))) {
                    result.add(from + ">" + symbol + ">" + to);
                }
            }
        }
        return result;
    }

    private static List<String> sorted(Set<String> items) {
        List<String> result = new ArrayList<>(items);
        result.sort(String::compareTo);
        return result;
    }
}
