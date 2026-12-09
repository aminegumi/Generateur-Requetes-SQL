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

Import the existing Eclipse Java project with a JDK and run compilation_project.Main. Generated parser sources are included; JavaCC is required to regenerate the parser. The original MySQL path was tested; the new dialect compiler has separate MySQL and PostgreSQL CI jobs.

## Automated validation

The GitHub Actions workflow [Java parser tests](https://github.com/aminegumi/sql-schema-generator/actions/workflows/tests.yml) compiles the JavaCC-generated Java sources with JDK 17 and checks a valid table declaration and rejection of malformed input.

To reproduce locally with JDK 17:

```bash
mkdir -p out
javac -encoding UTF-8 -d out src/compilation_project/*.java tests/compilation_project/*.java
java -cp out compilation_project.SQLGeneratorSmokeTest
```

The smoke checks do not establish database dialect compatibility or comprehensive parser coverage.

## MySQL integration

[The integration workflow](https://github.com/aminegumi/sql-schema-generator/actions/runs/48316330364) executes actual parser-generated DDL on an isolated MySQL 8.4 service. It verifies successful table creation, insertion, auto-increment and rejection of duplicate unique values and NULL required values. Both compilation and integration jobs passed. Foreign-key enforcement, other dialects and broader grammar coverage are not yet established.

## Desktop demonstration

The Swing UI test generates a synthetic table definition and verifies the displayed SQL. A genuine screenshot is available in the `sql-generator-demo` artifact of [the successful run](https://github.com/aminegumi/sql-schema-generator/actions/runs/48319412242) (30-day retention).

## Validated compiler and CLI

The compiler separates JavaCC parsing, semantic analysis, dependency ordering and dialect-specific DDL emission. It rejects duplicate or malformed identifiers, unsupported defaults, invalid identity columns, missing or nonunique foreign-key targets, incompatible types and dependency cycles. Identifiers are normalized to lower case and quoted. References target the declared table's primary or unique `id`; composite keys and inter-table cycles are not supported. Self-references are allowed. Date defaults compile to CURRENT_DATE. The tool emits DDL only and does not execute it.

```bash
mkdir -p out
javac -encoding UTF-8 -d out src/compilation_project/*.java tests/compilation_project/*.java
java -cp out compilation_project.SchemaCompilerTest
java -cp out compilation_project.SchemaCli mysql examples/catalog.dsl
java -cp out compilation_project.SchemaCli postgresql examples/catalog.dsl
```

The example intentionally declares the dependent table first. The compiler orders it after its parent. Integration jobs execute generated DDL in disposable MySQL 8.4 and PostgreSQL 15 instances and check identity, uniqueness, NOT NULL, date defaults and foreign-key rejection. The [verified run](https://github.com/aminegumi/sql-schema-generator/actions/runs/48352040305) passed all four jobs: parser and 22 semantic/dialect checks, Swing demonstration, MySQL 8.4 and PostgreSQL 15 integration. PR #6 was merged after these checks passed. This is a deterministic DSL-to-DDL compiler, not a free-form natural-language model.

## Limits
Only three types and the documented constraints are supported. Schema migration, live database discovery, arbitrary SQL and LLM integration are out of scope. The historical tracked bin grammar remains unchanged pending cleanup.

