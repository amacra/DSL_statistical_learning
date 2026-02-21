# **DSL (DSL for Statistical Learning)**

# **User Documentation**

# **Features**

DSL supports basic to intermediate data wrangling and exploratory data analysis (EDA) with any validly formatted CSV file. The language allows you to describe what you want to do with your dataset, rather than how to do it in a general-purpose programming language. The results of your analysis are provided in a Markdown file, and your original CSV file remains unchanged (a new file is created for any modifications).

Language abilities include:

* Selecting columns  
* Creating new columns  
* Renaming columns  
* Filtering rows  
* Sorting rows  
* Obtaining summary statistics  
* Creating visualizations

All of the above can be done with conditional branching or wrapped into a named function for later reuse.

---

# **Syntax**

## **General rules:**

* The CSV file may only be loaded in the first statement.
* Each new statement must begin on a new line.  
* Column names are case-sensitive and should be enclosed in single quotes, e.g. `‘column1’`  
* Commas may only be used as a list separator for columns, e.g. `‘column1’, ‘column2’`  
* Conditions are **boolean values**. See the end of this document for details.  
* In conditional branching and functions, relative indentation is what matters, not the exact number of spaces. Any **consistent** indentation works.  
  * **Valid:**  
    `if [condition]:`  
    `…`  
    `otherwise:`  
    `…`  
  * **Valid:**  
    `if [condition]:`  
       `…`  
    `otherwise:`  
       `…`  
  * **Invalid:**  
    `if [condition]:`  
    	`…`  
    `otherwise:`  
       `…`

## **Load dataset:**

`load [absolute path to CSV file in quotes]`

**Example:**

* `load “C:\Users\Me\Documents\Business\sales.csv”`

## 

## **Select columns:**

`use columns [comma-separated list of columns to keep]`  
`drop columns [comma-separated list of columns to remove]`

**Examples:**

* `use columns Region, Revenue`  
* `use columns storeid, Revenue, Costs`  
* `drop columns Costs`

## 

## **Filter rows:**

`keep rows where [condition]`  
`drop rows where [condition]`

Conditions are tested on each individual row.

**Examples:**

* `keep rows where ‘Category’ = “Electronics”`  
* `keep rows where ‘Region’ = “BC” and ‘Price’ < 20`  
* `keep rows where ‘Forecast’ = ‘Actual’`  
* `keep rows where ‘Profit’ > mean of ‘Profit’`  
* `drop rows where (‘Region’ = “BC” and ‘Price’ < 20) or ‘Region’ = “Alberta”)`  
* `drop rows where ‘Region’ = missing`

## 

## **Create new columns:**

`new column [name] as [arithmetic expression of columns]`  
`new column [name] as [condition]`

If the column name already exists in the dataset, the column will be overwritten.

**Examples:**

* `new column ‘Profit’ as ‘Revenue’ - ‘Costs’`  
* `new column ‘Revenue’ as ‘Revenue’ * 10`  
* `new column correct_forecast as ‘Forecast’ = ‘Actual’`	*(boolean values)*

## 

## **Rename columns:**

`rename [column] to [new name]`  
`rename [comma-separated list of columns OR all] to [comma-separated list of new names]`  
`rename [columns]`  
`rename [comma-separated list of columns OR all]`

The number of new names provided must exactly match the number of column names listed for renaming (the full number of columns if “all”). Column names will be reformatted to snake\_case if no new names are provided.

**Examples:**

* `rename ‘Revenue’ to ‘Sales’`  
* `rename ‘Revenue’, ‘Costs’ to ‘Sales’, ‘Expenses’`  
* `rename all to ‘Province’, ‘Sales’, ‘Expenses’`	(*dataset has exactly 3 columns)*  
* `rename all`

## 

## **Sort rows:**

`sort by [comma-separated list of [column]:[ascending OR descending]]`

Specification of `ascending` or `descending` is optional; default is `ascending`. If 2+ columns are listed, rows will be sorted by the first column, then by the second, and so on.

**Examples:**

* `sort by ‘Revenue’`  
* `sort by ‘Revenue’:descending`  
* `sort by ‘Region’:ascending, ‘Revenue’:descending`  
  *(will be sorted in ascending order by Region, then in descending order by Revenue)*

## 

## **Obtain summary statistics for use in other statements:**

`[statistic] of [column]`  
`count rows`  
`count rows where [condition]`  
`count columns`

**Statistics:**

* `mean`  
* `median`  
* `mode`  
* `sd` *(standard deviation)*

If no condition is specified for `count rows`, the result is the total number of rows in the dataset.

**Examples:**

* `mean of ‘Revenue’`  
* `count rows where ‘Region’ = “BC”`

## 

## **Generate summary statistics:**

`output summary of [comma-separated list of columns]`  
`output summary`

All statistics are computed on the included columns. Default is a summary of the entire dataset if no columns are specified. Results are added to the Markdown results file.

**Examples:**

* `output summary of ‘Revenue’`  
* `output summary of ‘Revenue’, ‘Costs’`  
* `output summary`

