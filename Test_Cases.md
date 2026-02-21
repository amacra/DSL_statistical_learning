
Here are DSL snippets you can copy and run. Use `load "output/uploads/data.csv"` if you upload `data.csv` (or change the path to match your file).

---

**1. Load + summary**
```
load "output/uploads/data.csv"
output summary
```

---

**2. Select columns**
```
load "output/uploads/data.csv"
use columns 'Region', 'Revenue'
output summary of 'Revenue'
```

---

**3. Drop columns**
```
load "output/uploads/data.csv"
drop columns 'Category'
output summary
```

---

**4. Filter rows (keep)**
```
load "output/uploads/data.csv"
keep rows where 'Region' = "BC"
output summary of 'Revenue'
```

---

**5. Filter rows (drop)**
```
load "output/uploads/data.csv"
drop rows where 'Region' = "Alberta"
output summary
```

---

**6. Filter with compound condition**
```
load "output/uploads/data.csv"
keep rows where 'Region' = "BC" and 'Revenue' > 1000
output summary of 'Revenue'
```

---

**7. New column (arithmetic)**
```
load "output/uploads/data.csv"
new column 'Margin' as 'Profit' / 'Revenue'
output summary of 'Margin'
```

---

**8. New column (boolean)**
```
load "output/uploads/data.csv"
new column 'Profitable' as 'Profit' > 0
output summary of 'Profitable'
```

---

**9. Rename column**
```
load "output/uploads/data.csv"
rename 'Revenue' to 'Sales'
output summary of 'Sales'
```

---

**10. Sort rows**
```
load "output/uploads/data.csv"
sort by 'Revenue':descending
output summary of 'Revenue'
```

---

**11. Statistics in condition**
```
load "output/uploads/data.csv"
keep rows where 'Profit' > mean of 'Profit'
output summary of 'Profit'
```

---

**12. Scatter plot**
```
load "output/uploads/data.csv"
output scatter plot of 'Revenue' vs 'Cost'
```

---

**13. Bar chart**
```
load "output/uploads/data.csv"
output bar chart of 'Region'
```

---

**14. Histogram**
```
load "output/uploads/data.csv"
output histogram of 'Revenue'
```

---

**15. Conditional branching**
```
load "output/uploads/data.csv"
if count rows >= 3:
    output summary of 'Revenue'
otherwise:
    output summary of 'Cost'
```

---

**16. Function**
```
load "output/uploads/data.csv"
define FilterRegion(region:text):
    keep rows where 'Region' = region
    output summary of 'Revenue'
FilterRegion("BC")
```

---

**17. Output text and number**
```
load "output/uploads/data.csv"
output "Mean Revenue:"
output mean of 'Revenue'
```

---

**18. Count rows**
```
load "output/uploads/data.csv"
output "Total rows:"
output count rows
output "BC rows:"
output count rows where 'Region' = "BC"
```

---

These assume a CSV with columns `Revenue`, `Cost`, `Profit`, `Region`, `Category` (e.g. `data.csv`).