package automata;

import automata.convert.ThompsonBuilder;
import automata.io.FsaTextWriter;
import automata.model.FSA;
import automata.regex.RegexParser;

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
                case "nfa" -> runNfa(requireArg(args, 1, "a regex pattern"));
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

    private static void runNfa(String pattern) {
        var ast = new RegexParser(pattern).parse();
        FSA nfa = new ThompsonBuilder().build(ast);
        System.out.print(FsaTextWriter.write(nfa));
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
                  nfa <pattern>                Build an NFA from a regex pattern (Thompson construction)
                """);
    }
}
