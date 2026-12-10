package io.github.bartecki5.taskit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TaskStoreTest {

    @TempDir
    Path dir;

    private TaskStore store() {
        return new TaskStore(dir.resolve("tasks.tsv"));
    }

    @Test
    void pustyMagazynNieMaZadan() throws IOException {
        assertTrue(store().all().isEmpty());
    }

    @Test
    void dodaneZadaniaDostajaKolejneId() throws IOException {
        TaskStore store = store();
        assertEquals(1, store.add("kupic mleko").id());
        assertEquals(2, store.add("napisac CI").id());
        assertEquals(2, store.all().size());
    }

    @Test
    void zadanieDaSieOznaczycJakoZrobione() throws IOException {
        TaskStore store = store();
        int id = store.add("zrobic lekcje z gita").id();

        assertTrue(store.complete(id));
        assertTrue(store.all().getFirst().done());
    }

    @Test
    void zadanieDaSieUsunac() throws IOException {
        TaskStore store = store();
        int id = store.add("cos do usuniecia").id();

        assertTrue(store.remove(id));
        assertTrue(store.all().isEmpty());
    }

    @Test
    void operacjeNaNieistniejacymIdZwracajaFalse() throws IOException {
        TaskStore store = store();

        assertFalse(store.complete(42));
        assertFalse(store.remove(42));
    }

    @Test
    void pustyTytulJestOdrzucany() {
        assertThrows(IllegalArgumentException.class, () -> store().add("   "));
    }

    @Test
    void clearUsuwaTylkoZadaniaZrobione() throws IOException {
        TaskStore store = store();
        int zrobione = store.add("zadanie zrobione").id();
        store.add("zadanie otwarte");
        store.complete(zrobione);

        assertEquals(1, store.clearCompleted());

        List<Task> pozostale = store.all();
        assertEquals(1, pozostale.size());
        assertEquals("zadanie otwarte", pozostale.getFirst().title());
    }

    @Test
    void clearNaLiscieBezZrobionychNicNieUsuwa() throws IOException {
        TaskStore store = store();
        store.add("zadanie otwarte");

        assertEquals(0, store.clearCompleted());
        assertEquals(1, store.all().size());
    }
}
