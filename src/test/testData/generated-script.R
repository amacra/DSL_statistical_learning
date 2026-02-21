library(readr)
library(dplyr)
library(ggplot2)
data <- read_csv("src/test/testData/data.csv")
data <- data %>% select(Revenue, Costs)
outputs <- list()
outputs[[length(outputs) + 1]] <- ggplot(data, aes(x = Revenue, y = Costs)) + geom_point()
outputs[[length(outputs) + 1]] <- summary(data %>% select(Revenue, Costs))
if (!dir.exists("src/test/testData")) dir.create("src/test/testData", recursive = TRUE)
write_csv(data, "src/test/testData/new_data.csv")
if (file.exists("src/test/testData/results.md")) file.remove("src/test/testData/results.md")
file.create("src/test/testData/results.md")
for (i in seq_along(outputs)) {
  item <- outputs[[i]]
  if (inherits(item, "ggplot")) {
    ggsave("src/test/testData/rendered-output-01.png", plot = item, width = 6, height = 4)
    cat('## Plot\n', file = "src/test/testData/results.md", append = TRUE)
    cat(paste0('![](', "src/test/testData/rendered-output-01.png", ")\n\n"), file = "src/test/testData/results.md", append = TRUE)
  } else {
    cat('## Summary\n', file = "src/test/testData/results.md", append = TRUE)
    cat(paste0(capture.output(item), collapse = "\n"), file = "src/test/testData/results.md", append = TRUE)
    cat('\n\n', file = "src/test/testData/results.md", append = TRUE)
  }
}
