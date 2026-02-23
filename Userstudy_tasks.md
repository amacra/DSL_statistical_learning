# USER STUDY (with answers)

## Examples: 

Sample rows from sales.csv

|Revenue | Costs | Region |
|--------|-------|--------|
|30000 | 40000 | Ontario |
|50000 | 20000 | Alberta |
|45000 | 50000 | BC |
|15000 | 25000 | Nova Scotia |

A few examples from the DSL that will allow the user to achieve the task. Just enough that they can do the easy and the hard task 

### Example 1:

**DSL:**  
`load "sales.csv"`

**Output:**  
None, just loads in the dataset

### Example 2:

**DSL:**
keep rows where ‘Costs’ > mean of ‘Costs’

**Output:**
|Revenue|Costs|Region |
|-------|-----|-------|
|30000 | 40000 |Ontario|
|45000 | 50000 |BC |


### Example 3:

**DSL:**
`output count rows where ‘Region’ = “Ontario”`
	
**Output:** `1`

### Example 4: 

**DSL:**
```
if counts of rows < 50:
  new column ‘Profit’ = ‘Revenue’ - ‘Costs’
otherwise:
  output  summary
```

**Output:**
|Revenue|Costs|Region |Profit|
|-------|-----|-------|------|
|30000|40000|Ontario|10000|
|50000|20000|Alberta|30000|
|45000|50000|BC|-5000|
|15000|25000|Nova Scotia|10000|


### Example 5: 

**DSL:**
`output plot ‘Revenue’ vs ‘Costs’ by ‘Region’`

**Output:**
the plot will be displayed in the output md


## Tasks

### Easy task: 

Display how many rows are in the dataset and a basic summary

**Answer:**
```
load "sales.csv"
output count rows
output summary
```

### Hard task: 

Create a new column called Profit (Revenue - Costs).   
If the dataset has more than 1000 rows:   
    keep only the rows where the profit exceeds the median of the Profit column.   
    Plot Profit versus Revenue   
Otherwise, get the summary statistics of the dataset.   

**Answer:**
```
    new column ‘Profit’ = ‘Revenue’ - ‘Cost’
    if count of rows > 1000:
        keep rows where ‘Profit’ > median of ‘Profit’
        output plot ‘Profit’ vs ‘Revenue’
    otherwise:
        output summary
```




