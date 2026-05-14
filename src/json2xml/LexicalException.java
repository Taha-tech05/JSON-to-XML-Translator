package json2xml;

/**
 * Thrown by the lexer when it sees something it cannot tokenize:
 * an invalid character, a bad escape sequence, or an unterminated string.
 * Includes 1-based line and column numbers for the error message.
 */
public class LexicalException extends RuntimeException {

    public final int line;
    public final int column;

    public LexicalException(String message, int line, int column) {
        super(message);
        this.line = line;
        this.column = column;
    }
}
