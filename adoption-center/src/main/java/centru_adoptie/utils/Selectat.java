package centru_adoptie.utils;

import centru_adoptie.models.AnuntAdoptie;

/**
 * Clasa Selectat e folosita ca sa pastram temporar anuntul de adoptie selectat
 * atunci cand utilizatorul navigheaza intre ecrane. Ea salveaza anuntul asupra caruia
 * se lucreaza in momentul respectiv, adica cand utilizatorul vrea sa vada detalii sau
 * sa trimita o cerere de adoptie pentru anunt.
 * Datele despre un anunt nu trebuie transmise direct intre controllere, ci pot sa fie
 * accesate direct din aceasta clasa oriunde este nevoie.
 */
public class Selectat {
    private static AnuntAdoptie anunt;

    private Selectat() {}

    /**
     * Salveaza anuntul selectat si este apelata de obicei cand utilizatorul
     * alege un anunt din lista.
     * @param a anuntul de adoptie selectat
     */
    public static void setAnunt(AnuntAdoptie a) {
        anunt = a;
    }

    /**
     * Returneaza anntul salvat care e selectat.
     * @return anuntul curent
     */
    public static AnuntAdoptie getAnunt() {
        return anunt;
    }

    /**
     * Reseteaza anuntul salvat. Este folositoare dupa ce s-a terminat procesul
     * referitor la acel anunt sau cand se inchide fluxul in care era folosit.
     */
    public static void curatare() {
        anunt = null;
    }
}
