package org.poo2.bibliotheque.dao;

/**
 * Erreur d'accès aux données. Exception non vérifiée : le reste de l'application
 * ne dépend pas de SQLException, donc pas de JDBC.
 */
public class DaoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DaoException(String message) {
        super(message);
    }

    public DaoException(String message, Throwable cause) {
        super(message, cause);
    }
}
