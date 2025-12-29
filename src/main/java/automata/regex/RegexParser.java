package automata.regex;

/**
 * Recursive descent parser for a small regex grammar:
 *
 * expr    := term ('|' term)*
 * term    := factor*
 * factor  := atom '*'*
 * atom    := '(' expr ')' | LITERAL
 *
 * A LITERAL is a single letter, digit or underscore. An empty term parses as epsilon.
 */
public class RegexParser {
    private final String pattern;
    private int pos;

    public RegexParser(String pattern) {
        this.pattern = pattern;
        this.pos = 0;
    }

    public RegexNode parse() {
        RegexNode node = parseExpr();
        if (pos != pattern.length()) {
            throw new RegexParseException("Unexpected character '" + pattern.charAt(pos) + "' at position " + pos);
        }
        return node;
    }

    private RegexNode parseExpr() {
        RegexNode node = parseTerm();
        while (peek() == '|') {
            pos++;
            node = new RegexNode.Union(node, parseTerm());
        }
        return node;
    }

    private RegexNode parseTerm() {
        RegexNode node = null;
        while (peek() != '\0' && peek() != '|' && peek() != ')') {
            RegexNode factor = parseFactor();
            node = (node == null) ? factor : new RegexNode.Concat(node, factor);
        }
        return (node == null) ? new RegexNode.Epsilon() : node;
    }

    private RegexNode parseFactor() {
        RegexNode node = parseAtom();
        while (peek() == '*') {
            pos++;
            node = new RegexNode.Star(node);
        }
        return node;
    }

    private RegexNode parseAtom() {
        char c = peek();
        if (c == '(') {
            pos++;
            RegexNode node = parseExpr();
            if (peek() != ')') {
                throw new RegexParseException("Expected ')' at position " + pos);
            }
            pos++;
            return node;
        }
        if (Character.isLetterOrDigit(c) || c == '_') {
            pos++;
            return new RegexNode.Literal(c);
        }
        throw new RegexParseException("Unexpected character '" + c + "' at position " + pos);
    }

    private char peek() {
        return pos < pattern.length() ? pattern.charAt(pos) : '\0';
    }
}
