package automata.compare;

import automata.convert.ThompsonBuilder;
import automata.model.FSA;
import automata.regex.RegexParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EquivalenceCheckerTest {

    @Test
    void recognizesEquivalentRegexes() {
        assertTrue(equivalent("a|a", "a"));
        assertTrue(equivalent("(a|b)*", "a*(ba*)*"));
        assertTrue(equivalent("a(b|c)*", "ab*(cb*)*"));
    }

    @Test
    void recognizesNonEquivalentRegexes() {
        assertFalse(equivalent("a", "b"));
        assertFalse(equivalent("a*", "aa*"));
    }

    private boolean equivalent(String pattern1, String pattern2) {
        FSA nfa1 = new ThompsonBuilder().build(new RegexParser(pattern1).parse());
        FSA nfa2 = new ThompsonBuilder().build(new RegexParser(pattern2).parse());
        return new EquivalenceChecker().areEquivalent(nfa1, nfa2);
    }
}
