package centru_adoptie.models;

/**
 * Reprezinta rolul unui utilizator in cadrul aplicatiei.
 * Rolul determina drepturile si functionalitatile disponibile
 * pentru fiecare tip de utilizator.
 */
public enum Rol {
    /** Utilizator cu drepturi administrative */
    ADMIN,

    /** Utilizator care poate depune cereri de adoptie */
    ADOPTATOR;
}
