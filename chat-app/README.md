# JavaFX Socket Chat App

This project contains a simple multi-client chat application using **Java**, **JavaFX**, **Sockets**, and **Threads**.

Structure:
- `server` package: `Server.java`, `ClientHandler.java` — a simple thread-per-client server.
- `client` package: `ChatClient.java` — JavaFX client that connects to the server.

## Build & Run (recommended with Maven)

1. Make sure you have **Java 17** (or change `maven.compiler.source` and target in `pom.xml`).
2. On **Windows**, ensure the JavaFX classifier in `pom.xml` is `win`. For Linux use `linux`, for macOS use `mac`.
3. To compile everything:
   ```
   mvn clean compile
   ```
4. To run the JavaFX client:
   ```
   mvn javafx:run -DmainClass=client.ChatClient
   ```
5. To run the server (from target/classes):
   ```
   java -cp target/classes server.Server
   ```

## Quick manual run (no Maven)
If you prefer not to use Maven, download the JavaFX SDK and use `--module-path` when compiling/running the client.

## Notes
- The `pom.xml` uses JavaFX 17.0.2. Adjust versions as needed.
- If your OS is not Windows, change the `<classifier>win</classifier>` entries in `pom.xml` to `linux` or `mac` before running Maven.
