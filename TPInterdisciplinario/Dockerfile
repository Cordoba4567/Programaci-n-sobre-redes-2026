
FROM eclipse-temurin:11-jdk

WORKDIR /app

COPY . .

RUN mkdir -p bin

RUN javac -encoding UTF-8 -d bin $(find src -name "*.java")

CMD ["java", "-cp", "bin", "Servidor.ServidorBatallaNaval"]
