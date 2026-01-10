package automata.convert;

import automata.model.FSA;
import automata.model.FsaType;
import org.junit.jupiter.api.Test;

import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KleeneRegexBuilderTest {

    @Test
    void buildsARegexEquivalentToTheAutomaton() {
        // Accepts binary strings ending in "1".
        FSA dfa = new FSA();
        dfa.type = FsaType.DETERMINISTIC;
        dfa.states.add("a");
        dfa.states.add("b");
        dfa.alphabet.add("0");
        dfa.alphabet.add("1");
        dfa.initialState = "a";
        dfa.acceptingStates.add("b");
        dfa.addTransition("a", "0", "a");
        dfa.addTransition("a", "1", "b");
        dfa.addTransition("b", "0", "a");
        dfa.addTransition("b", "1", "b");

        String regex = new KleeneRegexBuilder().build(dfa);
        Pattern pattern = Pattern.compile(toJavaRegex(regex));

        assertTrue(pattern.matcher("1").matches());
        assertTrue(pattern.matcher("01").matches());
        assertTrue(pattern.matcher("0001101").matches());
        assertFalse(pattern.matcher("0").matches());
        assertFalse(pattern.matcher("").matches());
        assertFalse(pattern.matcher("10").matches());
    }

    private String toJavaRegex(String kleeneRegex) {
        return kleeneRegex.replace(FSA.EPSILON, "");
    }
}
