package compilation_project;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.Reader;

/** Usage: SchemaCli mysql|postgresql [input.dsl]. Stdin by default; SQL on stdout. */
public final class SchemaCli {
    public static void main(String[] args) {
        if (args.length < 1 || args.length > 2) {
            System.err.println("Usage: SchemaCli mysql|postgresql [input.dsl]");
            System.exit(2);
        }
        try {
            var dialect = SchemaCompiler.Dialect.valueOf(args[0].toUpperCase(java.util.Locale.ROOT));
            try (Reader reader = args.length == 2 ? Files.newBufferedReader(Path.of(args[1]),StandardCharsets.UTF_8)
                    : new InputStreamReader(System.in,StandardCharsets.UTF_8)) {
                SQLGenerator parser = new SQLGenerator(reader);
                parser.Parse();
                System.out.print(parser.getGeneratedSQL(dialect));
            }
        } catch (Exception | TokenMgrError e) {
            System.err.println("Schema error: "+e.getMessage());
            System.exit(1);
        }
    }
}
