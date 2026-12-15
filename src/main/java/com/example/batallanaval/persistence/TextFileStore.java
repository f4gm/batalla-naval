package com.example.batallanaval.persistence;

import com.example.batallanaval.persistence.exception.PersistenceException;

/**
 * Defines an abstraction for performing CRUD operations on plain text files.
 *
 * <p>Provides methods to create or update text files, retrieve their contents,
 * delete files, and check whether a file exists, without depending on a
 * specific file storage implementation.</p>
 */
public interface TextFileStore {

    /**
     * Creates a new text file or updates an existing one with the given content.
     *
     * @param path the location where the text file will be stored
     * @param content the text content to be written to the file
     * @throws PersistenceException if an error occurs while creating or writing the file
     */
    void save(String path, String content) throws PersistenceException;

    /**
     * Reads and returns the complete text content of the specified file.
     *
     * @param path the location of the file to be read
     * @return the complete text content stored in the file
     * @throws PersistenceException if the file cannot be found, accessed, or read
     */
    String read(String path) throws PersistenceException;

    /**
     * Deletes the file located at the specified path.
     *
     * @param path the location of the file to be deleted
     * @return {@code true} if the file existed and was successfully deleted; {@code false} if the file did not exist
     * @throws PersistenceException if an error occurs while deleting the file
     */
    boolean delete(String path) throws PersistenceException;

    /**
     * Checks whether a file exists at the specified path.
     *
     * @param path the location of the file to check
     * @return {@code true} if the file exists; {@code false} otherwise
     */
    boolean exists(String path);
}
