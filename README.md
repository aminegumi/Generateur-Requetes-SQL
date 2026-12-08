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

Import the existing Eclipse Java project with a JDK and run compilation_project.Main. Generated parser sources are included; JavaCC is required to regenerate the parser. Build and dialect compatibility have not been independently tested.

## Next steps
Add a reproducible build, test valid and invalid inputs, verify emitted DDL against a database, and exclude compiled classes from future commits.
