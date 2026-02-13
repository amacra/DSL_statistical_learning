library(tidyverse)
data <- read.csv("output/uploads/data.csv", stringsAsFactors = FALSE)
data <- data %>% select(Revenue)
data <- data %>% rename(Sale_all = Revenue)
outputs <- list()
outputs[[length(outputs) + 1]] <- summary(data)
outputs[[length(outputs) + 1]] <- ggplot(data, aes(x = Sale_all, y = Costs)) + geom_point()
plots_dir <- "output/public/plots"
if (!dir.exists(plots_dir)) dir.create(plots_dir, recursive = TRUE)
write.csv(data, "output/public/data.csv", row.names = FALSE)
if (file.exists("output/public/report.md")) file.remove("output/public/report.md")
file.create("output/public/report.md")
if (!exists("outputs")) outputs <- list()
for (i in seq_along(outputs)) {
  item <- outputs[[i]]
  if (inherits(item, "ggplot")) {
    img_file <- paste0(plots_dir, "/rendered-output-", i, ".png")
    ggsave(img_file, plot = item, width = 6, height = 4)
    cat('## Plot\n', file = "output/public/report.md", append = TRUE)
    cat(paste0('![](/output/plots/rendered-output-', i, '.png)\n\n'), file = "output/public/report.md", append = TRUE)
  } else {
    cat('## Summary\n', file = "output/public/report.md", append = TRUE)
    cat(paste0(capture.output(item), collapse = "\n"), file = "output/public/report.md", append = TRUE)
    cat('\n\n', file = "output/public/report.md", append = TRUE)
  }
}
