# taskit

Mały CLI do zarządzania listą zadań. Projekt powstał jako nauka pełnego obiegu
pracy: git → GitHub → issues → pull requesty → CI → release.

## Wymagania

- JDK 21+
- Maven 3.9+

## Budowanie i testy

```bash
mvn test
mvn package
```

## Użycie

```bash
java -jar target/taskit-0.1.0-SNAPSHOT.jar add "kupić mleko"
java -jar target/taskit-0.1.0-SNAPSHOT.jar list
java -jar target/taskit-0.1.0-SNAPSHOT.jar done 1
java -jar target/taskit-0.1.0-SNAPSHOT.jar rm 1
java -jar target/taskit-0.1.0-SNAPSHOT.jar clear
```

Zadania trzymane są w pliku `~/.taskit/tasks.tsv`.
