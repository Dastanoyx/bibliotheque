package org.poo2.bibliotheque.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Fabrique de connexions JDBC. Les paramètres sont lus dans src/main/resources/db.properties
 * pour ne jamais écrire le mot de passe dans le code.
 */
public final class ConnexionBD {

    private static Properties config;

    private ConnexionBD() {
        // classe utilitaire : pas d'instance
    }

    public static Connection getConnexion() throws SQLException {
        Properties p = configuration();
        return DriverManager.getConnection(
                p.getProperty("db.url"),
                p.getProperty("db.user"),
                p.getProperty("db.password"));
    }

    private static synchronized Properties configuration() {
        if (config == null) {
            Properties p = new Properties();
            try (InputStream in = ConnexionBD.class.getResourceAsStream("/db.properties")) {
                if (in == null) {
                    throw new IllegalStateException(
                            "Fichier db.properties introuvable dans src/main/resources");
                }
                p.load(in);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            config = p;
        }
        return config;
    }
}
