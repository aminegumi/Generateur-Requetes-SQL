package compilation_project;

import java.util.*;
import java.util.regex.Pattern;

/** Semantic analysis and dialect-specific DDL; the parser never executes SQL. */
public final class SchemaCompiler {
    public enum Dialect { MYSQL, POSTGRESQL }
    private static final Pattern IDENTIFIER = Pattern.compile("[a-zA-Z_][a-zA-Z0-9_]{0,62}");
    private static final Set<String> TYPES = Set.of("INT", "VARCHAR(255)", "DATE");
    private static final Set<String> FLAGS = Set.of("PRIMARY KEY", "AUTO_INCREMENT", "NOT NULL", "UNIQUE", "DEFAULT CURRENT_TIMESTAMP");
    private SchemaCompiler() {}

    public static String compile(List<TableDefinition> tables, Dialect dialect) {
        Objects.requireNonNull(dialect);
        if (tables.isEmpty()) throw invalid("No table declared");
        if (tables.size() > 200) throw invalid("At most 200 tables are supported");
        Map<String,TableDefinition> catalog = new LinkedHashMap<>();
        Map<String,Map<String,ColumnDefinition>> columns = new LinkedHashMap<>();
        Map<String,Set<String>> dependencies = new LinkedHashMap<>();
        for (TableDefinition table : tables) {
            String name = identifier(table.name());
            if (catalog.putIfAbsent(name,table) != null) throw invalid("Duplicate table: "+name);
            if (table.columns().isEmpty() || table.columns().size() > 200) throw invalid("Table "+name+" must have 1–200 columns");
            Map<String,ColumnDefinition> fields = new LinkedHashMap<>();
            int primaryKeys = 0;
            for (ColumnDefinition col : table.columns()) {
                String field = identifier(col.name());
                if (fields.putIfAbsent(field,col) != null) throw invalid("Duplicate column: "+name+"."+field);
                if (!TYPES.contains(col.type())) throw invalid("Unsupported type: "+col.type());
                Set<String> unique = new HashSet<>();
                int refs = 0;
                for (String flag : col.constraints()) {
                    String normalized = isReference(flag) ? "REFERENCES "+target(flag) : flag;
                    if (!FLAGS.contains(flag) && !isReference(flag)) throw invalid("Unsupported constraint: "+flag);
                    if (!unique.add(normalized)) throw invalid("Duplicate constraint: "+name+"."+field);
                    if (isReference(flag)) refs++;
                }
                if (refs > 1) throw invalid("Multiple foreign keys on "+name+"."+field);
                if (has(col,"PRIMARY KEY")) primaryKeys++;
                if (has(col,"AUTO_INCREMENT") && (!col.type().equals("INT") || !has(col,"PRIMARY KEY")))
                    throw invalid("Auto increment requires an integer primary key: "+name+"."+field);
                if (has(col,"DEFAULT CURRENT_TIMESTAMP") && !col.type().equals("DATE"))
                    throw invalid("par défaut is only supported on date columns");
            }
            if (primaryKeys > 1) throw invalid("Composite primary keys are not supported: "+name);
            columns.put(name,fields);
            dependencies.put(name,new LinkedHashSet<>());
        }
        for (var entry : columns.entrySet()) {
            String table = entry.getKey();
            for (ColumnDefinition col : entry.getValue().values()) {
                for (String flag : col.constraints()) {
                    if (!isReference(flag)) continue;
                    String referenced = target(flag);
                    Map<String,ColumnDefinition> targetColumns = columns.get(referenced);
                    if (targetColumns == null) throw invalid("Unknown referenced table: "+referenced);
                    ColumnDefinition id = targetColumns.get("id");
                    if (id == null || !(has(id,"PRIMARY KEY") || has(id,"UNIQUE")))
                        throw invalid("Referenced table must have a unique or primary id: "+referenced);
                    if (!id.type().equals(col.type())) throw invalid("Foreign key type mismatch: "+table+"."+identifier(col.name()));
                    if (has(col,"AUTO_INCREMENT")) throw invalid("Foreign key cannot auto increment");
                    if (!table.equals(referenced)) dependencies.get(table).add(referenced);
                }
            }
        }
        // Stable topological ordering: dependencies first, then declaration order.
        List<String> ordered = new ArrayList<>();
        Set<String> emitted = new HashSet<>();
        while (ordered.size() < catalog.size()) {
            boolean advanced = false;
            for (String table : catalog.keySet()) {
                if (!emitted.contains(table) && emitted.containsAll(dependencies.get(table))) {
                    ordered.add(table); emitted.add(table); advanced = true;
                }
            }
            if (!advanced) throw invalid("Cyclic foreign keys between tables are not supported");
        }
        StringBuilder out = new StringBuilder();
        for (String table : ordered) {
            List<String> definitions = new ArrayList<>();
            for (ColumnDefinition col : columns.get(table).values()) {
                String name = quote(identifier(col.name()),dialect);
                StringBuilder line = new StringBuilder(name).append(" ").append(col.type());
                if (has(col,"AUTO_INCREMENT") && dialect == Dialect.POSTGRESQL) line.append(" GENERATED BY DEFAULT AS IDENTITY");
                if (has(col,"PRIMARY KEY")) line.append(" PRIMARY KEY");
                if (has(col,"AUTO_INCREMENT") && dialect == Dialect.MYSQL) line.append(" AUTO_INCREMENT");
                if (has(col,"NOT NULL")) line.append(" NOT NULL");
                if (has(col,"UNIQUE")) line.append(" UNIQUE");
                if (has(col,"DEFAULT CURRENT_TIMESTAMP"))
                    line.append(dialect == Dialect.MYSQL ? " DEFAULT (CURRENT_DATE)" : " DEFAULT CURRENT_DATE");
                definitions.add(line.toString());
                // MySQL ignores inline REFERENCES in some versions; emit table-level FK in both dialects.
                for (String flag : col.constraints()) if (isReference(flag))
                    definitions.add("FOREIGN KEY ("+name+") REFERENCES "+quote(target(flag),dialect)+" ("+quote("id",dialect)+")");
            }
            out.append("CREATE TABLE ").append(quote(table,dialect)).append(" (\n    ")
                .append(String.join(",\n    ",definitions)).append("\n);\n\n");
        }
        return out.toString();
    }

    private static boolean has(ColumnDefinition col,String flag) { return col.constraints().contains(flag); }
    private static boolean isReference(String flag) { return flag.startsWith("REFERENCES ") && flag.endsWith("(id)"); }
    private static String target(String flag) { return identifier(flag.substring("REFERENCES ".length(), flag.length()-4)); }
    private static String identifier(String raw) {
        String name = raw.strip();
        if (!IDENTIFIER.matcher(name).matches()) throw invalid("Invalid identifier: "+name);
        return name.toLowerCase(Locale.ROOT);
    }
    private static String quote(String name,Dialect dialect) {
        return dialect == Dialect.MYSQL ? "`"+name+"`" : "\""+name+"\"";
    }
    private static IllegalArgumentException invalid(String message) { return new IllegalArgumentException(message); }
}
