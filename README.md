## TA Set Up

## How to use this DSL: 

When you start the project (instructions below), type in: 

   ``` bash
   load "data.csv"
   ```
   to start using the DSL. 
   
   You can check Test Cases.md and User Documentation.md for examples. You can also experiment with whales.csv. 

   By loading: 

   ``` bash
   load "whales.csv"
   ```
   You can also upload other csvs, but these two are ready to use.

### Docker Set Up (recommended)

The only prerequisite is [Docker Desktop](https://www.docker.com/products/docker-desktop/). No Java, Maven, or R installation needed.

1. **Install and start Docker Desktop:**
   - Download from https://www.docker.com/products/docker-desktop/
   - Open the Docker Desktop application and wait until it shows "Docker is running" (click the whale icon in the menu bar to check):

   ![Docker Desktop is running](assets/docker-running.png)

2. **Clone the repo and cd into the project root:**
   ```bash
   git clone <repo-url>
   cd Project1Group3
   ```

3. **Build the image** (first time, or after code changes):
   This MAY take up to 10-20 minutes at worst. This is because the tidyverse dependency is very big.
   ```bash
   ./docker-build.sh
   ```
   (This script avoids Docker credential issues. If you prefer, you can use `docker build -t dsl-project .` directly.)

4. **Run the frontend server:**
   ```bash
   docker run --rm -p 8000:8000 dsl-project
   ```
   Then open http://localhost:8000 in your browser. Open this on Chrome.

   **Important:** If you see "tidyverse not found", make sure you're running the app via Docker (the command above), not `mvn exec:java`. Stop any local server first, then run the container.

5. **Run the unit tests:**
   ```bash
   docker run --rm dsl-project mvn test
   ```
   From there you can run `mvn test`, `Rscript --version`, `java -version`, etc.

### Manual Set Up

1. **Java 21**
   - Install Java 21 (e.g. Oracle JDK, Eclipse Temurin, or Amazon Corretto).
   - Verify with:
     ```bash
     java -version
     ```
     The output should show version 21.

2. **Apache Maven**
   - Install Maven 3.8+ (e.g. via Homebrew on macOS: `brew install maven`).
   - Verify with:
     ```bash
     mvn -version
     ```

3. **R and Rscript**
   - Install R (https://cran.r-project.org/). On macOS: `brew install r`.
   - Verify with:
     ```bash
     Rscript --version
     ```

4. **R packages (tidyverse)**
   - The generated R scripts use `tidyverse` (includes `readr`, `dplyr`, `ggplot2`, etc.). 
   THIS CAN TAKE A LONG TIME.
   Install it by running:
     ```bash
     Rscript -e 'install.packages("tidyverse", repos="https://cloud.r-project.org")'
     ```

### Building and Running

1. **Compile and run the project:**
   ```bash
   mvn compile exec:java -Dexec.mainClass="frontend.ServerMain"
   ```
   This starts the frontend server.

2. **Run unit tests:**
   ```bash
   mvn test
   ```

3. **Run unit tests with output file from ParserTest.java:**
   ```bash
   mvn test -Doutput.test.results=true
   ```
   If that gives errors, try quoting the property:
   ```bash
   mvn test "-Doutput.test.results=true"
   ```
   or escaping the dots:
   ```bash
   mvn test -Doutput\.test\.results=true
   ```

### IntelliJ IDEA Users

If you experience strange issues in IntelliJ, try clearing the IDE cache

---

## (For the team)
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