package automata.convert;

import automata.compare.EquivalenceChecker;
import automata.model.FSA;
import automata.model.FsaType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DfaMinimizerTest {

    @Test
    void mergesEquivalentStates() {
        // s1 and s2 are both accepting dead ends, so they behave identically and should merge.
        FSA dfa = new FSA();
        dfa.type = FsaType.DETERMINISTIC;
        dfa.states.addAll(java.util.List.of("s0", "s1", "s2"));
        dfa.alphabet.addAll(java.util.List.of("a", "b"));
        dfa.initialState = "s0";
        dfa.acceptingStates.addAll(java.util.List.of("s1", "s2"));
        dfa.addTransition("s0", "a", "s1");
        dfa.addTransition("s0", "b", "s2");

        FSA minimal = new DfaMinimizer().minimize(dfa);

        assertEquals(2, minimal.states.size());
        assertTrue(new EquivalenceChecker().areEquivalent(dfa, minimal));
    }
}
