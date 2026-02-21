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


# Check-in 3

## Mockup of Language Design
Please see the [user documentation file](User%20Documentation.md).

Below are some example code snippets we provided in our user study, as well as their outputs.

### Snippet 1: Creating a visualization
The below code snippet creates a scatterplot comparing the Revenue and Costs columns, additionally categorized by region. 

```
create scatter plot of ‘Revenue’ vs ‘Cost’ by ‘Region’
```

Output: A scatterplot of Revenue vs. Costs, colour-coded by Region.

![Output Scatterplot](images/checkin1exampleplot.svg)


### Snippet 2: 
The code below provides a count of how many rows in the dataset have “Ontario” as their region. The word ‘is’ functions as a `==` operator, in order to be more easily understood by users with a non-CS background. Additionally, column names are required to be specified in quotation marks, to avoid cases where a column has the same name as a DSL vocabulary word.

```
count of rows where ‘Region’ is “Ontario”
```
Output: `1`


### Snippet 3: 
The below code filters rows based on whether its individual costs are greater than the total average costs. It makes these changes in a copy of the user’s original CSV file, which can be output and displayed to the user.

```
keep rows where ‘Costs’ > mean of ‘Costs’
```

Output: updated CSV file with the edit made to the rows:
| Revenue | Costs | Region  | 
|---------|-------|---------|
| 30000   | 40000 | Ontario | 
| 45000   | 50000 | BC      |


### Snippet 4: 
This code loads in the user’s dataset (a CSV file). The program will create and utilize a copy of the dataset, to avoid modifying the user’s original version. 

`load "sales.csv"`

No output. Loads in the save file. 


## Notes About User Study

### What did they find easy/difficult?
- Overall, users found the syntax easy to grasp, and the semantics conceptually understandable. Users reported that they were easily able to learn to utilize the DSL and complete our simple study tasks, thanks to the code examples and user documentation. As time went on, they became more comfortable with the syntax requirements, such as putting column names in quotations. Overall, for completely new users with no CS background, we thought they performed well on the tasks. 
- However, users also mentioned a couple points of confusion. One problem we identified is that users were confused about when to output a value, versus when to keep a value for use in another statement. Another user mentioned that they were unsure about which commands modified the dataset, versus which commands provided them some information. Users struggled more with our more difficult tasks, but mentioned they would have been more comfortable if they had more time to get accustomed to the syntax and documentation. 

### What did you learn from your user(s)?
- We learned of some syntax adjustments that could improve the understandability of the language for users from a non-CS background.
- We also got feedback about the understandability of our documentation and examples.
- Most importantly, we gained perspective on the usability of our DSL from students with little to no prior computer science knowledge, which is crucial because this is our target user demographic.

### Is there anything you would have done differently? Can this be done for your final user study?
Overall, we found our user study to be insightful. For our final study, we would hope to have more participants and include people from a wide range of backgrounds, so that we can accurately assess how the system performs for a variety of people who may require it for EDA. In the future, we also hope to evaluate how the system performs in realistic contexts, where a user is utilizing it for the entirety of their EDA.  

### What changes to your language design have you made so far, or are considering?
- Replaced `count of` with `count`
- Replaced `get` and `create` with `output`
- Added ability to output anything (to differentiate from stuff being used in other statements)

### How does this affect the example snippets you include here?
- 'count of rows where ‘Region’ is “Ontario”' changes to 'count rows where ‘Region’ is “Ontario"'
- 'create scatter plot of ‘Revenue’ vs ‘Cost’ by ‘Region’' changes to 'output scatter plot of ‘Revenue’ vs ‘Cost’ by ‘Region’'


## Any changes to your project timeline/plan that you need to make?
We are pushing back our initial implementation and user study #2 deadlines by a couple of days. Overall, we are mostly on track, but feel like the extra days will be useful to have, while still giving us time to complete everything needed for each of the check-ins.

**New roadmap:**
|Task | Due Date |
|-----|----------|
| Define DSL syntax | Monday Jan 26th |
| Make mockup docs for the first user study | Tuesday Jan 27th |
| Conduct user study #1 | Thursday Jan 29th |
| Check-in 3 | Friday Jan 30th |
| Check-in 4 | Friday Feb 6th |
| Build + test each component | **Tuesday Feb 10th** |
| Conduct user study #2 | **Friday Feb 13th** |
| Check-in 5 | Friday Feb 13th |
| Make code changes + test based on feedback | Thursday Feb 19th |
| Video | Saturday Feb 21st |
| Final project submission | Sunday Feb 22nd |


