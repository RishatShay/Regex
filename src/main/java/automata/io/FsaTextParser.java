package automata.io;

import automata.model.FSA;
import automata.model.FsaType;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.HashSet;
import java.util.Set;

/**
 * Reads an FSA description written in the following text format:
 *
 * type=[deterministic]
 * states=[a,b,c]
 * alphabet=[0,1]
 * initial=[a]
 * accepting=[c]
 * transitions=[a>0>a,a>1>b,b>1>c]
 */
public class FsaTextParser {
    private final BufferedReader reader;

    public FsaTextParser(BufferedReader reader) {
        this.reader = reader;
    }

    /** Convenience method for parsing straight from any Reader (a file, a string, stdin...). */
    public static FSA parse(Reader source) throws FsaFormatException, IOException {
        try (BufferedReader reader = new BufferedReader(source)) {
            return new FsaTextParser(reader).parse();
        }
    }

    public FSA parse() throws FsaFormatException, IOException {
        FSA fsa = new FSA();
        fsa.type = parseType(nextLine());
        fsa.states = parseStates(nextLine());
        fsa.alphabet = parseAlphabet(nextLine(), fsa.type);
        fsa.initialState = parseInitial(nextLine(), fsa.states);
        fsa.acceptingStates = parseAccepting(nextLine(), fsa.states);
        parseTransitions(nextLine(), fsa);
        return fsa;
    }

    private String nextLine() throws IOException, FsaFormatException {
        String line = reader.readLine();
        if (line == null) {
            throw new FsaFormatException("Input is malformed.");
        }
        return line.strip();
    }

    private FsaType parseType(String line) throws FsaFormatException {
        switch (line) {
            case "type=[deterministic]": return FsaType.DETERMINISTIC;
            case "type=[non-deterministic]": return FsaType.NON_DETERMINISTIC;
            default: throw new FsaFormatException("Input is malformed.");
        }
    }

    private Set<String> parseStates(String line) throws FsaFormatException {
        Set<String> result = new HashSet<>();
        for (String state : bracketContent(line, "states=[")) {
            if (!state.matches("[a-zA-Z0-9_]+")) {
                throw new FsaFormatException("Input is malformed.");
            }
            result.add(state);
        }
        return result;
    }

    private Set<String> parseAlphabet(String line, FsaType type) throws FsaFormatException {
        Set<String> result = new HashSet<>();
        for (String symbol : bracketContent(line, "alphabet=[")) {
            if (!symbol.matches("[a-zA-Z0-9_]+")) {
                throw new FsaFormatException("Input is malformed.");
            }
            if (symbol.equals(FSA.EPSILON) && type == FsaType.DETERMINISTIC) {
                throw new FsaFormatException("FSA is non-deterministic.");
            }
            result.add(symbol);
        }
        return result;
    }

    private String parseInitial(String line, Set<String> declaredStates) throws FsaFormatException {
        if (!line.startsWith("initial=[") || !line.endsWith("]") || line.endsWith(",]")) {
            throw new FsaFormatException("Input is malformed.");
        }
        String initial = line.substring(line.indexOf('[') + 1, line.indexOf(']'));
        if (!initial.matches("[a-zA-Z0-9_,]*")) {
            throw new FsaFormatException("Input is malformed.");
        } else if (initial.isEmpty()) {
            throw new FsaFormatException("Initial state is not defined.");
        } else if (!declaredStates.contains(initial)) {
            throw new FsaFormatException("A state '" + initial + "' is not in the set of states.");
        }
        return initial;
    }

    private Set<String> parseAccepting(String line, Set<String> declaredStates) throws FsaFormatException {
        Set<String> result = new HashSet<>();
        if (!line.startsWith("accepting=[") || !line.endsWith("]") || line.endsWith(",]")) {
            throw new FsaFormatException("Input is malformed.");
        }
        String content = line.substring(line.indexOf('[') + 1, line.indexOf(']'));
        for (String state : content.split(",")) {
            state = state.trim();
            if (!state.matches("[a-zA-Z0-9_]*")) {
                throw new FsaFormatException("Input is malformed.");
            } else if (state.isEmpty()) {
                throw new FsaFormatException("Set of accepting states is empty.");
            } else if (!declaredStates.contains(state)) {
                throw new FsaFormatException("A state '" + state + "' is not in the set of states.");
            }
            result.add(state);
        }
        return result;
    }

    private void parseTransitions(String line, FSA fsa) throws FsaFormatException {
        if (!line.startsWith("transitions=[") || !line.endsWith("]") || line.endsWith(",]")) {
            throw new FsaFormatException("Input is malformed.");
        }
        String content = line.substring(line.indexOf('[') + 1, line.indexOf(']'));
        if (content.isEmpty()) return;

        for (String transition : content.split(",")) {
            if (!transition.matches("[a-zA-Z0-9_>]+")) {
                throw new FsaFormatException("Input is malformed.");
            }
            String[] parts = transition.split(">");
            if (parts.length != 3) {
                throw new FsaFormatException("Input is malformed.");
            }
            String from = parts[0];
            String symbol = parts[1];
            String to = parts[2];

            if (!fsa.states.contains(from)) {
                throw new FsaFormatException("A state '" + from + "' is not in the set of states.");
            } else if (!fsa.alphabet.contains(symbol)) {
                throw new FsaFormatException("A transition symbol '" + symbol + "' is not in the alphabet.");
            } else if (!fsa.states.contains(to)) {
                throw new FsaFormatException("A state '" + to + "' is not in the set of states.");
            } else if (fsa.hasTransition(from, symbol, to)) {
                throw new FsaFormatException("Input is malformed.");
            }
            fsa.addTransition(from, symbol, to);
        }
    }

    private String[] bracketContent(String line, String prefix) throws FsaFormatException {
        if (!line.startsWith(prefix) || !line.endsWith("]") || line.endsWith(",]")) {
            throw new FsaFormatException("Input is malformed.");
        }
        String content = line.substring(line.indexOf('[') + 1, line.indexOf(']'));
        String[] items = content.split(",");
        for (int i = 0; i < items.length; i++) {
            items[i] = items[i].trim();
        }
        return items;
    }
}
