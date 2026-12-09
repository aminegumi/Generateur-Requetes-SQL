package compilation_project;

import java.io.StringReader;

public final class MySqlFixture {
    public static void main(String[] args) throws Exception {
        SQLGenerator parser = new SQLGenerator(new StringReader(
            "table users:\n- id (entier, clé primaire, auto)\n- name (texte, requis)\n- email (texte, unique)\n"));
        parser.Parse();
        System.out.println(parser.getGeneratedSQL());
    }
}
