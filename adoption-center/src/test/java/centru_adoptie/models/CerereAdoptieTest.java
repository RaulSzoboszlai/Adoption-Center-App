package centru_adoptie.models;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.LocalDate;

public class CerereAdoptieTest {
    @Test
    void cerereNouaContineStatusSiData() {
        User user = new User("Raul", "raul@gmail.com", "1234567", Rol.ADOPTATOR);
        User admin = new User("Cristian", "admin@gmail.com", "parola1234", Rol.ADMIN);
        Animal animal = new Animal(Specie.CAINE, "Rex", 1, "mascul", "descriere");
        AnuntAdoptie anunt = new AnuntAdoptie(animal, admin, "Titlu1", "Descriere1");
        CerereAdoptie cerere = new CerereAdoptie(anunt, user);
        assertNotNull(cerere);
        Assertions.assertEquals(StatusCerere.IN_ASTEPTARE, cerere.getStatus());
        assertEquals(LocalDate.now(), cerere.getDataCerere());
    }

    @Test
    void schimbareStatus() {
        User user = new User("Raul", "raul@gmail.com", "1234567", Rol.ADOPTATOR);
        User admin = new User("Cristian", "admin@gmail.com", "parola1234", Rol.ADMIN);
        Animal animal = new Animal(Specie.CAINE, "Rex", 1, "mascul", "descriere");
        AnuntAdoptie anunt = new AnuntAdoptie(animal, admin, "Titlu1", "Descriere1");
        CerereAdoptie cerere = new CerereAdoptie(anunt, user);
        cerere.setStatus(StatusCerere.APROBATA);
        assertEquals(StatusCerere.APROBATA, cerere.getStatus());
    }

}
