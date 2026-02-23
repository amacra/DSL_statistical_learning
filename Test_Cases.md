
Here are DSL snippets you can copy and run. Use `load "data.csv"` if you upload `data.csv` (or change the path to match your file).

---

**1. Load + summary**
```
load "data.csv"
output summary
```

---

**2. Select columns**
```
load "data.csv"
use columns 'Region', 'Revenue'
output summary of 'Revenue'
```

---

**3. Drop columns**
```
load "data.csv"
drop columns 'Category'
output summary
```

---

**4. Filter rows (keep)**
```
load "data.csv"
keep rows where 'Region' = "BC"
output summary of 'Revenue'
```

---

**5. Filter rows (drop)**
```
load "data.csv"
drop rows where 'Region' = "Alberta"
output summary
```

---

**6. Filter with compound condition**
```
load "data.csv"
keep rows where 'Region' = "BC" and 'Revenue' > 1000
output summary of 'Revenue'
```

---

**7. New column (arithmetic)**
```
load "data.csv"
new column 'Margin' as 'Profit' / 'Revenue'
output summary of 'Margin'
```

---

**8. New column (boolean)**
```
load "data.csv"
new column 'Profitable' as 'Profit' > 0
output summary of 'Profitable'
```

---

**9. Rename column**
```
load "data.csv"
rename 'Revenue' to 'Sales'
output summary of 'Sales'
```

---

**10. Sort rows**
```
load "data.csv"
sort by 'Revenue':descending
output summary of 'Revenue'
```

---

**11. Statistics in condition**
```
load "data.csv"
keep rows where 'Profit' > mean of 'Profit'
output summary of 'Profit'
```

---

**12. Scatter plot**
```
load "data.csv"
output scatter plot of 'Revenue' vs 'Cost'
```

---

**13. Bar chart**
```
load "data.csv"
output bar chart of 'Region'
```

---

**14. Histogram**
```
load "data.csv"
output histogram of 'Revenue'
```

---

**15. Conditional branching**
```
load "data.csv"
if count rows >= 3:
    output summary of 'Revenue'
otherwise:
    output summary of 'Cost'
```

---

**16. Function**
```
load "data.csv"
define FilterRegion(region:text):
    keep rows where 'Region' = region
    output summary of 'Revenue'
FilterRegion("BC")
```

---

**17. Output text and number**
```
load "data.csv"
output "Mean Revenue:"
output mean of 'Revenue'
```

---

**18. Count rows**
```
load "data.csv"
output "Total rows:"
output count rows
output "BC rows:"
output count rows where 'Region' = "BC"
```

---

**19. Multi-step pipeline (filter + new column + sort + summary)**
```
load "data.csv"
keep rows where 'Revenue' > 1000
new column 'Margin' as 'Profit' / 'Revenue'
sort by 'Margin':descending
output summary of 'Revenue', 'Profit', 'Margin'
```

---

**20. Compound filter with `or`**
```
load "data.csv"
keep rows where ('Region' = "BC" and 'Revenue' > 1000) or 'Region' = "Ontario"
output summary of 'Revenue'
```

---

**21. Coloured scatter plot**
```
load "data.csv"
output scatter plot of 'Revenue' vs 'Costs' by 'Region'
```

---

**22. Coloured bar chart**
```
load "data.csv"
output bar chart of 'Category' by 'Region'
```

---

**23. Nested conditionals**
```
load "data.csv"
if mean of 'Profit' > 0:
    output "Overall profitable"
    if count rows where 'Profit' < 0 > 0:
        output "But some rows are unprofitable:"
        keep rows where 'Profit' < 0
        output summary of 'Profit'
    otherwise:
        output "Every row is profitable"
otherwise:
    output "Overall unprofitable"
    output summary of 'Costs'
```

---

**24. else if chain**
```
load "data.csv"
if count rows >= 10:
    output "Large dataset"
    output summary
else if count rows >= 3:
    output "Medium dataset"
    output summary of 'Revenue', 'Profit'
otherwise:
    output "Small dataset"
    output summary of 'Revenue'
```

---

**25. Function with multiple parameters**
```
load "data.csv"
define AnalyzeRegion(region:text, minRevenue:number):
    keep rows where 'Region' = region and 'Revenue' > minRevenue
    new column 'Margin' as 'Profit' / 'Revenue'
    sort by 'Revenue':descending
    output summary of 'Revenue', 'Margin'
AnalyzeRegion("BC", 1000)
```

---

**26. Function with conditional logic**
```
load "data.csv"
define RegionReport(region:text, showPlot:boolean):
    keep rows where 'Region' = region
    output summary of 'Revenue', 'Profit'
    if showPlot:
        output scatter plot of 'Revenue' vs 'Costs'
    otherwise:
        output "Plot skipped"
RegionReport("BC", true)
```

---

**27. Function calling another function**
```
load "data.csv"
define CleanData(col:column):
    drop rows where col = missing
define FullReport(region:text):
    CleanData('Revenue')
    keep rows where 'Region' = region
    new column 'Margin' as 'Profit' / 'Revenue'
    output summary of 'Revenue', 'Margin'
FullReport("BC")
```

---

**28. Multi-column sort**
```
load "data.csv"
sort by 'Region':ascending, 'Revenue':descending
output summary of 'Region', 'Revenue'
```

---

**29. Rename multiple columns**
```
load "data.csv"
rename 'Revenue', 'Costs' to 'Sales', 'Expenses'
new column 'Net' as 'Sales' - 'Expenses'
output summary of 'Sales', 'Expenses', 'Net'
```

