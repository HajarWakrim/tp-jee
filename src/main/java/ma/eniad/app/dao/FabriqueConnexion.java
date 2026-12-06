package ma.eniad.app.dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Fournit des connexions JDBC à partir de src/main/resources/db.properties. */
public final class FabriqueConnexion {

    private static final Properties CONFIG = new Properties();

    static {
        try (InputStream in = FabriqueConnexion.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException(
                        "db.properties introuvable : copiez db.properties.example en db.properties");
            }
            CONFIG.load(in);
            Class.forName("com.mysql.cj.jdbc.Driver");   // utile dans une application web
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Configuration de la base impossible", e);
        }
    }

    private FabriqueConnexion() {
    }

    public static Connection getConnexion() throws SQLException {
        return DriverManager.getConnection(
                CONFIG.getProperty("db.url"),
                CONFIG.getProperty("db.user"),
                CONFIG.getProperty("db.password"));
    }
}