## Are there new tests you can write now, based on your current project status?
Currently, we still need to coordinate with each member to ensure our modules are compatible in terms of implementation. Once this is completed, we will independently implement and test each module. 

### How can your snippets be made into unit tests, and for which component(s)?
We can use the code snippets as example outputs for our DSL. This will be useful for testing all functionalities, but most importantly the frontend (for displaying outputs) and the R code generator/executor. 
Smaller code snippets (e.g., loading a dataset and counting values) will be more effective as unit tests for particular functionalities. However, we plan to include many more unit tests to cover all functionalities.

### What about planned error handling in your components? Tests for these?
We will coordinate this to ensure error handling is communicated appropriately between components. Broadly, we plan to assume the user uses our syntax correctly, and in the case they provide an invalid input for the R code generation (such as ‘mean’ on a string attribute), the error will be reflected back to the user so they can correct it. 


## Notes from TA Check-In
- From the proposal alone, it’s hard to understand the idea for our DSL. Recommended creating an example script that uses all of our features, and include it as an example in our proposal. Adding code examples would strengthen the proposal and better communicate our idea.

- Frontend only has to reasonably display what is specified in our proposal. The DSL implementation is the most important aspect of the project. 


# Check-in 4

## Status of Implementation

**Component-wise progress**
- **Tokenizer:** in progress
- **Parser:** implemented
- **AST Validator:** defined; implementation structure planned and in progress
- **Code Generator:** implementation structure planned and in progress
- **Frontend**: in progress

#### Which tests are passing, and which not?
- All Parser tests are passing

#### Which extra tests still need to be written/made?
- Tokenizer needs testing
- AST Validator needs testing
- R Code Generator needs testing

#### Plans for final user study
- We will keep the same questions from the first study to check whether prior feedback has been addressed.
- We will add one new question to test additional functionality.
- We will recruit new participants (different from the first study).

#### Planned timeline for the remaining days
- We are on track with the planned schedule.
- Everyone is implementing their parts and ensuring tests are written.
- We have time scheduled for bug-fixing after the user study next week.

#### Plans for integration/end-to-end testing
- End-to-end tests still need to be written, and will be added soon.
- User-based testing will be included as part of validation.
- We will test for smooth error handling as well as expected results.

## Notes from the TA
- Ensure we have a concrete plan for end-to-end testing to demonstrate the DSL works as expected.
- Reminder to update the user study with notes from the last one and update the timeline if it shifts and .


# Check-in 5

## Status of Implementation

**All core components of the project have been implemented**  .
However, we encountered issues when integrating compoments. In particular:
- Problems combining backend logic with the frontend interface
- Issues when running the R code from within the application environment

Due to these integration and environment issues, we have **postponed the user studies to this weekend** once the system is fully stable and runnable end-to-end.

## User Study Plan (To Be Completed This Week)

Now that the app is stable, we will:
- Conduct user studies over the weekend
- Observe how users navigate the app
- Collect qualitative feedback
- Identify technical or UX confusion

## Final Video Plans

### Draft Structure
1. Problem overview & motivation
2. Key features
3. Live demo
4. System walkthrough (frontend + backend + R integration)
6. Explanation of design decisions
7. Discussion of user study feedback & improvements
8. Conclusion

Responsibilities relating to making the videos will be decided after the fixes to the frontend are made.

We will:
- Check video length requirements.
- Ensure audio quality is clear.
- Verify demo works before recording final cut.

## Planned Timeline (Remaining Days)

**Before Weekend:**
- Resolve frontend/backend integration issues.
- Ensure full pipeline runs smoothly.

**Weekend:**
- Conduct user studies.
- Collect and summarize feedback.
- Implement quick fixes based on feedback.

**Early Next Week:**
- Refactor code and improve frontend.
- Finalize README.
- Record and edit final video.
- Perform final system testing.

## Notes from TA Check-in

- We need to include a comprehensive README with clear setup instructions and an explanation of the architecture
- We need to create a file documenting the user studies from both this week and Check-in 3, including results and specific changes based on the feedback.
