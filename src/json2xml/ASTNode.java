package json2xml;


public abstract class ASTNode {

    /** Render this node into stderr for the {@code --ast} debug flag. */
    public abstract void print(int indent, StringBuilder out);

    /** Two-space indentation helper used by every subclass's print(). */
    protected static void emitIndent(int indent, StringBuilder out) {
        for (int i = 0; i < indent; i++) out.append("  ");
    }
}
