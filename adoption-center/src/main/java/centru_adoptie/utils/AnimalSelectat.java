package centru_adoptie.utils;

import centru_adoptie.models.Animal;

/**
 * Clasa AnimalSelectat este folosita ca sa pastram informatii despre animalul
 * selectat atunci cand realizam navigarea intre ecrane la formularul de adaugare
 * sau editare animal.
 * Ajuta pentru ca formularul trebuie sa stie daca utilizatorul:
 * 1) creeaza un animal nou (adica nu exista animal selectat, modEdit = false)
 * 2) creeaza un animal existent (exista animal selectat, modEdit = true)
 * Per total clasa tine minte asupra caruia se lucreaza si modul in care este
 * deschis formularul, pentru a nu transmite datele direct intre controllere.
 */
public class AnimalSelectat {
    private static Animal animal;
    private static boolean modEdit;

    private AnimalSelectat() {}

    /**
     * Seteaza un animal pentru editare. Este apelata cand utilizatorul (admin) apasa
     * butonul de edit din lista de animale
     * Salveaza animalul respectiv si deschide formularul in modul de editare.
     * @param a animalul care va fi editat
     */
    public static void setPentruEdit(Animal a) {
        animal = a;
        modEdit = true;
    }

    /**
     * Pregateste formularul pentru crearea unui animal nou.
     * Reseteaza animalul creat si seteaza modul edit pe fals, adica urmeaza creare,
     * astfel formularul va stii ca va face INSERT in loc de UPDATE.
     */
    public static void setPentruCreare() {
        animal = null;
        modEdit = false;
    }

    /**
     * Returneaza animalul selectat
     * @return animalul curent salvat
     */
    public static Animal getAnimal() { return animal; }

    /**
     * Indica daca formularul este in mod de editare
     * @return true daca se editeaza un animal sau flase daca se creeaza unul
     */
    public static boolean isModEdit() { return modEdit; }

    /**
     * Curata, adica reseteaza starea salvata in aceasta clasa
     * Este folosita dupa salvare sau la iesire de pe formular, ca sa nu ramana
     * datele vechi in memorie.
     */
    public static void curatare() {
        animal = null;
        modEdit = false;
    }
}
