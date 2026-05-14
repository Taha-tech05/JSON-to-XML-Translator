package json2xml;

/**
 * Leaf node types of the AST. Kept in one file for brevity since each is
 * just a small data carrier.
 */
public final class JsonScalars {

    private JsonScalars() { }  // no instances

    /** A JSON string. The value is already fully decoded (escapes resolved). */
    public static class JsonString extends ASTNode {
        public final String value;

        public JsonString(String value) {
            this.value = value;
        }

        @Override
        public void print(int indent, StringBuilder out) {
            emitIndent(indent, out);
            out.append("STRING: \"").append(value).append("\"\n");
        }
    }

    /**
     * A JSON number. We keep the original literal text so the XML output
     * preserves precision and formatting (e.g. {@code 1.25e6} stays
     * {@code 1.25e6}, not {@code 1250000}).
     */
    public static class JsonNumber extends ASTNode {
        public final String literal;

        public JsonNumber(String literal) {
            this.literal = literal;
        }

        @Override
        public void print(int indent, StringBuilder out) {
            emitIndent(indent, out);
            out.append("NUMBER: ").append(literal).append("\n");
        }
    }

    /** A JSON boolean. */
    public static class JsonBool extends ASTNode {
        public final boolean value;

        public JsonBool(boolean value) {
            this.value = value;
        }

        @Override
        public void print(int indent, StringBuilder out) {
            emitIndent(indent, out);
            out.append("BOOL: ").append(value).append("\n");
        }
    }

    /** A JSON null. Translates to an empty XML element. */
    public static class JsonNull extends ASTNode {
        @Override
        public void print(int indent, StringBuilder out) {
            emitIndent(indent, out);
            out.append("NULL\n");
        }
    }
}
