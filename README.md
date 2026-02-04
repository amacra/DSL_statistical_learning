To run, use the following commands: 

```bash
cd src/main/java
javac dsl/Main.java && java dsl.Main
```

To run unit tests: 
```bash 
mvn test
```

## Generating Test Documentation - IGNORE unless re-run is necessary

To generate markdown documentation from test cases:

Compile the project (if not already done):
```bash
mvn compile test-compile
```

Run the generator:
```bash
java -cp target/classes:target/test-classes dsl.TestDocumentationGenerator
```

The output will be written to `ParserTestCases.md` in the project root.