package json2xml;

import java.io.PrintStream;

/**
 * Translates an AST into well-formed XML wrapped in a single {@code <root>}
 * element.
 *
 * <p>Conversion rules:</p>
 * <ul>
 *   <li>Object  -> sequence of {@code <key>...</key>} children.</li>
 *   <li>Array   -> sequence of {@code <item>...</item>} children.</li>
 *   <li>String  -> escaped text content.</li>
 *   <li>Number  -> verbatim literal as text content.</li>
 *   <li>Bool    -> {@code true} or {@code false} as text content.</li>
 *   <li>Null    -> empty element {@code <tag/>}.</li>
 * </ul>
 */
public class XmlEmitter {

    private final PrintStream out;
    private final boolean pretty;

    public XmlEmitter(PrintStream out, boolean pretty) {
        this.out = out;
        this.pretty = pretty;
    }

    /** Public entry point. */
    public void emit(ASTNode root) {
        if (root == null || root instanceof JsonScalars.JsonNull) {
            out.print("<root/>");
            if (pretty) out.println();
            return;
        }

        // Top-level scalar -> wrap directly inside <root>...</root>.
        if (root instanceof JsonScalars.JsonString
                || root instanceof JsonScalars.JsonNumber
                || root instanceof JsonScalars.JsonBool) {
            out.print("<root>");
            writeScalar(root);
            out.print("</root>");
            if (pretty) out.println();
            return;
        }

        // Top-level container.
        out.print("<root>");
        newline();
        if (root instanceof JsonObject) {
            writeObjectChildren((JsonObject) root, 1);
        } else if (root instanceof JsonArray) {
            writeArrayChildren((JsonArray) root, 1);
        }
        out.print("</root>");
        if (pretty) out.println();
    }

    /* ---------- recursive walkers ---------- */

    private void writeNode(ASTNode node, String tag, int indent) {
        indent(indent);

        if (node instanceof JsonScalars.JsonNull) {
            out.print("<" + tag + "/>");
            newline();
            return;
        }

        if (node instanceof JsonObject) {
            JsonObject obj = (JsonObject) node;
            if (obj.isEmpty()) {
                out.print("<" + tag + "></" + tag + ">");
                newline();
                return;
            }
            out.print("<" + tag + ">");
            newline();
            writeObjectChildren(obj, indent + 1);
            indent(indent);
            out.print("</" + tag + ">");
            newline();
            return;
        }

        if (node instanceof JsonArray) {
            JsonArray arr = (JsonArray) node;
            if (arr.isEmpty()) {
                out.print("<" + tag + "></" + tag + ">");
                newline();
                return;
            }
            out.print("<" + tag + ">");
            newline();
            writeArrayChildren(arr, indent + 1);
            indent(indent);
            out.print("</" + tag + ">");
            newline();
            return;
        }

        // Scalar: tag + content + tag on one line.
        out.print("<" + tag + ">");
        writeScalar(node);
        out.print("</" + tag + ">");
        newline();
    }

    private void writeObjectChildren(JsonObject obj, int indent) {
        for (JsonObject.Pair p : obj.getPairs()) {
            writeNode(p.value, p.key, indent);
        }
    }

    private void writeArrayChildren(JsonArray arr, int indent) {
        for (ASTNode item : arr.getItems()) {
            writeNode(item, "item", indent);
        }
    }

    private void writeScalar(ASTNode n) {
        if (n instanceof JsonScalars.JsonString) {
            writeEscaped(((JsonScalars.JsonString) n).value);
        } else if (n instanceof JsonScalars.JsonNumber) {
            out.print(((JsonScalars.JsonNumber) n).literal);
        } else if (n instanceof JsonScalars.JsonBool) {
            out.print(((JsonScalars.JsonBool) n).value ? "true" : "false");
        }
    }

    /** Escape XML-significant characters in text content. */
    private void writeEscaped(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '&':  out.print("&amp;");  break;
                case '<':  out.print("&lt;");   break;
                case '>':  out.print("&gt;");   break;
                case '"':  out.print("&quot;"); break;
                case '\'': out.print("&apos;"); break;
                default:   out.print(c);        break;
            }
        }
    }

    /* ---------- formatting helpers ---------- */

    private void indent(int level) {
        if (!pretty) return;
        for (int i = 0; i < level; i++) out.print("  ");
    }

    private void newline() {
        if (pretty) out.println();
    }
}
