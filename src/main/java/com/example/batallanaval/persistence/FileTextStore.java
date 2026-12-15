package com.example.batallanaval.persistence;

import com.example.batallanaval.persistence.exception.PersistenceException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * File-based implementation of {@link TextFileStore} that stores and retrieves
 * plain text files using the UTF-8 character encoding.
 *
 * <p>Provides file operations using the Java NIO API. Parent directories
 * are automatically created when saving a file if they do not already exist.</p>
 */
public class FileTextStore implements TextFileStore {

    /**
     * {@inheritDoc}
     *
     * <p>Creates the parent directories if necessary and writes the provided
     * content to the specified file using UTF-8 encoding. If the file already
     * exists, its previous content is replaced.</p>
     *
     * @throws IllegalArgumentException if the path is null or blank, or if the content is null
     * @throws PersistenceException if an I/O error occurs while creating directories or writing the file
     */
    @Override
    public void save(String path, String content) throws PersistenceException {
        validatePath(path);
        if (content == null) {
            throw new IllegalArgumentException("Content must not be null");
        }
        try {
            Path filePath = Paths.get(path);
            Path parent = filePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent); // crea la carpeta si no existe
            }
            Files.writeString(filePath, content);
        } catch (IOException e) {
            throw new PersistenceException("Could not save file: " + path, e);
        }
    }

    /**
     * {@inheritDoc}
     *
     * <p>Reads all bytes from the specified file and converts them into
     * a string using UTF-8 encoding.</p>
     *
     * @throws IllegalArgumentException if the path is null or blank
     * @throws PersistenceException if an I/O error occurs while accessing or reading the file
     */
    @Override
    public String read(String path) throws PersistenceException {
        validatePath(path);
        try {
            byte[] bytes = Files.readAllBytes(Paths.get(path));
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PersistenceException("Could not read file: " + path, e);
        }
    }

    /**
     * {@inheritDoc}
     *
     * <p>Uses {@link Files#deleteIfExists(Path)} to remove the file if it exists.
     * The operation does not fail merely because the file is absent.</p>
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
     * {@inheritDoc}
     *
     * <p>Checks file existence using the Java NIO API.</p>
     *
     * @throws IllegalArgumentException if the path is null or blank
     */
    @Override
    public boolean exists(String path) {
        validatePath(path);
        return Files.exists(Paths.get(path));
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