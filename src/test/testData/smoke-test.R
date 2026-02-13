library(tidyverse)

csv_path <- "src/test/testData/data.csv"
stopifnot(file.exists(csv_path))

data <- read_csv(csv_path, show_col_types = FALSE)

# Simple transformation to ensure tidyverse pipeline works
result <- data %>% select(Region, Revenue)

# Ensure we actually read and transformed data
stopifnot(nrow(result) > 0)
cat("OK\n")
