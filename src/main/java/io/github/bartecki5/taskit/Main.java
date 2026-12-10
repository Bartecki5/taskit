package io.github.bartecki5.taskit;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

/** Wejście do CLI: add | list | done | rm. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws IOException {
        Path file = Path.of(System.getProperty("user.home"), ".taskit", "tasks.tsv");
        TaskStore store = new TaskStore(file);

        String command = args.length == 0 ? "list" : args[0];
        switch (command) {
            case "add" -> add(store, args);
            case "list" -> list(store);
            case "done" -> done(store, args);
            case "rm" -> remove(store, args);
            case "clear" -> clear(store);
            default -> System.err.println(
                    "nieznana komenda: " + command + " (dostępne: add | list | done | rm | clear)");
        }
    }

    private static void add(TaskStore store, String[] args) throws IOException {
        if (args.length < 2) {
            System.err.println("użycie: taskit add <tytuł>");
            return;
        }
        Task task = store.add(String.join(" ", Arrays.copyOfRange(args, 1, args.length)));
        System.out.printf("dodano #%d %s%n", task.id(), task.title());
    }

    private static void list(TaskStore store) throws IOException {
        List<Task> tasks = store.all();
        if (tasks.isEmpty()) {
            System.out.println("brak zadań");
            return;
        }
        for (Task task : tasks) {
            System.out.printf("#%d [%s] %s%n", task.id(), task.done() ? "x" : " ", task.title());
        }
    }

    private static void done(TaskStore store, String[] args) throws IOException {
        int id = requireId(args);
        System.out.println(store.complete(id) ? "zrobione #" + id : "nie ma zadania #" + id);
    }

    private static void remove(TaskStore store, String[] args) throws IOException {
        int id = requireId(args);
        System.out.println(store.remove(id) ? "usunięto #" + id : "nie ma zadania #" + id);
    }

    private static int requireId(String[] args) {
        if (args.length < 2) {
            throw new IllegalArgumentException("podaj id zadania");
        }
        return Integer.parseInt(args[1]);
    }

    private static void clear(TaskStore store) throws IOException {
        int removed = store.clearCompleted();
        System.out.printf("usunięto zakończonych zadań: %d%n", removed);
    }
}
