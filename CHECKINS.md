Use this file to commit information clearly documenting your check-ins' content. If you want to store more information/details besides what's required for the check-ins that's fine too. Make sure that your TA has had a chance to sign off on your check-in each week (before the deadline); typically you should discuss your material with them before finalizing it here.

# Check-in 1

## DSL Overview

Our DSL aims to support basic to intermediate data wrangling and exploratory data analysis (EDA) with CSV files, without requiring users to have a background in statistics or programming.

The language allows users to describe what they want to do with a dataset, rather than how to do it in a general-purpose programming language. Programs written in the DSL are compiled into R code behind the scenes in order to provide the user with their desired analysis.

Example users:
- Domain experts (economists, biologists, social scientists, etc.)
- Non-CS and stats students
- People familiar with spreadsheets but not coding

The DSL enables users to:
- Load and clean CSV data
- Perform common data transformations
- Compute summary statistics
- Produce common EDA outputs (tables and plots)

All of this is done at a higher level of abstraction than raw R code.

## Rich Language Features

### Mutable state and transformations

**sales.csv:**
| Region  | Revenue | Costs |
|---------|---------|-------|
| BC      | 100000  | 70000 |
| Alberta | 60000   | 20000 |
| N/A     | 65000   | 15000 |

**DSL:**
```
load "sales.csv"
remove rows where Region is missing
derive Profit = Revenue - Costs
```

**(Internal) App generates and runs this R code:**
```
library(tidyverse)
data <- read_csv(“sales.csv”)

output <- data |>
filter(!is.na(Region)) |>
	mutate(Profit = Revenue - Costs)
```

**Output (new CSV file):**
| Region  | Revenue | Costs | Profit |
|---------|---------|-------|--------|
| BC      | 100000  | 70000 | 30000  |
| Alberta | 60000   | 20000 | 40000  |

### Conditional logic based on computed values

**sales.csv:**
| Region       | Revenue | Costs | Profit |
|--------------|---------|-------|--------|
| BC           | 100000  | 70000 | 30000  |
| Alberta      | 60000   | 20000 | 40000  |
| Saskatchewan | 65000   | 15000 | 50000  |

**DSL:**
```
if average Profit < 50000:
plot Revenue vs Costs by Region
otherwise:
plot Profit by Region
```

**(Internal) App generates and runs this R code:**
```
library(tidyverse)
data <- read_csv(“sales.csv”)

if (mean(pull(data, Profit)) < 50000) {
    output <- ggplot(data, aes(x = Costs, y = Revenue, colour = Region)) +
        geom_point() +
        ggtitle("Revenue vs Costs by Region")
} else {
    output <- ggplot(data, aes(x = Region, y = Profit)) +
        geom_bar(stat = "identity") +
        ggtitle("Profit by Region")
}

```

**Output (plot):**

![Example plot](images/checkin1exampleplot.svg)

### User-defined functions

**DSL:**
```
define PrepProfitData(data):
remove rows where Region is missing
derive Profit = Revenue - Costs
```

**(Internal) App generates this R code for possible reuse:**
```
data <- data |>
filter(!is.na(Region)) |>
mutate(Profit = Revenue - Costs)
```

All the features can interact with one another:
- Each transformation updates the current dataset, and later operations depend on the updated structure and values.
- The current state of the dataset affects which columns exist and which operations are valid.
- Conditionals can trigger transformations that change the state of the dataset.
- Functions can contain conditionals that depend on computed statistics.

## Domain-specific Elements

- Dataset representation
- Rows
- Columns
- Operations (load, add, remove, derive, plot, etc.)

## Notes from TA Check-in

- Previous idea of image generation: static images not considered a rich feature because there’s a fixed set of images that can be created; there needs to be movement/animation for it to be considered rich.
- R code generation must reflect interaction between language features (e.g. transformations should be able to be performed inside conditional statements, loops, functions, etc.)
- The DSL should explicitly generate R code rather than relying on libraries to perform the analysis directly.
- Java is acceptable for the implementation, as long as the core language semantics are implemented by the DSL itself.

## Planned Follow-up Tasks

- Finalize exact scope and syntax of the DSL.
- Decide on implementation approach in Java (structure of our work and plan contributions).
- Design user study tasks for evaluating DSL usability.


# Check-in 2

## Implementation Approach and Contributions

### Modular Design Components

- **Front-end**  
  *assigned to: Grace*
	- Input 1: DSL (including the CSV file path)
	- Output 1: String
	- Input 2: R output
	- Output 2: Markdown file with results (including R code, tables, plots etc.), new CSV file written to disk
- **Tokenizer**  
  *assigned to: Andrea*
	- Input: String (DSL from front end)
	- Output: List<Token>
- **Parser**  
  *assigned to: Andrea*
	- Input: List<Token>
	- Output: ParseTree
- **AST Convertor**  
  *assigned to: Rahul*
	- Input: Parse Tree
	- Output: AST
- **Static Checker**  
  *assigned to: Rahul*
	- Input: AST
	- Output: validated AST 
- **R Code Generator/Executor**  
  *assigned to: Anna, Wasay*
	- Input: AST
	- Output: Output from R runtime environment (including any errors)

**Invariants:** Working with a CSV file.

**Can they be built independently?:** Yes, but must define DSL first.   
**Can they be tested independently?:** Yes, tests of one component will never rely on the implementation of the others.

Each person will test the component they’re in charge of (writing tests before implementation).

## Roadmap
|Task | Due Date |
|-----|----------|
| Define DSL syntax | Monday Jan 26th |
| Make mockup docs for the first user study | Tuesday Jan 27th |
| Conduct user study #1 | Thursday Jan 29th |
| Check-in 3 | Friday Jan 30th |
| Check-in 4 | Friday Feb 6th |
| Build + test each component | Sunday Feb 8th |
| Conduct user study #2 | Thursday Feb 12th |
| Check-in 5 | Friday Feb 13th |
| Make code changes + test based on feedback | Thursday Feb 19th |
| Video | Saturday Feb 21st |
| Final project submission | Sunday Feb 22nd |

## Current Progress
- Finalized exact scope of our DSL's features and organized them into 3 clear rich language features.
- Decided on implementation approach in Java and planned contributions of group members.

## Notes from TA Check-in

- We can safely assume that the user will provide validly formatted CSV files (without major issues with variables, data types, etc.)
- We need to support multiple conditions; users won't be limited to simple if/else statements.
- Clarified invariants over the data (CSV file).
- Confirmed that our planned modular design is feasible.
