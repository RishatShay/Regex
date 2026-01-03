package automata.convert;

import automata.model.FSA;
import automata.model.FsaType;
import automata.regex.RegexNode;

/** Builds an NFA from a regex AST using Thompson's construction. */
public class ThompsonBuilder {
    private final FSA fsa = new FSA();
    private int nextStateId = 0;

    public FSA build(RegexNode root) {
        fsa.type = FsaType.NON_DETERMINISTIC;
        Fragment fragment = buildFragment(root);
        fsa.initialState = fragment.start;
        fsa.acceptingStates.add(fragment.accept);
        return fsa;
    }

    private Fragment buildFragment(RegexNode node) {
        if (node instanceof RegexNode.Epsilon) {
            return buildEpsilon();
        } else if (node instanceof RegexNode.Literal literal) {
            return buildLiteral(literal.symbol);
        } else if (node instanceof RegexNode.Concat concat) {
            return buildConcat(concat);
        } else if (node instanceof RegexNode.Union union) {
            return buildUnion(union);
        } else if (node instanceof RegexNode.Star star) {
            return buildStar(star);
        }
        throw new IllegalArgumentException("Unknown regex node: " + node.getClass());
    }

    private Fragment buildEpsilon() {
        String start = newState();
        String accept = newState();
        addEpsilon(start, accept);
        return new Fragment(start, accept);
    }

    private Fragment buildLiteral(char symbol) {
        String start = newState();
        String accept = newState();
        fsa.alphabet.add(String.valueOf(symbol));
        fsa.addTransition(start, String.valueOf(symbol), accept);
        return new Fragment(start, accept);
    }

    private Fragment buildConcat(RegexNode.Concat node) {
        Fragment left = buildFragment(node.left);
        Fragment right = buildFragment(node.right);
        addEpsilon(left.accept, right.start);
        return new Fragment(left.start, right.accept);
    }

    private Fragment buildUnion(RegexNode.Union node) {
        Fragment left = buildFragment(node.left);
        Fragment right = buildFragment(node.right);
        String start = newState();
        String accept = newState();
        addEpsilon(start, left.start);
        addEpsilon(start, right.start);
        addEpsilon(left.accept, accept);
        addEpsilon(right.accept, accept);
        return new Fragment(start, accept);
    }

    private Fragment buildStar(RegexNode.Star node) {
        Fragment inner = buildFragment(node.inner);
        String start = newState();
        String accept = newState();
        addEpsilon(start, inner.start);
        addEpsilon(start, accept);
        addEpsilon(inner.accept, inner.start);
        addEpsilon(inner.accept, accept);
        return new Fragment(start, accept);
    }

    private void addEpsilon(String from, String to) {
        fsa.alphabet.add(FSA.EPSILON);
        fsa.addTransition(from, FSA.EPSILON, to);
    }

    private String newState() {
        String state = "q" + nextStateId++;
        fsa.states.add(state);
        return state;
    }

    private record Fragment(String start, String accept) {
    }
}
