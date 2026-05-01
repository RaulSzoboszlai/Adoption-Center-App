package centru_adoptie.services;

import centru_adoptie.models.Rol;
import centru_adoptie.models.User;
import java.sql.*;

/**
 * Se ocupa de utilizatori la nivel de baza de date.
 * 1) Inregistreaza un cont nou
 * 2) Autentifare
 * 3) Verificare daca un email exista deja
 * 4) Asigurarea ca exista un cont de admin in sistem
 * E legatura dintre aplicatie si tabela users. E locul unde se creeaza un obiect User
 * pe baza datelor din baza de date.
 */
public class UserService {
    /**
     * Creeaza un utilizator nou in baza de date. Primeste datele despre utilizator
     * apoi le salveaza in tabela users. Rolul e transformat in text ca sa corepsunda
     * cu structura bazei de date.
     * @param nume nume user
     * @param email email user
     * @param parola parola user
     * @param rol rol user
     * @return true daca adaugarea a reusit sau false in caz contrar
     */
    public boolean register(String nume, String email, String parola, Rol rol) {
        String sql = "INSERT INTO users (nume, email, parola, rol) VALUES (?, ?, ?, ?)";

        try(Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, nume);
            statement.setString(2, email);
            statement.setString(3, parola);
            statement.setString(4, rol == Rol.ADMIN ? "admin" : "adoptator");

            int rows = statement.executeUpdate();
            return rows > 0;
        } catch(SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Verifica datele de login, iar daca sunt corecte returneaza utilizatorul gasit in
     * baza de date. Se cauta randul cu email-ul si parola potrivita in users si se
     * construieste obiectul User, dar fara parola. Se pune null in loc de parola.
     * @param email email-ul care se cauta
     * @param parola parola care se cauta
     * @return obiect User daca autentifacarea reuseste sau null in caz contrar
     */
    public User login(String email, String parola) {
        String sql = "SELECT * FROM users WHERE email = ? AND parola = ?";

        try(Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            statement.setString(2, parola);

            ResultSet rs = statement.executeQuery();
            if(rs.next()) {
                int id = rs.getInt("id_user");
                String nume = rs.getString("nume");
                String rolStr = rs.getString("rol");
                Rol rol = "admin".equalsIgnoreCase(rolStr) ? Rol.ADMIN : Rol.ADOPTATOR;

                return new User(id, nume, email, null, rol);
            }
        } catch(SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Verifica daca un email exista deja asociat unui alt cont.
     * Folosita pentru a nu crea conturi identice.
     * @param email email-ul care se cauta
     * @return true daca email-ul exista in baza de date sau flase in caz contrar
     */
    public boolean existaEmail(String email) {
        String sql = "SELECT 1 FROM users WHERE email = ?";
        try(Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            ResultSet rs = statement.executeQuery();
            return rs.next();
        } catch(SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Se asigura ca exista un cont de admin in sistem. Email-ul si parola
     * adminului sunt preluate din environment variables, iar daca nu exista
     * un admin cu acele date se creeaza automat unul cu ele.
     * Folosita pentru a avea mereu un admin in aplicatie.
     */
    public void asiguraExistentaAdmin() {
        String emailAdmin = System.getenv("ADMIN_EMAIL");
        String parolaAdmin = System.getenv("ADMIN_PAROLA");

        if(existaEmail(emailAdmin)) {
            return;
        }

        register("Administrator", emailAdmin, parolaAdmin, Rol.ADMIN);
    }
}
