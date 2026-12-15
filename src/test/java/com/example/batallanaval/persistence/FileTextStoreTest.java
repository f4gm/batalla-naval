package com.example.batallanaval.persistence;

import com.example.batallanaval.persistence.exception.PersistenceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FileTextStoreTest {

    @TempDir
    Path tempDir; // carpeta temporal creada por JUnit

    private TextFileStore store;

    @BeforeEach
    void setUp() {
        store = new FileTextStore(); // cada test arranca con una instancia limpia
    }

    @Test
    void saveAndRead_shouldReturnSameContent() throws PersistenceException {
        String path = tempDir.resolve("player.txt").toString();

        store.save(path, "Juan");
        String result = store.read(path);

        assertEquals("Juan", result);
    }

    @Test
    void save_shouldUpdateExistingFile() throws PersistenceException {
        String path = tempDir.resolve("player.txt").toString();

        store.save(path, "Juan");
        store.save(path, "Ana"); // Update (sobrescribe)

        assertEquals("Ana", store.read(path));
    }

    @Test
    void delete_shouldRemoveFileAndReturnTrue() throws PersistenceException {
        String path = tempDir.resolve("player.txt").toString();
        store.save(path, "dato");

        boolean deleted = store.delete(path);

        assertTrue(deleted);
        assertFalse(store.exists(path));
    }

    @Test
    void delete_whenFileDoesNotExist_shouldReturnFalse() throws PersistenceException {
        String path = tempDir.resolve("missing.txt").toString();

        boolean deleted = store.delete(path);

        assertFalse(deleted);
    }

    @Test
    void exists_shouldReflectFilePresence() throws PersistenceException {
        String path = tempDir.resolve("player.txt").toString();

        assertFalse(store.exists(path));
        store.save(path, "x");
        assertTrue(store.exists(path));
    }

    @Test
    void read_whenFileDoesNotExist_shouldThrowPersistenceException() {
        String path = tempDir.resolve("missing.txt").toString();

        PersistenceException ex = assertThrows(
                PersistenceException.class,
                () -> store.read(path)
        );

        assertTrue(ex.getMessage().contains("Could not read file"));
        assertNotNull(ex.getCause()); // aquí se ve la IOException original (marcada de Java)
    }

    @Test
    void save_whenPathIsNull_shouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> store.save(null, "x"));
    }
}
