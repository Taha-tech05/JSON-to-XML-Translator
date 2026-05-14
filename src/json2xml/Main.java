package json2xml;

import java.io.InputStreamReader;
import java.io.Reader;

/**
 * Command-line driver.
 *
 * <p>Usage:</p>
 * <pre>
 *   java -cp ... json2xml.Main &lt; input.json
 *   java -cp ... json2xml.Main --ast &lt; input.json
 *   java -cp ... json2xml.Main --no-pretty &lt; input.json
 * </pre>
 */
public class Main {

    public static void main(String[] args) {
        boolean showAst = false;
        boolean pretty  = true;

        for (String a : args) {
            switch (a) {
                case "--ast":       showAst = true;  break;
                case "--no-pretty": pretty  = false; break;
                case "-h":
                case "--help":
                    usage();
                    return;
                default:
                    System.err.println("Error: unknown option '" + a + "'");
                    usage();
                    System.exit(2);
            }
        }

        try {
            Reader in = new InputStreamReader(System.in, java.nio.charset.StandardCharsets.UTF_8);
            Scanner scanner = new Scanner(in);
            parser p = new parser(scanner);

            try {
                p.parse();
            } catch (LexicalException le) {
                System.err.println("Lexical Error (line " + le.line
                        + ", col " + le.column + "): " + le.getMessage());
                System.exit(1);
            }

            if (p.parseError || p.result == null) {
                System.exit(1);
            }

            if (showAst) {
                StringBuilder sb = new StringBuilder();
                sb.append("===== AST =====\n");
                p.result.print(0, sb);
                sb.append("===============");
                System.err.println(sb.toString());
            }

            // Always write UTF-8 regardless of the platform's default encoding,
            // so Unicode characters from u-escapes render correctly on Windows.
            java.io.PrintStream utf8out = new java.io.PrintStream(System.out,
                    true, java.nio.charset.StandardCharsets.UTF_8);
            new XmlEmitter(utf8out, pretty).emit(p.result);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void usage() {
        System.err.println(
            "Usage: java -cp <classpath> json2xml.Main [options] < input.json\n"
            + "\n"
            + "Reads JSON from standard input and writes XML to standard output.\n"
            + "\n"
            + "Options:\n"
            + "  --ast         Print the AST to stderr after parsing\n"
            + "  --no-pretty   Emit XML on a single line (no indentation)\n"
            + "  -h, --help    Show this message");
    }
}
