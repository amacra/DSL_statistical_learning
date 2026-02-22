# Single base: Maven + Java 21. We add R and tidyverse explicitly.
FROM maven:3.9-eclipse-temurin-21

# Install R + system deps, then tidyverse. First build: ~10-15 min (tidyverse is large).
RUN apt-get update && apt-get install -y --no-install-recommends \
    build-essential \
    r-base \
    libcurl4-openssl-dev libxml2-dev libssl-dev \
    libfontconfig1-dev libharfbuzz-dev libfribidi-dev libfreetype6-dev \
    libpng-dev libtiff5-dev libjpeg-dev && \
    Rscript -e "install.packages('tidyverse', repos='https://cloud.r-project.org', Ncpus=2)" && \
    Rscript -e "library(tidyverse)" || (echo "Build failed: tidyverse not installed" && exit 1) && \
    rm -rf /var/lib/apt/lists/* /tmp/* /var/tmp/*

WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY . .
RUN mvn compile -q

EXPOSE 8000

CMD ["mvn", "compile", "exec:java", "-Dexec.mainClass=frontend.ServerMain"]
