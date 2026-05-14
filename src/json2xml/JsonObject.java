package json2xml;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a JSON object {@code { "k1": v1, "k2": v2, ... }}.
 * Insertion order is preserved so XML output follows JSON order.
 */
public class JsonObject extends ASTNode {

    /** A single key-value pair inside a JSON object. */
    public static class Pair {
        public final String key;
        public final ASTNode value;

        public Pair(String key, ASTNode value) {
            this.key = key;
            this.value = value;
        }
    }

    private final List<Pair> pairs = new ArrayList<>();

    public void add(String key, ASTNode value) {
        pairs.add(new Pair(key, value));
    }

    public List<Pair> getPairs() {
        return pairs;
    }

    public boolean isEmpty() {
        return pairs.isEmpty();
    }

    @Override
    public void print(int indent, StringBuilder out) {
        emitIndent(indent, out);
        out.append("OBJECT\n");
        for (Pair p : pairs) {
            emitIndent(indent + 1, out);
            out.append("KEY: \"").append(p.key).append("\"\n");
            p.value.print(indent + 2, out);
        }
    }
}