## 

## **Create visualizations:**

`output scatter plot of [column] vs [column]`  
`output scatter plot of [column] vs [column] by [column]`	*(coloured scatter plot)*  
`output bar chart of [column]`						*(bar chart of counts)*  
`output bar chart of [column] by [column]`				*(coloured bar chart)*  
`output histogram of [column]`

The column named after `by` should ideally be categorical rather than numerical. Results are added to the Markdown results file.

**Examples:**

* `output scatter plot of ‘Revenue’ vs ‘Costs’`  
* `output scatter plot of ‘Revenue’ vs ‘Costs’ by ‘Region’`  
* `output bar chart of ‘Region’`  
* `output bar chart of ‘Revenue’ by ‘Region’`  
* `output histogram of ‘Revenue’`

## **Conditional branching:**

`if [condition]:`  
	`[any number of statements]`  
`else if [condition]:`  
	`[any number of statements]`  
`otherwise:`  
	`[any number of statements]`

Each conditional block can contain other blocks. The `[otherwise]` block is optional, and any number of `else if` blocks can be added before it.

Examples:

* `if mean of ‘Profit’ < 100000:`  
  	`output scatter plot of ‘Revenue’ vs ‘Costs’ by ‘Region’`  
  `otherwise:`  
  	`output bar chart of ‘Profit’ by ‘Region’`  
* `if mode of ‘Region’ = “BC”:`  
  	`output summary of ‘Revenue’`  
  	`drop rows where ‘Region’ = “BC”`  
  	`if mode of ‘Region’ = “Alberta”:`  
  		`output summary of ‘Revenue’`  
* `if count rows >= 10000:`  
  	`output summary of ‘Revenue’`  
  `else if count rows >= 5000:`  
  	`output summary of ‘Revenue’, ‘Costs’`  
  `otherwise:`  
  	`output summary`

## **Functions:**

**Definition:**  
`define [function name]([comma-separated list of [parameter name]:[type]]):`  
	`[any number of statements]`

## 

**Usage:**  
`[function name]([comma-separated list of [parameter name]:[value])`

**Parameter types:**

* `column`  
* `number`  
* `text`		*(enclosed in quotes)*  
* `boolean`	*(*`true` *or* `false`*)*

Function names are case-sensitive. Parameters are optional and unlimited. Functions can use other functions **that have already been defined**.

Examples:

* `define CleanColumnAndScale(col:column, factor:number):`  
  	`drop rows where col = missing`  
  	`new column col as col * 10`  
* `define CreateSalesReport():`  
  	`CleanColumnAndScale(‘Revenue’, 10)`  
  	`drop rows where ‘Costs’ = missing`  
  	`new column ‘Profit’ as ‘Revenue’ - ‘Costs’`  
  	`new column ‘Margin’ as ‘Profit’ / ‘Revenue’`  
* `define FilterByStatus(status:text, includeNA:boolean):`  
  `if includeNA:`  
  	`keep rows where ‘Status’ = status or ‘Status’ = missing`  
  `otherwise:`

  `keep rows where 'Status' = status`  
* `define CategorizeByThreshold(category:text, threshold:number):`  
  `keep rows where 'Category' = category`  
  `new column 'AboveThreshold' as 'Value' > threshold`  
* `define PrepareRegionData(region:text, minSales:number, removeOutliers:boolean):`  
  `keep rows where 'Region' = region`  
  `drop rows where 'Sales' < minSales`

  `if removeOutliers = true:`

  `drop rows where 'Sales' > 1000000`

  `new column 'SalesNormalized' as 'Sales' / 1000`  
* `CreateSalesReport()`

## **Conditions:**

Conditions are **boolean values**, meaning that they must be one of the following:

* `true`  
* `false`  
* a logical expression that evaluates to `true` or `false`:  
  `[operand] [operator] [operand]`

Expressions can optionally be enclosed in parentheses and combined with `and` or `or`.

**Operand types:**

* `column`  
* `number`  
* `text`		*(enclosed in quotes)*  
* `boolean`	*(*`true` *or* `false`*)*  
* `missing`	*(special keyword used to check if a value is N/A)*

**Operators:**

* `=`	*(equals)*  
* `!=`	*(does not equal)*  
* `>`	*(greater than)*  
* `>=`	*(greater than or equal to)*  
* `<`	*(less than)*  
* `<=`	*(less than or equal to)*

**Examples:**

* `‘Region’ = “BC”`  
* `‘Region’ = mode of Region`  
* `((‘Revenue’ != missing) and (‘Costs’ != missing))`  
* See “Filtering rows” for more

## **Outputs:**

`output [number]`  
`output [text]`	*(enclosed in quotes)*  
`output [boolean]`

Any of the above can be added to the Markdown results file along with summaries and visualizations.

**Examples:**

* `output “Mean Revenue”`  
* `output mean of ‘Revenue’`  
* `output “Average Net Profit?”`  
* `output mean of ‘Revenue’ > mean of ‘Costs’`
