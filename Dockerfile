FROM gradle:7.3.3-jdk17 as gradlebuilder-clean
RUN mkdir /project
COPY . /project
WORKDIR /project
RUN ./gradlew bootJar -DskipTests


FROM azul/zulu-openjdk-alpine:17-jre
RUN mkdir /app
COPY --from=gradlebuilder-clean /project/build/libs/*.jar /app/app.jar
WORKDIR /app
CMD ["java", "-jar", "app.jar"]
