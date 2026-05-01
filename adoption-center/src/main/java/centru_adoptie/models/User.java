package centru_adoptie.models;

/**
 * Reprezinta un utilizator in cadrul aplicatiei de adoptie
 * Un obiect de tip {@code User} poate fi:
 * 1) Un utilizator nou creat la inregistrare care nu are un id initial.
 * 2) Un utilizator existent care e citit din baza de date si care are id.
 * Clasa retine informatii cu privire la nume, email, parola, cat si rolul utilizatorului.
 */
public class User {
    private Integer id;
    private String nume;
    private String email;
    private String parola;
    private Rol rol;

    /**
     * Creeaza un obiect {@code User} complet, adica cu datele provenite din baza de date
     * @param id identificatorul unic al utilizatorului
     * @param nume numele utilizatorului
     * @param email adresa de email specifica utilizatorului
     * @param parola parola utilizatorului
     * @param rol rolul utilizatorului
     */
    public User(Integer id, String nume, String email, String parola, Rol rol) {
        this.id = id;
        this.nume = nume;
        this.email = email;
        this.parola = parola;
        this.rol = rol;
    }

    /**
     * Creeaza un obiect {@code User} nou care va fi salvat in baza de date
     * @param nume numele utilizatorului
     * @param email adresa de email specifica utilizatorului
     * @param parola parola utilizatrului
     * @param rol rolul utilizatorului
     */
    public User(String nume, String email, String parola, Rol rol) {
        this.nume = nume;
        this.email = email;
        this.parola = parola;
        this.rol = rol;
    }

    /**
     * Returneaza identificatorul unic al utilizatorului.
     * @return id-ul utilizatorului
     */
    public Integer getId() {
        return id;
    }

    /**
     * Returneaza numele utilizatorului.
     * @return numele utilizatorului
     */
    public String getNume() {
        return nume;
    }

    /**
     * Returneaza adresa de email a utilizatorului.
     * @return email-ul utilizatorului
     */
    public String getEmail() {
        return email;
    }

    /**
     * Returneaza parola utilizatorului.
     * @return parola utilizatorului
     */
    public String getParola() {
        return parola;
    }

    /**
     * Returneaza rolul utilizatorului
     * @return rolul utilizatorului
     */
    public Rol getRol() {
        return rol;
    }

    /**
     * Seteaza identificatorul utilizatorului
     * @param id nou pentru utilizator
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * Seteaza numele utilizatorului.
     * @param nume nou pentru utilizator
     */
    public void setNume(String nume) {
        this.nume = nume;
    }

    /**
     * Seteaza email-ul utilizatorului.
     * @param email noul email pentru utilizator
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Seteaza parola utilizatorului.
     * @param parola noua parola a utilizatorului
     */
    public void setParola(String parola) {
        this.parola = parola;
    }

    /**
     * Seteaza rolul utilizatorului.
     * @param rol noul rol al utilizatorului
     */
    public void setRol(Rol rol) {
        this.rol = rol;
    }

    /**
     * Returneaza o reprezentare sub forma de text a utilizatorului.
     * @return reprezentare sub forma de text
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Utilizator [id = ");
        sb.append(id).append(", nume = ");
        sb.append(nume).append(", email = ");
        sb.append(email).append(", rol = ");
        sb.append(rol).append("]\n");
        return sb.toString();
    }

}
