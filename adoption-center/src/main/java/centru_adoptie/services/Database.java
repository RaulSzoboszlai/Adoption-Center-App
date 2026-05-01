package centru_adoptie.services;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clasa Database e responsabila de conexiunea cu baza de date. Are ca atribute
 * adresa bazei de date, utiliztorul si parola care sunt setate ca environment variables
 * si logica de creare si reutilizare a conexiunii. Aplicatia nu trebuie sa stie cum se
 * face conexiunea, ci doar sa o ceara prin getConnection().
 */
public class Database {

    private static final String URL = "jdbc:mysql://localhost:3306/centru_adoptie?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = System.getenv("DB_USER");
    private static final String PAROLA = System.getenv("DB_PAROLA");

    private static Connection connection;

    /**
     * Returneaza conexiunea activa la baza de date. Daca nu exista o conexiune se
     * creeaza una cu DriverManger. Daca exista una, doar se reutilizeaza.
     * Metoda e folosita de toate serviciile care interactioneaza cu baza de date.
     * @return conexiune valida catre baza de date
     * @throws SQLException daca apare o eroare
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL, USER, PAROLA);
        }
        return connection;
    }
}
