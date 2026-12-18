package com.example.batallanaval.persistence;

import com.example.batallanaval.persistence.exception.PersistenceException;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * File-based implementation of {@link ObjectStore} that persists Java objects
 * using serialization.
 * <p> Objects are stored in files using {@link ObjectOutputStream} and retrieved
 * using {@link ObjectInputStream}. Parent directories are created automatically
 * when saving an object if they do not already exist.</p>
 */
public class FileObjectStore implements ObjectStore {

    /**
     * {@inheritDoc}
     *
     * <p>Creates the parent directories if necessary and writes the serialized
     * object to the specified file. Existing files at the given location
     * are overwritten.</p>
     *
     * @throws IllegalArgumentException if the path is null or blank, or if the object is null
     * @throws PersistenceException if an I/O error occurs while creating directories or writing the serialized object
     */
    @Override
    public void save(String path, Serializable object) throws PersistenceException {
        validatePath(path);
        if (object == null) {
            throw new IllegalArgumentException("object must not be null");
        }
        Path filePath = Paths.get(path);
        try {
            Path parent = filePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (OutputStream os = Files.newOutputStream(filePath);
                 ObjectOutputStream oos = new ObjectOutputStream(os)) {
                oos.writeObject(object);
            }
        } catch (IOException e) {
            throw new PersistenceException("Could not serialize object to: " + path, e);
        }
    }

    /**
     * {@inheritDoc}
     *
     * <p>Reads the serialized object from the specified file and casts it
     * to the requested type. The input streams are automatically closed
     * after the operation.</p>
     *
     * @throws IllegalArgumentException if the path is null or blank, or if the specified type is null
     * @throws PersistenceException if an I/O error occurs, the object's class cannot be found, or the deserialized object is not compatible with the requested type
     */
    @Override
    public <T extends Serializable> T load(String path, Class<T> type) throws PersistenceException {
        validatePath(path);
        if (type == null) {
            throw new IllegalArgumentException("type must not be null");
        }
        try (InputStream is = Files.newInputStream(Paths.get(path));
             ObjectInputStream ois = new ObjectInputStream(is)) {
            Object obj = ois.readObject();
            return type.cast(obj);
        } catch (IOException | ClassNotFoundException e) {
            throw new PersistenceException("Could not deserialize object from: " + path, e);
        } catch (ClassCastException e) {
            throw new PersistenceException("Deserialized object is not of type: " + type.getName(), e);
        }
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if the path is null or blank
     */
    @Override
    public boolean exists(String path) {
        validatePath(path);
        return Files.exists(Paths.get(path));
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if the path is null or blank
     * @throws PersistenceException if an I/O error occurs while deleting the file
     */
    @Override
    public boolean delete(String path) throws PersistenceException {
        validatePath(path);
        try {
            return Files.deleteIfExists(Paths.get(path));
        } catch (IOException e) {
            throw new PersistenceException("Could not delete file: " + path, e);
        }
    }

    /**
     * Validates that the provided file path is not null or blank.
     *
     * @param path the file path to validate
     * @throws IllegalArgumentException if the path is null or contains only whitespace
     */
    private void validatePath(String path) {
        if (path == null || path.trim().isEmpty()) {
            throw new IllegalArgumentException("path must not be null or empty");
        }
    }
}
