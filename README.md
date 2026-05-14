# JSON to XML Translator (Java + JFlex + CUP)

CS-4031 Compiler Construction — Assignment 04
A Java translator that reads JSON from standard input, parses it into an
Abstract Syntax Tree, and emits well-formed XML on standard output. Uses
**JFlex** as the lexical analyzer generator (the JVM equivalent of Flex)
and **CUP** as the parser generator (the JVM equivalent of Yacc/Bison),
explicitly permitted by the course staff for this assignment.

## Files

| File                              | Role                                          |
| --------------------------------- | --------------------------------------------- |
| `src/json2xml/scanner.flex`       | JFlex lexer specification                     |
| `src/json2xml/parser.cup`         | CUP grammar; builds the AST during parsing   |
| `src/json2xml/ASTNode.java`       | Abstract base class for AST nodes             |
| `src/json2xml/JsonObject.java`    | OBJECT node                                   |
| `src/json2xml/JsonArray.java`     | ARRAY node                                    |
| `src/json2xml/JsonScalars.java`   | STRING, NUMBER, BOOL, NULL leaf nodes         |
| `src/json2xml/XmlEmitter.java`    | AST-to-XML translator (pretty + compact)      |
| `src/json2xml/LexicalException.java` | Lexer error type with line/column info     |
| `src/json2xml/Main.java`          | CLI driver                                    |
| `lib/jflex.jar`                   | JFlex 1.7.0 (vendored so no internet needed)  |
| `lib/java-cup.jar`                | CUP 0.11b parser generator                    |
| `lib/java-cup-runtime.jar`        | CUP runtime (linked into the final program)   |
| `build.bat`, `build.sh`           | Build pipeline: JFlex → CUP → javac           |
| `json2xml.bat`, `json2xml.sh`     | Convenience wrappers to run the program       |
| `run_tests.bat`, `run_tests.sh`   | Run all tests and diff against expected       |
| `tests/test1.json` ... `test5.json` | Sample inputs                               |
| `tests/testN.expected.xml`        | Reference outputs                             |

## Prerequisites

Install **JDK 11 or newer**. That's the only thing you need.
JFlex and CUP are bundled inside `lib/` — there is nothing else to install.

* Windows: download from https://adoptium.net/ and run the MSI installer.
* Linux: `sudo apt install default-jdk`
* macOS: `brew install openjdk`

Verify:

```bash
java -version
javac -version
```

Both should report version 11 or higher.

## Build

### Windows

```cmd
build.bat
```

### Linux / macOS

```bash
./build.sh
```

Each script runs three steps:

1. **JFlex** consumes `scanner.flex` and produces `Scanner.java`.
2. **CUP** consumes `parser.cup` and produces `parser.java` and `sym.java`.
3. **javac** compiles every `.java` under `src/json2xml/` into `build/`.

Generated artifacts (`Scanner.java`, `parser.java`, `sym.java`, `build/`)
end up in the project root and can be deleted at any time — re-running
the build script regenerates them.

## Run

### Windows

```cmd
json2xml.bat < tests\test1.json
```

### Linux / macOS

```bash
./json2xml.sh < tests/test1.json
```

### Options

| Flag           | Effect                                                   |
| -------------- | -------------------------------------------------------- |
| `--ast`        | Print the AST to stderr after parsing (bonus)            |
| `--no-pretty`  | Emit XML on a single line (no indentation or newlines)   |
| `-h`, `--help` | Show usage                                               |

### Run all tests

```cmd
:: Windows
run_tests.bat
```

```bash
# Linux / macOS
./run_tests.sh
```

## AST Structure

Every JSON value is a single subclass of `ASTNode`:

```
ASTNode  (abstract)
├── JsonObject              -> ordered list of (key, ASTNode) pairs
├── JsonArray               -> ordered list of ASTNode children
├── JsonScalars.JsonString  -> already-decoded String
├── JsonScalars.JsonNumber  -> original literal text (preserves "1.25e6")
├── JsonScalars.JsonBool    -> boolean primitive
└── JsonScalars.JsonNull    -> no payload
```

* **Objects** keep keys in insertion order so XML matches JSON order.
* **Arrays** keep elements in insertion order.
* **Strings** are stored *fully decoded* (escape sequences and u-escapes
  resolved to the actual code point) so the XML emitter never has to
  understand JSON escape syntax.
* **Numbers** keep their original lexeme to preserve precision and
  formatting.

The grammar in `parser.cup` constructs nodes directly during reduction
— there is no intermediate parse tree.

## Translation Rules

| JSON          | XML                                            |
| ------------- | ---------------------------------------------- |
| top-level     | `<root>...</root>`                             |
| object        | child elements named after each key            |
| array         | child elements all named `<item>`              |
| string        | text content (with `& < > " '` escaped)        |
| number / bool | text content, verbatim                         |
| null          | empty element `<tag/>`                         |
| nested        | recursively the same                           |

## Error Handling

The program halts on the first lexical or syntax error and exits with
status 1. Errors carry line and column information:

```
Lexical Error (line 3, col 12): invalid character '@'
Syntax Error (line 2, col 8): unexpected token '1'
Lexical Error (line 1, col 8): unterminated string literal
Lexical Error (line 1, col 8): invalid escape sequence backslash-q
```

## Bonus Features Implemented

| Bonus                         | Where                                                     |
| ----------------------------- | --------------------------------------------------------- |
| Pretty-printed XML            | `XmlEmitter.java` — default mode (use `--no-pretty` to disable) |
| AST printing                  | `ASTNode.print()`, enabled with `--ast`                   |
| Column-based error detail     | Scanner uses `%line %column`; line/col packed into Symbol's `left`/`right` and used by `parser.syntax_error` |
| Unicode escape support        | `Scanner.decodeString()` (handles surrogate pairs into UTF-8) |
| Scientific notation           | Number rule: `[eE][+-]?[0-9]+` portion                    |

## Assumptions and Limitations

* The lexer reads from `stdin`; redirect a file with `<`.
* Keys are emitted verbatim as XML tag names. Per the assignment, test
  inputs use simple keys that are already valid XML names.
* Top-level JSON scalars and arrays are accepted: a top-level scalar
  becomes `<root>value</root>`; a top-level array becomes
  `<root><item>...</item></root>`. Objects are wrapped as in the
  assignment examples.
* Number literals are preserved as written (the AST stores the source
  text). This keeps `1.25e6` from being silently reformatted.
* JSON-style escapes only: `\" \\ \/ \n \t \r \b \f` and the 4-hex-digit
  unicode escape. Anything else is a lexical error.
* Output is always UTF-8 encoded so non-ASCII characters from u-escapes
  render correctly on every platform regardless of the default code page.


Lexer: test strings, numbers, whitespace, invalid chars.

'{ "a": @ }' | .\json2xml.bat
Expected: lexical error.

Parser: test valid and invalid JSON grammar.

'{ "a": 1 2 }' | .\json2xml.bat
Expected: syntax error.

AST Construction: use --ast.

Get-Content tests\test2.json | .\json2xml.bat --ast

XML Translation: run .\run_tests.bat and compare output with tests\*.expected.xml.

Error Handling: feed bad input and confirm it exits cleanly with a clear message.

'{ "a": "bad\q" }' | .\json2xml.bat
Expected:

Lexical Error ... invalid escape sequence

for cmd:
echo { "small": 1e-3, "big": 1.25e6, "signed": -2E+10 } | .\json2xml.bat
