package compilation_project;

import java.util.List;

public final class ColumnDefinition {
    private final String name;
    private final String type;
    private final List<String> constraints;

    public ColumnDefinition(String name, String type, List<String> constraints) {
        this.name = name;
        this.type = type;
        this.constraints = List.copyOf(constraints);
    }

    public String name() { return name; }
    public String type() { return type; }
    public List<String> constraints() { return constraints; }
}
