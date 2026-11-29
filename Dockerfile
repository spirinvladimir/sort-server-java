FROM eclipse-temurin:25-jdk AS build
WORKDIR /src
COPY MergeSort.java Server.java ./
RUN javac -d out MergeSort.java Server.java \
 && jar --create --file app.jar --main-class Server -C out .

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /src/app.jar app.jar
CMD ["java", "-Xmx128m", "-jar", "app.jar"]