package compilation_project;

import java.util.ArrayList;
import java.util.List;

public final class TableDefinition {
    private final String name;
    private final List<ColumnDefinition> columns = new ArrayList<>();

    public TableDefinition(String name) { this.name = name; }
    public void addColumn(ColumnDefinition column) { columns.add(column); }
    public String name() { return name; }
    public List<ColumnDefinition> columns() { return List.copyOf(columns); }
    public String toSQL() { return SchemaCompiler.compile(List.of(this), SchemaCompiler.Dialect.MYSQL); }
}
