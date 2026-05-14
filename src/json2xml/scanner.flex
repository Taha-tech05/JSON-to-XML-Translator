package json2xml;

import java_cup.runtime.Symbol;

%%

%public
%class Scanner
%cup
%unicode
%line
%column

%{
    /*
     * Helpers that build a CUP Symbol with line and column information packed
     * into the Symbol's `left` and `right` fields. This keeps things simple
     * and avoids ComplexSymbolFactory entirely (which has issues with the
     * implicit EOF symbol).
     */

    private Symbol sym(int id) {
        return new Symbol(id, yyline + 1, yycolumn + 1);
    }

    private Symbol sym(int id, Object value) {
        return new Symbol(id, yyline + 1, yycolumn + 1, value);
    }

    /* Decodes a JSON string literal (including the surrounding quotes) into
     * a fully-resolved Java string. Handles backslash escapes \" \\ \/ \n \t
     * \r \b \f and the 4-hex-digit unicode escape (with surrogate pair
     * combination). Throws LexicalException on any malformed escape. */
    private String decodeString(String raw) {
        StringBuilder out = new StringBuilder(raw.length());
        int n = raw.length();
        int i = 1;                     // skip opening quote
        while (i < n - 1) {            // stop before closing quote
            char c = raw.charAt(i);
            if (c != '\\') {
                out.append(c);
                i++;
                continue;
            }
            // Escape sequence.
            if (i + 1 >= n - 1) {
                throw new LexicalException("incomplete escape sequence", yyline + 1, yycolumn + 1);
            }
            char esc = raw.charAt(i + 1);
            switch (esc) {
                case '"':  out.append('"');  i += 2; break;
                case '\\': out.append('\\'); i += 2; break;
                case '/':  out.append('/');  i += 2; break;
                case 'n':  out.append('\n'); i += 2; break;
                case 't':  out.append('\t'); i += 2; break;
                case 'r':  out.append('\r'); i += 2; break;
                case 'b':  out.append('\b'); i += 2; break;
                case 'f':  out.append('\f'); i += 2; break;
                case 'u': {
                    if (i + 5 >= n - 1) {
                        throw new LexicalException("incomplete u-escape", yyline + 1, yycolumn + 1);
                    }
                    int cp = parseHex4(raw, i + 2);
                    i += 6;
                    // Surrogate pair: high surrogate followed by another u-escape low surrogate.
                    if (cp >= 0xD800 && cp <= 0xDBFF
                            && i + 5 < n - 1
                            && raw.charAt(i) == '\\' && raw.charAt(i + 1) == 'u') {
                        int low = parseHex4(raw, i + 2);
                        if (low >= 0xDC00 && low <= 0xDFFF) {
                            cp = 0x10000 + ((cp - 0xD800) << 10) + (low - 0xDC00);
                            i += 6;
                        }
                    }
                    out.appendCodePoint(cp);
                    break;
                }
                default:
                    throw new LexicalException("invalid escape sequence backslash-" + esc,
                            yyline + 1, yycolumn + 1);
            }
        }
        return out.toString();
    }

    private int parseHex4(String s, int offset) {
        int value = 0;
        for (int k = 0; k < 4; k++) {
            char c = s.charAt(offset + k);
            int d;
            if (c >= '0' && c <= '9') d = c - '0';
            else if (c >= 'a' && c <= 'f') d = 10 + c - 'a';
            else if (c >= 'A' && c <= 'F') d = 10 + c - 'A';
            else throw new LexicalException("invalid hex digit '" + c + "' in u-escape",
                    yyline + 1, yycolumn + 1);
            value = (value << 4) | d;
        }
        return value;
    }
%}

/* -------- Pattern macros -------- */

WhiteSpace      = [ \t\r\n]+

/* JSON number: optional sign, integer part, optional fraction, optional exponent. */
Number          = -?(0|[1-9][0-9]*)(\.[0-9]+)?([eE][+-]?[0-9]+)?

/* String body: any char except quote/backslash/newline, OR a backslash followed
 * by any character (we'll validate escapes later in decodeString()). */
StringChar      = [^\"\\\n] | \\.
StringLiteral   = \"{StringChar}*\"
UnterminatedStr = \"{StringChar}*

%%

<YYINITIAL> {
    "{"          { return sym(sym.LBRACE);   }
    "}"          { return sym(sym.RBRACE);   }
    "["          { return sym(sym.LBRACKET); }
    "]"          { return sym(sym.RBRACKET); }
    ":"          { return sym(sym.COLON);    }
    ","          { return sym(sym.COMMA);    }

    "true"       { return sym(sym.BOOL, Boolean.TRUE);  }
    "false"      { return sym(sym.BOOL, Boolean.FALSE); }
    "null"       { return sym(sym.NULL); }

    {Number}     { return sym(sym.NUMBER, yytext()); }

    {StringLiteral} { return sym(sym.STRING, decodeString(yytext())); }

    {UnterminatedStr} {
        throw new LexicalException("unterminated string literal",
                yyline + 1, yycolumn + 1);
    }

    {WhiteSpace} { /* ignore */ }
}

/* Catch-all: anything not matched above is a lexical error. */
[^]              {
    throw new LexicalException("invalid character '" + yytext() + "'",
            yyline + 1, yycolumn + 1);
}
