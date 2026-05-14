package json2xml;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a JSON array {@code [v1, v2, ...]}. Elements are emitted as
 * {@code <item>...</item>} children during XML translation.
 */
public class JsonArray extends ASTNode {

    private final List<ASTNode> items = new ArrayList<>();

    public void add(ASTNode value) {
        items.add(value);
    }

    public List<ASTNode> getItems() {
        return items;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    @Override
    public void print(int indent, StringBuilder out) {
        emitIndent(indent, out);
        out.append("ARRAY\n");
        for (ASTNode item : items) {
            item.print(indent + 1, out);
        }
    }
}
