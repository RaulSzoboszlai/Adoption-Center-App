package centru_adoptie.models;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class AnuntAdoptieTest {
    @Test
    void anuntActivCuData() {
        User admin = new User("Cristian", "admin@gmail.com", "parola1234", Rol.ADMIN);
        Animal animal = new Animal(Specie.CAINE, "Rex", 1, "mascul", "descriere");
        AnuntAdoptie anunt = new AnuntAdoptie(animal, admin, "Titlu1", "Descriere1");
        assertNotNull(anunt);
        assertEquals("Titlu1", anunt.getTitlu());
        assertEquals("Descriere1", anunt.getDescriere());
        assertEquals(StatusAnunt.ACTIV, anunt.getStatus());
        assertTrue(anunt.esteActiv());
        assertEquals(LocalDate.now(), anunt.getDataAnunt());
    }

    @Test
    void schimbareStatus() {
        User admin = new User("Cristian", "admin@gmail.com", "parola1234", Rol.ADMIN);
        Animal animal = new Animal(Specie.CAINE, "Rex", 1, "mascul", "descriere");
        AnuntAdoptie anunt = new AnuntAdoptie(animal, admin, "Titlu1", "Descriere1");
        anunt.setStatus(StatusAnunt.INCHIS);
        assertEquals(StatusAnunt.INCHIS, anunt.getStatus());
    }

    @Test
    void schimbareTitluSiDescriere() {
        User admin = new User("Cristian", "admin@gmail.com", "parola1234", Rol.ADMIN);
        Animal animal = new Animal(Specie.CAINE, "Rex", 1, "mascul", "descriere");
        AnuntAdoptie anunt = new AnuntAdoptie(animal, admin, "Titlu1", "Descriere1");
        anunt.setTitlu("Titlu2");
        anunt.setDescriere("Descriere2");
        assertEquals("Titlu2", anunt.getTitlu());
        assertEquals("Descriere2", anunt.getDescriere());
    }
}
