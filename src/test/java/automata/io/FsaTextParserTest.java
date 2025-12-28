package automata.io;

import automata.model.FSA;
import automata.model.FsaType;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FsaTextParserTest {

    @Test
    void parsesAWellFormedDfa() throws Exception {
        String text = """
                type=[deterministic]
                states=[a,b]
                alphabet=[0,1]
                initial=[a]
                accepting=[b]
                transitions=[a>0>a,a>1>b,b>0>a,b>1>b]
                """;

        FSA fsa = parse(text);

        assertEquals(FsaType.DETERMINISTIC, fsa.type);
        assertEquals("a", fsa.initialState);
        assertTrue(fsa.acceptingStates.contains("b"));
        assertTrue(fsa.hasTransition("a", "1", "b"));
        assertFalse(fsa.hasUnreachableStates());
    }

    @Test
    void rejectsUnknownInitialState() {
        String text = """
                type=[deterministic]
                states=[a,b]
                alphabet=[0]
                initial=[c]
                accepting=[b]
                transitions=[a>0>b]
                """;

        assertThrows(FsaFormatException.class, () -> parse(text));
    }

    @Test
    void rejectsMalformedBrackets() {
        String text = """
                type=[deterministic]
                states=[a,b,]
                alphabet=[0]
                initial=[a]
                accepting=[b]
                transitions=[a>0>b]
                """;

        assertThrows(FsaFormatException.class, () -> parse(text));
    }

    private FSA parse(String text) throws Exception {
        try (BufferedReader reader = new BufferedReader(new StringReader(text))) {
            return new FsaTextParser(reader).parse();
        }
    }
}
