package automata;

import automata.compare.EquivalenceChecker;
import automata.convert.DfaMinimizer;
import automata.convert.KleeneRegexBuilder;
import automata.convert.SubsetConstruction;
import automata.convert.ThompsonBuilder;
import automata.io.FsaTextParser;
import automata.io.FsaTextWriter;
import automata.model.FSA;
import automata.regex.RegexParser;
import automata.web.WebServer;

import java.io.FileReader;
import java.io.InputStreamReader;

/**
 * Command line entry point for the automata toolkit.
 * Run without arguments to see the list of available commands.
 */
public class Main {

    public static void main(String[] args) {
        try {
            if (args.length == 0) {
                printUsage();
                return;
            }
            switch (args[0]) {
                case "regex" -> runRegex();
                case "nfa" -> runNfa(requireArg(args, 1, "a regex pattern"));
                case "dfa" -> runDfa();
                case "minimize" -> runMinimize();
                case "equivalent" -> runEquivalent(requireArg(args, 1, "the first file"), requireArg(args, 2, "the second file"));
                case "serve" -> runServe(args);
                default -> {
                    System.err.println("Unknown command: " + args[0]);
                    printUsage();
                    System.exit(1);
                }
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }

    private static void runRegex() throws Exception {
        FSA fsa = readFsa(new InputStreamReader(System.in));
        if (fsa.isNonDeterministic()) {
            System.out.println("FSA is non-deterministic.");
            return;
        }
        if (fsa.hasUnreachableStates()) {
            System.out.println("Some states are disjoint.");
            return;
        }
        System.out.println(new KleeneRegexBuilder().build(fsa));
    }

    private static void runNfa(String pattern) {
        var ast = new RegexParser(pattern).parse();
        FSA nfa = new ThompsonBuilder().build(ast);
        System.out.print(FsaTextWriter.write(nfa));
    }

    private static void runDfa() throws Exception {
        FSA fsa = readFsa(new InputStreamReader(System.in));
        FSA dfa = new SubsetConstruction().determinize(fsa);
        System.out.print(FsaTextWriter.write(dfa));
    }

    private static void runMinimize() throws Exception {
        FSA fsa = readFsa(new InputStreamReader(System.in));
        FSA dfa = fsa.isNonDeterministic() ? new SubsetConstruction().determinize(fsa) : fsa;
        FSA minimal = new DfaMinimizer().minimize(dfa);
        System.out.print(FsaTextWriter.write(minimal));
    }

    private static void runEquivalent(String firstFile, String secondFile) throws Exception {
        FSA a = readFsa(new FileReader(firstFile));
        FSA b = readFsa(new FileReader(secondFile));
        boolean equivalent = new EquivalenceChecker().areEquivalent(a, b);
        System.out.println(equivalent ? "Equivalent." : "Not equivalent.");
    }

    private static void runServe(String[] args) throws Exception {
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 8080;
        WebServer.start(port);
        System.out.println("Web UI running at http://localhost:" + port);
    }

    private static FSA readFsa(java.io.Reader source) throws Exception {
        return FsaTextParser.parse(source);
    }

    private static String requireArg(String[] args, int index, String description) {
        if (index >= args.length) {
            throw new IllegalArgumentException("Missing argument: " + description);
        }
        return args[index];
    }

    private static void printUsage() {
        System.out.println("""
                Usage: automata-toolkit <command> [arguments]

                Commands:
                  regex                        Read an FSA from stdin, print an equivalent regex
                  nfa <pattern>                Build an NFA from a regex pattern (Thompson construction)
                  dfa                          Read an NFA/DFA from stdin, print the determinized DFA
                  minimize                     Read an NFA/DFA from stdin, print the minimal DFA
                  equivalent <file1> <file2>   Check whether two automata accept the same language
                  serve [port]                 Start the web UI (default port 8080)
                """);
    }
}
