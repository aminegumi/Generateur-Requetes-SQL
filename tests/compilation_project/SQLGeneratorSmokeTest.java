package compilation_project;

import java.io.StringReader;

public final class SQLGeneratorSmokeTest {
    public static void main(String[] args) throws Exception {
        SQLGenerator parser = new SQLGenerator(new StringReader(
                "table users:\n- id (entier, clé primaire, auto)\n- email (texte, unique)\n"));
        parser.Parse();
        String sql = parser.getGeneratedSQL();
        require(sql.contains("CREATE TABLE `users`"), "missing table");
        require(sql.contains("`id` INT PRIMARY KEY AUTO_INCREMENT"), "missing primary key");
        require(sql.contains("`email` VARCHAR(255) UNIQUE"), "missing unique field");

        try {
            new SQLGenerator(new StringReader("table broken:\n- id (entier, )")).Parse();
            throw new AssertionError("Invalid input accepted");
        } catch (ParseException expected) {
            // Expected: malformed constraint.
        }
        System.out.println("SQL parser smoke tests passed");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
