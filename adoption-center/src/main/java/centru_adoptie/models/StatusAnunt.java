package centru_adoptie.models;

/**
 * Reprezinta statusul unui anunt de adoptie.
 * Un anunt poate fi activ sau inchis, in functie de disponibilitatea animalului.
 */
public enum StatusAnunt {
    /** Anuntul este activ si poate primi cereri de adoptie */
    ACTIV,

    /** Anuntul este inchis si nu mai accepta cereri */
    INCHIS
}
