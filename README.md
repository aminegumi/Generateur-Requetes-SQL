# SQL Schema Generator — Compiler Engineering

A Java desktop application that translates structured French-language schema descriptions into SQL CREATE TABLE statements using JavaCC. This is a deterministic DSL parser, not an LLM-based Text-to-SQL system.

## Features
- JavaCC grammar for tables, columns, SQL types and constraints.
- Java Swing input/output interface with parser error reporting.
- SQL DDL generation through TableDefinition and ColumnDefinition.

## Example input
```text
table utilisateurs:
- id (entier, clé primaire, auto)
- nom (texte, requis)
- email (texte, unique)
```

## Source and setup
- [Grammar](src/compilation_project/SQLGenerator.jj)
- [Desktop entry point](src/compilation_project/Main.java)
- [SQL generation](src/compilation_project/TableDefinition.java)

Import the existing Eclipse Java project with a JDK and run compilation_project.Main. Generated parser sources are included; JavaCC is required to regenerate the parser. Database dialect compatibility has not been independently tested.

## Automated validation

The GitHub Actions workflow [Java parser tests](https://github.com/aminegumi/Generateur-Requetes-SQL/actions/workflows/tests.yml) compiles the JavaCC-generated Java sources with JDK 17 and checks a valid table declaration and rejection of malformed input.

To reproduce locally with JDK 17:

```bash
mkdir -p out
javac -encoding UTF-8 -d out src/compilation_project/*.java tests/compilation_project/*.java
java -cp out compilation_project.SQLGeneratorSmokeTest
```

The smoke checks do not establish database dialect compatibility or comprehensive parser coverage.

## MySQL integration

[The integration workflow](https://github.com/aminegumi/Generateur-Requetes-SQL/actions/runs/48316330364) executes actual parser-generated DDL on an isolated MySQL 8.4 service. It verifies successful table creation, insertion, auto-increment and rejection of duplicate unique values and NULL required values. Both compilation and integration jobs passed. Foreign-key enforcement, other dialects and broader grammar coverage are not yet established.

## Desktop demonstration

The Swing UI test generates a synthetic table definition and verifies the displayed SQL. A genuine screenshot is available in the `sql-generator-demo` artifact of [the successful run](https://github.com/aminegumi/Generateur-Requetes-SQL/actions/runs/48319412242) (30-day retention).

## Next steps
Expand parser coverage, expand database integration coverage, and remove already tracked build outputs after review.
