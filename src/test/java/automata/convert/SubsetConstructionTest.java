package automata.convert;

import automata.compare.EquivalenceChecker;
import automata.model.FSA;
import automata.model.FsaType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SubsetConstructionTest {

    @Test
    void determinizesAnNfaWithEpsilonAndMultipleDestinations() {
        FSA nfa = new FSA();
        nfa.type = FsaType.NON_DETERMINISTIC;
        nfa.states.addAll(java.util.List.of("p0", "p1", "p2", "p3"));
        nfa.alphabet.add("a");
        nfa.initialState = "p0";
        nfa.acceptingStates.add("p2");
        nfa.addTransition("p0", "a", "p1");
        nfa.addTransition("p0", "a", "p3");
        nfa.addTransition("p1", FSA.EPSILON, "p2");

        assertTrue(nfa.isNonDeterministic());

        FSA dfa = new SubsetConstruction().determinize(nfa);

        assertFalse(dfa.isNonDeterministic());
        assertTrue(new EquivalenceChecker().areEquivalent(nfa, dfa));
    }
}
