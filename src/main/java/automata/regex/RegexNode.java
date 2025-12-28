package automata.regex;

/** Abstract syntax tree for a regular expression built of literals, concatenation, union and star. */
public abstract class RegexNode {

    public static final class Epsilon extends RegexNode {
    }

    public static final class Literal extends RegexNode {
        public final char symbol;

        public Literal(char symbol) {
            this.symbol = symbol;
        }
    }

    public static final class Concat extends RegexNode {
        public final RegexNode left;
        public final RegexNode right;

        public Concat(RegexNode left, RegexNode right) {
            this.left = left;
            this.right = right;
        }
    }

    public static final class Union extends RegexNode {
        public final RegexNode left;
        public final RegexNode right;

        public Union(RegexNode left, RegexNode right) {
            this.left = left;
            this.right = right;
        }
    }

    public static final class Star extends RegexNode {
        public final RegexNode inner;

        public Star(RegexNode inner) {
            this.inner = inner;
        }
    }
}
