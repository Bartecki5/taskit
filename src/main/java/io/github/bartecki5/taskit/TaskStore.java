package io.github.bartecki5.taskit;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Magazyn zadań trzymany w pliku tekstowym.
 * Jedna linia = jedno zadanie w formacie: {@code id<TAB>0|1<TAB>tytuł}.
 */
public final class TaskStore {

    private static final String SEP = "\t";

    private final Path file;

    public TaskStore(Path file) {
        this.file = file;
    }

    /** Wszystkie zadania; pusta lista, gdy pliku jeszcze nie ma. */
    public List<Task> all() throws IOException {
        if (!Files.exists(file)) {
            return List.of();
        }
        List<Task> tasks = new ArrayList<>();
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (line.isBlank()) {
                continue;
            }
            String[] parts = line.split(SEP, 3);
            tasks.add(new Task(Integer.parseInt(parts[0]), parts[2], "1".equals(parts[1])));
        }
        return tasks;
    }

    /** Dodaje zadanie z kolejnym wolnym id. */
    public Task add(String title) throws IOException {
        List<Task> tasks = new ArrayList<>(all());
        int nextId = tasks.stream().mapToInt(Task::id).max().orElse(0) + 1;
        Task task = new Task(nextId, title, false);
        tasks.add(task);
        save(tasks);
        return task;
    }

    /** @return false, gdy zadania o takim id nie ma. */
    public boolean complete(int id) throws IOException {
        List<Task> tasks = new ArrayList<>(all());
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).id() == id) {
                tasks.set(i, new Task(id, tasks.get(i).title(), true));
                save(tasks);
                return true;
            }
        }
        return false;
    }

    /** @return false, gdy zadania o takim id nie ma. */
    public boolean remove(int id) throws IOException {
        List<Task> tasks = new ArrayList<>(all());
        if (!tasks.removeIf(task -> task.id() == id)) {
            return false;
        }
        save(tasks);
        return true;
    }

    private void save(List<Task> tasks) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Task task : tasks) {
            lines.add(task.id() + SEP + (task.done() ? "1" : "0") + SEP + task.title());
        }
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.write(file, lines, StandardCharsets.UTF_8);
    }

    /**
     * Usuwa wszystkie zadania oznaczone jako zrobione.
     *
     * @return liczba usuniętych zadań
     */
    public int clearCompleted() throws IOException {
        List<Task> tasks = new ArrayList<>(all());
        int before = tasks.size();
        tasks.removeIf(Task::done);
        int removed = before - tasks.size();
        if (removed > 0) {
            save(tasks);
        }
        return removed;
    }
}
