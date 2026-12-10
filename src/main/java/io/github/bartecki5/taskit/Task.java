package io.github.bartecki5.taskit;

/** Jedno zadanie na liście. Rekord, bo to tylko dane. */
public record Task(int id, String title, boolean done) {

    public Task {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("tytuł zadania nie może być pusty");
        }
    }
}
