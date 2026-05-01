package centru_adoptie.services;

import centru_adoptie.models.Rol;
import centru_adoptie.models.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

public class UserServiceTest {
    private UserService userService;
    private String email1 = "test1@gmail.com";
    private String email2 = "test2@gmail.com";
    private String email3 = "test3@gmail.com";

    @BeforeEach
    void pregatire() {
        userService = new UserService();
        curatareDb();
    }

    @AfterEach
    void curatare() {
        curatareDb();
    }

    void curatareDb() {
        String sql = "DELETE FROM users WHERE email in (?, ?, ?)";
        try(Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email1);
            statement.setString(2, email2);
            statement.setString(3, email3);
            statement.executeUpdate();
        } catch(SQLException e) {
            e.printStackTrace();
        }
    }

    @Test
    void verificareRegister() {
        boolean executat = userService.register("Test User1", email1, "123456", Rol.ADOPTATOR);
        assertTrue(executat);
    }

    @Test
    void emailDuplicat() {
        assertTrue(userService.register("Test User1", email1, "123456", Rol.ADOPTATOR));
        assertFalse(userService.register("Test User1.2", email1, "654321", Rol.ADOPTATOR));
    }

    @Test
    void verificareLogin() {
        userService.register("Test User2", email2, "123456", Rol.ADMIN);
        User u1 = userService.login(email2, "123456");
        assertNotNull(u1);
        assertEquals("Test User2", u1.getNume());
        assertEquals(email2, u1.getEmail());
        assertEquals(Rol.ADMIN, u1.getRol());

        userService.register("Test User3", email3, "123456", Rol.ADOPTATOR);
        User u2 = userService.login(email3, "123456");
        assertNotNull(u2);
        assertEquals("Test User3", u2.getNume());
        assertEquals(email3, u2.getEmail());
        assertEquals(Rol.ADOPTATOR, u2.getRol());
    }

    @Test
    void loginParolaGresita() {
        userService.register("Test User1", email1, "123456", Rol.ADOPTATOR);
        User u = userService.login(email1, "parolaGresita");
        assertNull(u);
    }
}
