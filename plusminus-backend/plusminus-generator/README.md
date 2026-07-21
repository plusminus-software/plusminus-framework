# plusminus-generator

Model-oriented code generator.

Annotate a Java class with `@Generate`, point it at one or more `Generator`
implementations, and `GeneratorService` renders source files from Mustache
templates and writes them to the target path (creating, overwriting, or
skipping files whose content is already up to date).

## Features

- `@Generate` annotation to declare which generators run for a source class
- `GeneratorService.run(List<Class<?>>)` orchestrates generation: resolves
  generator beans, runs their dependencies, and writes the resulting files
- `TemplateGenerator<T>` base class: implement `generateModel`, `targetPath`
  and `templateName` to render any Mustache template into a file
- Built-in Java generators: `CrudControllerGenerator`, `CrudRepositoryGenerator`,
  `EntityCrudServiceGenerator`, plus generic `JavaClassGenerator` and
  `JavaInterfaceGenerator`
- `TypescriptGenerator` converts Java model classes, interfaces and enums to
  TypeScript (with Java-to-TypeScript type mapping and imports)
- Spring Boot autoconfiguration via `spring.factories` (`GeneratorAutoconfig`)

## Usage

Mark a model class with the generators you want:

```java
@Generate(CrudControllerGenerator.class)
public class TestModel {
}
```

Then run the generation:

```java
@Autowired
private GeneratorService generatorService;

List<GeneratorTask> tasks = generatorService.run(Collections.singletonList(TestModel.class));
```

This writes `src/main/java/.../controller/TestModelController.java` — a
`CrudController` subclass with a `/api/test-models` request mapping. Each
returned `GeneratorTask` reports the generated file and the performed
`GeneratorAction` (`FILE_CREATED`, `FILE_OVERWRITTEN`, `CONTENT_IS_EQUAL`
or `NO_ACTION`).

## Getting started

Add the dependency to your Maven project:

```xml
<dependency>
    <groupId>software.plusminus</groupId>
    <artifactId>plusminus-generator</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

## Building

Requires JDK 8. Build with the Maven wrapper:

```bash
./mvnw clean install
```

The build enforces Checkstyle, PMD, SpotBugs and JaCoCo coverage checks.

## License

[Apache License 2.0](LICENSE)
