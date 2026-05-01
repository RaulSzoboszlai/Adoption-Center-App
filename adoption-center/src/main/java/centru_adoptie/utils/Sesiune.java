package centru_adoptie.utils;

import centru_adoptie.models.User;


/**
 * Clasa Sesiune are rolul de retine utilizatorul autentificat in aplicatie pe durata
 * rularii. O folosim astfel incat, fiecare controller sau serviciu sa poata afla rapid
 * cine e utilizatorul curent.
 * Ea gestioneaza un obiect de tip User, care reprezinta contul activ si ofera metode
 * pentru a-l obtine, seta, sau sterge la logout. Constructorul e privat pentru a
 * preveni instantierea clasei, deoarece totul se face static, iar Sesiune nu e un
 * obiect, ci un manager global.
 */
public class Sesiune {
    private static User utilizatorCurent;

    private Sesiune() {}

    /**
     * Returneaza utilizatorul care este logat in momentul respectiv.
     * @return obiectul User corespunzator sesiunii active
     */
    public static User getUtilizatorCurent() {
        return utilizatorCurent;
    }

    /**
     * Seteaza utilizatorul curent dupa autentificare, reprezentand inceputul unei sesiuni
     * @param utilizator obiectul User care tocmai s-a logat
     */
    public static void setUtilizatorCurent(User utilizator) {
        utilizatorCurent = utilizator;
    }

    /**
     * Curata sesiunea activa, folosita practic pentru logout.
     * Dupa apelul metodei aplicatia nu mai are niciun utilizator logat.
     */
    public static void curatare() {
        utilizatorCurent = null;
    }

}
