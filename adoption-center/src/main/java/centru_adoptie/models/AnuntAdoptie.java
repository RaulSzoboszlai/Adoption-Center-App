package centru_adoptie.models;

import java.time.LocalDate;

/**
 * Reprezinta un anunt de adoptie in cadrul aplicatiei de adoptie.
 * Un obiect de tip {@code AnuntAdoptie} poate fi:
 * 1) Un anunt nou creat de un administrator, care nu are inca un id.
 * 2) Un anunt existent, citit din baza de date, care are id si status.
 * Clasa retine informatii despre animalul disponibil pentru adoptie,
 * administratorul care a creat anuntul, continutul acestuia si statusul sau.
 */
public class AnuntAdoptie {
    private Integer id;
    private Animal animal;
    private User admin;
    private String titlu;
    private String descriere;
    private LocalDate dataAnunt;
    private StatusAnunt status;

    /**
     * Creeaza un obiect {@code AnuntAdoptie} complet, cu datele provenite din baza de date.
     * @param id identificatorul unic al anuntului
     * @param animal identificatorul animalului
     * @param admin identificatorul administratorului
     * @param titlu titlul anuntului
     * @param descriere descrierea anuntului
     * @param dataAnunt data la care a fost creat anuntul
     * @param status statusul anuntului
     */
    public AnuntAdoptie(Integer id, Animal animal, User admin, String titlu, String descriere, LocalDate dataAnunt, StatusAnunt status) {
        this.id = id;
        this.animal = animal;
        this.admin = admin;
        this.titlu = titlu;
        this.descriere = descriere;
        this.dataAnunt = dataAnunt;
        this.status = status;
    }

    /**
     * Creeaza un obiect {@code AnuntAdoptie} nou care va fi salvat in baza de date.
     * Data anuntului este setata automat la data curenta, iar statusul este ACTIV.
     * @param animal identificatorul animalului
     * @param admin identificatorul administratorului
     * @param titlu titlul anuntului
     * @param descriere descrierea anuntului
     */
    public AnuntAdoptie(Animal animal, User admin, String titlu, String descriere) {
        this.animal = animal;
        this.admin = admin;
        this.titlu = titlu;
        this.descriere = descriere;
        this.dataAnunt = LocalDate.now();
        this.status = StatusAnunt.ACTIV;
    }

    /**
     * Returneaza identificatorul anuntului.
     * @return id-ul anuntului
     */
    public Integer getId() {
        return id;
    }

    /**
     * Returneaza animalul asociat anuntului.
     * @return animalul
     */
    public Animal getAnimal() {
        return animal;
    }

    /**
     * Returneaza administratorul.
     * @return administratorul
     */
    public User getAdminId() {
        return admin;
    }

    /**
     * Returneaza titlul anuntului.
     * @return titlul anuntului
     */
    public String getTitlu() {
        return titlu;
    }

    /**
     * Returneaza descrierea anuntului.
     * @return descrierea anuntului
     */
    public String getDescriere() {
        return descriere;
    }

    /**
     * Returneaza data la care a fost creat anuntul.
     * @return data anuntului
     */
    public LocalDate getDataAnunt() {
        return dataAnunt;
    }

    /**
     * Returneaza statusul anuntului.
     * @return statusul anuntului
     */
    public StatusAnunt getStatus() {
        return status;
    }

    /**
     * Seteaza identificatorul anuntului.
     * @param id nou pentru anunt
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * Seteaza animalul.
     * @param animal noul animal
     */
    public void setAnimalId(Animal animal) {
        this.animal = animal;
    }

    /**
     * Seteaza administratorul.
     * @param admin noul administrator
     */
    public void setAdminId(User admin) {
        this.admin = admin;
    }

    /**
     * Seteaza titlul anuntului.
     * @param titlu nou pentru anunt
     */
    public void setTitlu(String titlu) {
        this.titlu = titlu;
    }

    /**
     * Seteaza descrierea anuntului.
     * @param descriere noua pentru anunt
     */
    public void setDescriere(String descriere) {
        this.descriere = descriere;
    }

    /**
     * Seteaza data anuntului.
     * @param dataAnunt noua pentru anunt
     */
    public void setDataAnunt(LocalDate dataAnunt) {
        this.dataAnunt = dataAnunt;
    }

    /**
     * Seteaza statusul anuntului.
     * @param status nou pentru anunt
     */
    public void setStatus(StatusAnunt status) {
        this.status = status;
    }

    /**
     * Verifica daca anuntul este activ.
     * @return true daca statusul este ACTIV, false in caz contrar
     */
    public boolean esteActiv() {
        if(status == StatusAnunt.ACTIV)
            return true;
        return false;
    }

    /**
     * Returneaza o reprezentare sub forma de text a anuntului.
     * @return anuntul sub forma de text
     */
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Anunt adoptie [id = ");
        sb.append(id).append(", animal = ");
        sb.append(animal).append(", admin = ");
        sb.append(admin).append(", titlu = ");
        sb.append(titlu).append(", descriere = ");
        sb.append(descriere).append(", dataAnunt = ");
        sb.append(dataAnunt).append(", stautus = ");
        sb.append(status).append("]\n");
        return sb.toString();
    }
}
