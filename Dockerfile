# The Huurheld backend as a container. The database runs in its own container (see docker-compose.yml).
# Base image: a JDK 25, which the Amper build needs.
FROM eclipse-temurin:25-jdk

WORKDIR /app

# The Amper wrapper (./kotlin) downloads its tools with curl; the JDK image does not include it.
RUN apt-get update \
 && apt-get install -y --no-install-recommends curl ca-certificates \
 && rm -rf /var/lib/apt/lists/*

# Copy the project. .dockerignore keeps .env (your secrets) and build output out of the image.
COPY . .

# Download Amper and all dependencies now, so the container starts without waiting for a download.
RUN ./kotlin build

EXPOSE 9876

# Default: start the server. docker compose run --rm app ./kotlin test runs the tests instead.
CMD ["./kotlin", "run"]
