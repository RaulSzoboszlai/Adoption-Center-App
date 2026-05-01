package centru_adoptie.models;

/**
 * Reprezinta statusul unei cereri de adoptie.
 * Acest enum defineste starile posibile prin care poate trece
 * o cerere de adoptie in cadrul aplicatiei.
 */
public enum StatusCerere {
    /** Cererea a fost trimisa si se asteapta o decizie */
    IN_ASTEPTARE,

    /** Cererea a fost aprobata de un administrator */
    APROBATA,

    /** Cererea a fost respinsa de un administrator */
    RESPINSA
}
