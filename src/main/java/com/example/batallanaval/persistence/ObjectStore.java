package com.example.batallanaval.persistence;

import com.example.batallanaval.persistence.exception.PersistenceException;

import java.io.Serializable;

/**
 * Defines an abstraction for storing and retrieving Java objects
 * through serialization.
 */
public interface ObjectStore {

    /**
     * Serializes and saves an object to the specified storage location.
     *
     * @param path the location where the serialized object will be stored
     * @param object the serializable object to be saved
     * @throws PersistenceException if an error occurs during serialization or while saving the object
     */
    void save(String path, Serializable object) throws PersistenceException;

    /**
     * Loads and deserializes an object from the specified storage location.
     *
     * @param path the location from which the object will be retrieved
     * @param type the expected class of the object to be loaded
     * @param <T> the type of the object, which must implement {@link Serializable}
     * @return the deserialized object, cast to the specified type
     * @throws PersistenceException if an error occurs while retrieving or deserializing the object, or if it cannot be cast to the specified type
     */
    <T extends Serializable> T load(String path, Class<T> type) throws PersistenceException;

    /**
     * Checks whether a serialized object exists at the specified location.
     *
     * @param path location of the object to check
     * @return {@code true} if the object exists; {@code false} otherwise
     */
    boolean exists(String path);

    /**
     * Deletes the serialized object stored at the specified location.
     *
     * @param path location of the object to delete
     * @return {@code true} if the file existed and was deleted; {@code false} if it did not exist
     * @throws PersistenceException if an I/O error occurs while deleting the object
     */
    boolean delete(String path) throws PersistenceException;
}
