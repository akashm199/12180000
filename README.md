# Shayari Banner Studio

A Java 17 and Spring Boot web app for creating portrait shayari banners. Enter a title and either two or four lines, choose a color theme, preview the design in your browser, and generate a 1080 × 1920 PNG.

## Run locally

Set the folder where generated banners should be saved in `src/main/resources/application.properties`:

```properties
banner.output-directory=/path/to/your/banner-folder
```

The default is `./generated-banners`, relative to the application's working directory. You can also override it with the `BANNER_OUTPUT_DIRECTORY` environment variable.

Build and run with Java 17 and Maven:

```bash
mvn clean package
java -jar target/shayari-banner-studio.jar
```

Open [http://localhost:8080](http://localhost:8080) to use the editor. The generated PNG is downloaded by the browser and a copy is written to the configured server folder.

## HTTP API

`POST /api/banner` accepts JSON and responds with the generated PNG. The same image is also saved in the configured server folder. The `X-Banner-File-Name` response header contains its server-side filename.

```bash
curl -X POST http://localhost:8080/api/banner \
  -H 'Content-Type: application/json' \
  --data '{"title":"Khamoshi","lines":["Kuch baatein khamoshi mein bhi kahi jaati hain","Dil ki dhadkan sunne wale samajh jaate hain"],"theme":"midnight"}' \
  --output khamoshi.png
```

The `--output` path is on the machine running `curl`; the server-side copy goes to `banner.output-directory`. `theme` can be `midnight`, `sunset`, `rose`, or `forest`. The `lines` array must contain exactly two or four non-empty lines.

Java 17 clients can request and save the returned PNG with `HttpClient`:

```java
var client = java.net.http.HttpClient.newHttpClient();
var request = java.net.http.HttpRequest.newBuilder(
        java.net.URI.create("http://localhost:8080/api/banner"))
    .header("Content-Type", "application/json")
    .POST(java.net.http.HttpRequest.BodyPublishers.ofString(
        "{\"title\":\"Khamoshi\",\"lines\":[\"First line\",\"Second line\"],\"theme\":\"midnight\"}"))
    .build();
var response = client.send(request, java.net.http.HttpResponse.BodyHandlers.ofByteArray());
if (response.statusCode() != 200) {
    throw new IllegalStateException("Banner request failed: " + response.statusCode());
}
java.nio.file.Files.write(java.nio.file.Path.of("khamoshi.png"), response.body());
```
