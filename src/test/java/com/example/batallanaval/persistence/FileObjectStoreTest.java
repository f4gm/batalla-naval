package com.example.batallanaval.persistence;

import com.example.batallanaval.persistence.exception.PersistenceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.Serializable;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FileObjectStoreTest {

    @TempDir
    Path tempDir;

    private ObjectStore store;

    // DTO simple solo para la prueba (simula lo que luego será el estado del juego)
    static class PlayerData implements Serializable {
        private static final long serialVersionUID = 1L;
        String nickname;
        int sunkShips;

        PlayerData(String nickname, int sunkShips) {
            this.nickname = nickname;
            this.sunkShips = sunkShips;
        }
    }

    @BeforeEach
    void setUp() {
        store = new FileObjectStore();
    }

    @Test
    void saveAndLoad_shouldRestoreObjectState() throws PersistenceException {
        String path = tempDir.resolve("player.dat").toString();
        PlayerData original = new PlayerData("Juan", 3);

        store.save(path, original);
        PlayerData loaded = store.load(path, PlayerData.class);

        assertEquals("Juan", loaded.nickname);
        assertEquals(3, loaded.sunkShips);
    }

    @Test
    void load_whenFileDoesNotExist_shouldThrowPersistenceException() {
        String path = tempDir.resolve("missing.dat").toString();

        PersistenceException ex = assertThrows(PersistenceException.class,
                () -> store.load(path, PlayerData.class));

        assertNotNull(ex.getCause());
    }

    @Test
    void save_whenObjectIsNull_shouldThrowIllegalArgumentException() {
        String path = tempDir.resolve("x.dat").toString();

        assertThrows(IllegalArgumentException.class, () -> store.save(path, null));
    }
}