---

**30. Statistics as condition operands**
```
load "data.csv"
keep rows where 'Revenue' > mean of 'Revenue'
output "Rows above average revenue:"
output count rows
output "Their median profit:"
output median of 'Profit'
output summary of 'Revenue', 'Profit'
```

---

**31. Drop missing values then analyze**
```
load "data.csv"
drop rows where 'Revenue' = missing
drop rows where 'Costs' = missing
new column 'Profit_Recalc' as 'Revenue' - 'Costs'
keep rows where 'Profit_Recalc' > 0
sort by 'Profit_Recalc':descending
output summary of 'Profit_Recalc'
```

---

**32. Multiple outputs (text + stats + plot)**
```
load "data.csv"
output "=== Revenue Analysis ==="
output "Mean:"
output mean of 'Revenue'
output "Median:"
output median of 'Revenue'
output "Std Dev:"
output sd of 'Revenue'
output histogram of 'Revenue'
```

---

**33. Boolean column + filter on it**
```
load "data.csv"
new column 'HighRevenue' as 'Revenue' > mean of 'Revenue'
new column 'LowCost' as 'Costs' < median of 'Costs'
output summary of 'HighRevenue', 'LowCost'
output bar chart of 'HighRevenue'
```

---

**34. Full pipeline: rename, compute, filter, sort, visualize**
```
load "data.csv"
rename 'Revenue' to 'Sales'
new column 'Margin' as 'Profit' / 'Sales'
keep rows where 'Margin' > 0
sort by 'Margin':descending
output summary of 'Sales', 'Profit', 'Margin'
output scatter plot of 'Sales' vs 'Profit' by 'Region'
```

---

**35. Conditional output with count rows where**
```
load "data.csv"
output "BC rows:"
output count rows where 'Region' = "BC"
output "High-revenue rows:"
output count rows where 'Revenue' > 1000
if count rows where 'Revenue' > 1000 >= 2:
    output "Multiple high-revenue entries found"
    keep rows where 'Revenue' > 1000
    output summary of 'Revenue'
otherwise:
    output "Few high-revenue entries"
```

---

**36. Column arithmetic with multiple operations**
```
load "data.csv"
new column 'CostRatio' as 'Costs' / 'Revenue'
new column 'ForecastError' as 'Forecast' - 'Actual'
new column 'PricePerUnit' as 'Revenue' / 'Sales'
output summary of 'CostRatio', 'ForecastError', 'PricePerUnit'
```

---

These assume a CSV with columns `Region`, `Revenue`, `Costs`, `Category`, `Price`, `Forecast`, `Actual`, `Profit`, `Status`, `Sales`, `Value` (e.g. `data.csv`).

---

## whales.csv Test Cases

These use `whales.csv` with columns `Species`, `Location`, `Length_m`, `Weight_kg`, `Population`, `Status`, `Year_Observed`, `Diet`, `Migration`.

---

**W1. Load + summary**
```
load "whales.csv"
output summary
```

---

**W2. Select columns**
```
load "whales.csv"
use columns 'Species', 'Length_m', 'Weight_kg'
output summary
```

---

**W3. Filter by location**
```
load "whales.csv"
keep rows where 'Location' = "Pacific"
output summary of 'Species', 'Length_m'
```

---

**W4. Sort by weight**
```
load "whales.csv"
sort by 'Weight_kg':descending
output summary of 'Species', 'Weight_kg'
```

---

**W5. New column (ratio)**
```
load "whales.csv"
new column 'WeightPerMeter' as 'Weight_kg' / 'Length_m'
output summary of 'Species', 'WeightPerMeter'
```

---

**W6. Filter with statistic**
```
load "whales.csv"
keep rows where 'Weight_kg' > mean of 'Weight_kg'
output "Heavy whales:"
output count rows
output summary of 'Species', 'Weight_kg'
```

---

**W7. Bar chart of locations**
```
load "whales.csv"
output bar chart of 'Location'
```

---

**W8. Scatter plot**
```
load "whales.csv"
output scatter plot of 'Length_m' vs 'Weight_kg'
```

---

**W9. Coloured scatter plot**
```
load "whales.csv"
output scatter plot of 'Length_m' vs 'Weight_kg' by 'Location'
```

---

**W10. Histogram**
```
load "whales.csv"
output histogram of 'Population'
```

---

**W11. Rename + new column**
```
load "whales.csv"
rename 'Length_m' to 'Length'
new column 'LengthCm' as 'Length' * 100
output summary of 'Species', 'Length', 'LengthCm'
```

---

**W12. Drop column + filter**
```
load "whales.csv"
drop columns 'Year_Observed', 'Diet'
keep rows where 'Status' = "Endangered"
output summary
```

---

**W13. Conditional on count**
```
load "whales.csv"
if count rows where 'Location' = "Arctic" >= 2:
    output "Multiple Arctic species"
    keep rows where 'Location' = "Arctic"
    output summary of 'Species', 'Population'
otherwise:
    output "Few Arctic species"
```

---

**W14. Count rows**
```
load "whales.csv"
output "Total species:"
output count rows
output "Pacific species:"
output count rows where 'Location' = "Pacific"
```

---

**W15. Multi-step pipeline**
```
load "whales.csv"
keep rows where 'Migration' = "Yes"
new column 'WeightPerMeter' as 'Weight_kg' / 'Length_m'
sort by 'WeightPerMeter':descending
output summary of 'Species', 'Weight_kg', 'Length_m', 'WeightPerMeter'
```