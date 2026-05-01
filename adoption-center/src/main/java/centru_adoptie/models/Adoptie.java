package centru_adoptie.models;

import java.time.LocalDate;

/**
 * Reprezinta o adoptie realizata in cadrul aplicatiei de adoptie.
 * Un obiect de tip {@code Adoptie} poate fi:
 * 1) O adoptie noua care urmeaza sa fie salvata in baza de date.
 * 2) O adoptie existenta care este citita din baza de date si care are id.
 * Clasa retine informatii despre anuntul de adoptie, utilizatorul adoptator,
 * administratorul care a aprobat adoptia si data la care a avut loc adoptia.
 */
public class Adoptie {
    private Integer id;
    private AnuntAdoptie anunt;
    private User adoptator;
    private User admin;
    private LocalDate dataAdoptie;

    /**
     * Creeaza un obiect {@code Adoptie} complet, cu datele provenite din baza de date.
     * @param id identificatorul unic al adoptiei
     * @param anunt identificatorul anuntului de adoptie
     * @param adoptator identificatorul utilizatorului adoptator
     * @param admin identificatorul administratorului
     * @param dataAdoptie data la care a fost realizata adoptia
     */
    public Adoptie(Integer id, AnuntAdoptie anunt, User adoptator, User admin, LocalDate dataAdoptie) {
        this.id = id;
        this.anunt = anunt;
        this.adoptator = adoptator;
        this.admin = admin;
        this.dataAdoptie = dataAdoptie;
    }

    /**
     * Creeaza un obiect {@code Adoptie} nou care va fi salvat in baza de date.
     * Data adoptiei este setata automat la data curenta.
     * @param anunt identificatorul anuntului de adoptie
     * @param adoptator identificatorul utilizatorului adoptator
     * @param admin identificatorul administratorului
     */
    public Adoptie(AnuntAdoptie anunt, User adoptator, User admin) {
        this.anunt = anunt;
        this.adoptator = adoptator;
        this.admin = admin;
        this.dataAdoptie = LocalDate.now();
    }

    /**
     * Returneaza identificatorul unic al adoptiei.
     * @return id-ul adoptiei
     */
    public Integer getId() {
        return id;
    }

    /**
     * Returneaza anuntul de adoptie.
     * @return anuntul
     */
    public AnuntAdoptie getAnunt() {
        return anunt;
    }

    /**
     * Returneaza utilizatorul adoptator.
     * @return adoptatorul
     */
    public User getAdoptator() {
        return adoptator;
    }

    /**
     * Returneaza administratorul.
     * @return administratorul
     */
    public User getAdminId() {
        return admin;
    }

    /**
     * Returneaza data la care a avut loc adoptia.
     * @return data adoptiei
     */
    public LocalDate getDataAdoptie() {
        return dataAdoptie;
    }

    /**
     * Seteaza identificatorul adoptiei.
     * @param id nou pentru adoptie
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * Seteaza anuntul de adoptie.
     * @param anunt noul anunt
     */
    public void setAnunt(AnuntAdoptie anunt) {
        this.anunt = anunt;
    }

    /**
     * Seteaza utilizatorului adoptator.
     * @param adoptator noul adoptator
     */
    public void setAdoptator(User adoptator) {
        this.adoptator = adoptator;
    }

    /**
     * Seteaza administratorul.
     * @param admin noul administrator
     */
    public void setAdminId(User admin) {
        this.admin = admin;
    }

    /**
     * Seteaza data adoptiei.
     * @param dataAdoptie noua pentru adoptie
     */
    public void setDataAdoptie(LocalDate dataAdoptie) {
        this.dataAdoptie = dataAdoptie;
    }

    /**
     * Returneaza o reprezentare sub forma de text a adoptiei.
     * @return adoptia sub forma de text
     */
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Adoptie [id = ");
        sb.append(id).append(", anunt = ");
        sb.append(anunt).append(", adoptator = ");
        sb.append(adoptator).append(", admin = ");
        sb.append(admin).append(", dataAdoptie = ");
        sb.append(dataAdoptie).append("]\n");
        return sb.toString();
    }
}
