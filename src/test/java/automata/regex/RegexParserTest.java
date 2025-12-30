package automata.regex;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegexParserTest {

    @Test
    void parsesLiteralsConcatenationUnionAndStar() {
        RegexNode node = new RegexParser("a(b|c)*").parse();
        assertTrue(node instanceof RegexNode.Concat);
    }

    @Test
    void parsesEmptyPatternAsEpsilon() {
        RegexNode node = new RegexParser("").parse();
        assertTrue(node instanceof RegexNode.Epsilon);
    }

    @Test
    void acceptsWellFormedPatterns() {
        assertDoesNotThrow(() -> new RegexParser("a|b").parse());
        assertDoesNotThrow(() -> new RegexParser("(a|b)*c").parse());
        assertDoesNotThrow(() -> new RegexParser("a**").parse());
    }

    @Test
    void rejectsUnbalancedParentheses() {
        assertThrows(RegexParseException.class, () -> new RegexParser("(ab").parse());
    }

    @Test
    void rejectsUnexpectedClosingParenthesis() {
        assertThrows(RegexParseException.class, () -> new RegexParser("ab)").parse());
    }
}
