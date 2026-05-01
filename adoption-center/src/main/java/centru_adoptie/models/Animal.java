package centru_adoptie.models;

/**
 * Reprezinta un animal din centrul de adoptie
 * Un obiect de tip {@code Animal} poate sa fie:
 * 1) Un animal nou, care urmeaza sa fie adaugat in baza de date
 * 2) Un animal deja existent, citit din baza de date
 * Clasa contine informatii referitoare la specie, nume, varsta, sex, descriere si statusul de adoptie
 */
public class Animal {
    private Integer id;
    private Specie specie;
    private String nume;
    private int varsta;
    private String sex;
    private String descriere;
    private boolean adoptat;

    /**
     * Creeaza un obiect {@code Animal} complet, adica atunci cand datele provin
     * din baza de date
     * @param id identificatorul unic
     * @param specie specia animalului
     * @param nume numele animalului
     * @param varsta varsta animalului
     * @param sex sexul animalului
     * @param descriere descrierea animalului
     * @param adoptat statusul de adoptie
     */
    public Animal(Integer id, Specie specie, String nume, int varsta, String sex, String descriere, boolean adoptat) {
        this.id = id;
        this.specie = specie;
        this.nume = nume;
        this.varsta = varsta;
        this.sex = sex;
        this.descriere = descriere;
        this.adoptat = adoptat;
    }

    /**
     * Creeaza un obiect {@code Animal} nou, care urmeaza sa fie adaugat in baza de date
     * @param specie specia animalului
     * @param nume numele animalului
     * @param varsta varsta animalului
     * @param sex sexul animalului
     * @param descriere descrierea animalului
     */
    public Animal(Specie specie, String nume, int varsta, String sex, String descriere) {
        this.specie = specie;
        this.nume = nume;
        this.varsta = varsta;
        this.sex = sex;
        this.descriere = descriere;
        this.adoptat = false;
    }

    /**
     * Returneaza identificatorul animalului.
     * @return id-ul animalului
     */
    public Integer getId() {
        return id;
    }

    /**
     * Returneaza specia animalului.
     * @return specia animalului
     */
    public Specie getSpecie() {
        return specie;
    }

    /**
     * Returneaza numele animalului.
     * @return numele animalului
     */
    public String getNume() {
        return nume;
    }

    /**
     * Returneaza varsta animalului.
     * @return numele animalului
     */
    public int getVarsta() {
        return varsta;
    }

    /**
     * Returneaza sexul animalului.
     * @return sexul animalului
     */
    public String getSex() {
        return sex;
    }

    /**
     * Returneaza descrierea animalului.
     * @return descrierea animalului
     */
    public String getDescriere() {
        return descriere;
    }

    /**
     * Returneaza daca un animal este adoptat sau nu.
     * @return {@code true} daca animalul este adoptat
     *         {@code false} daca animalul nu e adoptat
     */
    public boolean getAdoptat() {
        return adoptat;
    }

    /**
     * Seteaza identificatorul animalului.
     * @param id noul id al animalului
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * Seteaza specia animalului.
     * @param specie specie noua a animalului
     */
    public void setSpecie(Specie specie) {
        this.specie = specie;
    }

    /**
     * Seteaza numele animalului.
     * @param nume numele nou al animalului
     */
    public void setNume(String nume) {
        this.nume = nume;
    }

    /**
     * Seteaza varsta animalului.
     * @param varsta varsta noua a animalului
     */
    public void setVarsta(int varsta) {
        this.varsta = varsta;
    }

    /**
     * Seteaza sexul animalului.
     * @param sex sexul nou al animalului
     */
    public void setSex(String sex) {
        this.sex = sex;
    }

    /**
     * Seteaza descrierea animalului.
     * @param descriere descriere noua a animalului
     */
    public void setDescriere(String descriere) {
        this.descriere = descriere;
    }

    /**
     * Seteaza daca animalul a fost adoptat.
     * @param adoptat {@code true} daca animalul este adoptat
     */
    public void setAdoptat(boolean adoptat) {
        this.adoptat = adoptat;
    }

    /**
     * Returneaza o reprezentare sub forma de text a animalului.
     * @return nume urmat de specie
     */
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Animal [id = ");
        sb.append(id).append(", specie = ");
        sb.append(specie).append(", nume = ");
        sb.append(nume).append(", varsta = ");
        sb.append(varsta).append(", sex = ");
        sb.append(sex).append("]\n");
        return sb.toString();
    }

}
