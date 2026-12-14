FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app

COPY src ./src
RUN mkdir -p out \
    && find src -name '*.java' > sources.txt \
    && javac -d out @sources.txt \
    && rm sources.txt \
    && cp src/skillgap/web/style.css out/skillgap/web/

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=build /app/out ./out

ENV PORT=80
ENV DATA_DIR=/tmp/skill-gap-data
EXPOSE 80

CMD ["java", "-cp", "out", "skillgap.Main"]
