package automata;

import automata.compare.EquivalenceChecker;
import automata.convert.DfaMinimizer;
import automata.convert.SubsetConstruction;
import automata.convert.ThompsonBuilder;
import automata.model.FSA;
import automata.regex.RegexParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Exercises the full regex -> NFA -> DFA -> minimal DFA pipeline end to end. */
class PipelineTest {

    @Test
    void minimizationPreservesTheLanguage() {
        FSA nfa = new ThompsonBuilder().build(new RegexParser("a(b|c)*d|a(b|c)*e").parse());
        FSA dfa = new SubsetConstruction().determinize(nfa);
        FSA minimal = new DfaMinimizer().minimize(dfa);

        EquivalenceChecker checker = new EquivalenceChecker();
        assertTrue(checker.areEquivalent(nfa, dfa));
        assertTrue(checker.areEquivalent(dfa, minimal));
        assertTrue(minimal.states.size() <= dfa.states.size());
    }
}
