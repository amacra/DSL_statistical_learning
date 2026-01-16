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

!(Example plot)["images/checkin1exampleplot.svg"]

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
