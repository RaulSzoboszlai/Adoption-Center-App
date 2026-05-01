package centru_adoptie.models;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class AdoptieTest {
    @Test
    void adoptieCuData() {
        User user = new User("Raul", "raul@gmail.com", "1234567", Rol.ADOPTATOR);
        User admin = new User("Cristian", "admin@gmail.com", "parola1234", Rol.ADMIN);
        Animal animal = new Animal(Specie.CAINE, "Rex", 1, "mascul", "descriere");
        AnuntAdoptie anuntAdoptie = new AnuntAdoptie(animal, admin, "titlu", "descrieree");
        Adoptie adoptie = new Adoptie(anuntAdoptie, user, admin);
        assertNotNull(adoptie);
        assertEquals(anuntAdoptie, adoptie.getAnunt());
        assertEquals(user, adoptie.getAdoptator());
        assertEquals(admin, adoptie.getAdminId());
        assertEquals(LocalDate.now(), adoptie.getDataAdoptie());
    }

    @Test
    void schimbareDateAdoptie() {
        User user = new User("Raul", "raul@gmail.com", "1234567", Rol.ADOPTATOR);
        User admin = new User("Cristian", "admin@gmail.com", "parola1234", Rol.ADMIN);
        Animal animal = new Animal(Specie.CAINE, "Rex", 1, "mascul", "descriere");
        User user2 = new User("Raul2", "raul@gmail.com", "1234567", Rol.ADOPTATOR);
        User admin2 = new User("Cristian2", "admin@gmail.com", "parola1234", Rol.ADMIN);
        Animal animal2 = new Animal(Specie.CAINE, "Rex2", 1, "mascul", "descriere");
        AnuntAdoptie anuntAdoptie = new AnuntAdoptie(animal, admin, "titlu", "descrieree");
        AnuntAdoptie anuntAdoptie2 = new AnuntAdoptie(animal, admin, "titlu2", "descrieree2");
        Adoptie adoptie = new Adoptie(anuntAdoptie, user, admin);
        adoptie.setAnunt(anuntAdoptie2);
        adoptie.setAdoptator(user2);
        adoptie.setAdminId(admin2);
        assertEquals(anuntAdoptie2, adoptie.getAnunt());
        assertEquals(user2, adoptie.getAdoptator());
        assertEquals(admin2, adoptie.getAdminId());
    }
}
