To run, use the following commands: 

```bash
cd src/main/java
javac dsl/Main.java && java dsl.Main
```

To run unit tests: 
```bash 
mvn test

```

To run unit tests including output file from ParserTest.java: 
```bash 
mvn test -Doutput.test.results=true 
```

if you get some weird errors, try this instead 

```bash
mvn test "-Doutput.test.results=true" 
```

or 
```bash
mvn test -Doutput\.test\.results=true 
```

To start project manually and use front end: 
mvn compile exec:java -Dexec.mainClass="frontend.ServerMain"