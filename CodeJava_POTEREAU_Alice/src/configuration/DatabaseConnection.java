package configuration;

import java.sql.*;
import java.util.Properties;
import java.io.FileInputStream;

public class DatabaseConnection {

    private static Connection connection;

    private DatabaseConnection() {
        // Singleton
    }

    public static Connection getInstance() {
        if (connection == null) {
            try {
                Properties props = new Properties();
                FileInputStream fis = new FileInputStream("src/configuration/config.txt");
                props.load(fis);

                connection = DriverManager.getConnection(
                        props.getProperty("db.url"),
                        props.getProperty("db.user"),
                        props.getProperty("db.password")
                );

                System.out.println("Connexion à PostgreSQL réussie");

            } catch (Exception e) {
                System.out.println("Erreur de connexion");
                e.printStackTrace();
            }
        }
        return connection;
    }
}
