package centru_adoptie.models;

import java.time.LocalDate;

/**
 * Reprezinta o cerere de adoptie in cadrul aplicatiei de adoptie.
 * Un obiect de tip {@code CerereAdoptie} poate fi:
 * 1) O cerere care urmeaza sa fie adaugata in baza de date.
 * 2) O cerere deja existenta, citita din baza de date.
 * Clasa contine informatii despre anuntul aplicat, utilizatorul care a aplicat,
 * data cererii, cat si statutul acesteia.
 */
public class CerereAdoptie {
    private Integer id;
    private AnuntAdoptie anunt;
    private User adoptator;
    private LocalDate dataCerere;
    private StatusCerere status;

    /**
     * Creeaza un obiect {@code CerereAdoptie} complet adica cu datele provenite din baza de date
     * @param id identificatorul unic al cererii de adoptie
     * @param anunt identificatorul pentru anuntul respeciv
     * @param adoptator identificatorul celui care doreste sa efectueze o adoptie
     * @param dataCerere data in care cererea a fost depusa
     * @param status statusul cererii: IN_ASTEPTARE, APROBATA, RESPINSA
     */
    public CerereAdoptie(Integer id, AnuntAdoptie anunt, User adoptator, LocalDate dataCerere, StatusCerere status) {
        this.id = id;
        this.anunt = anunt;
        this.adoptator = adoptator;
        this.dataCerere = dataCerere;
        this.status = status;
    }

    /**
     * Creeaza un obiect {@code CerereAdoptie} nou, care va fi salvat in baza de date
     * @param anunt anuntul accesat pentru adoptie
     * @param adoptator utilizatorul care doreste sa adopte
     */
    public CerereAdoptie(AnuntAdoptie anunt, User adoptator) {
        this.anunt = anunt;
        this.adoptator = adoptator;
        this.dataCerere = LocalDate.now();
        this.status = StatusCerere.IN_ASTEPTARE;
    }

    /**
     * Retuneaza identificatorul cererii de adoptie.
     * @return id-ul cererii
     */
    public Integer getId() {
        return id;
    }

    /**
     * Returneaza anuntul pentru care a aplicat.
     * @return anuntul
     */
    public AnuntAdoptie getAnuntId() {
        return anunt;
    }

    /**
     * Returneaza pe cel care a depus o cerere de adoptie.
     * @return adoptatorul
     */
    public User getAdoptatorId() {
        return adoptator;
    }

    /**
     * Returneaza data in care a fost depusa cererea.
     * @return data cererii
     */
    public LocalDate getDataCerere() {
        return dataCerere;
    }

    /**
     * Returneaza statutul cererii de adoptie.
     * @return statusul cererii
     */
    public StatusCerere getStatus() {
        return status;
    }

    /**
     * Seteaza identificatorul cererii.
     * @param id nou pentru cerere
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * Seteaza anuntul.
     * @param anunt noul anunt
     */
    public void setAnuntId(AnuntAdoptie anunt) {
        this.anunt = anunt;
    }

    /**
     * Seteaza identificatorul adoptatorului.
     * @param adoptator nou pentru adoptator
     */
    public void setAdoptatorId(User adoptator) {
        this.adoptator = adoptator;
    }

    /**
     * Seteaza data cererii.
     * @param dataCerere noua pentru cerere.
     */
    public void setDataCerere(LocalDate dataCerere) {
        this.dataCerere = dataCerere;
    }

    /**
     * Seteaza statusul cererii.
     * @param status nou pentru cerere
     */
    public void setStatus(StatusCerere status) {
        this.status = status;
    }

    /**
     * Returneaza o reprezentare sub forma de text a cererii.
     * @return cererea de adoptie sub forma de text
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Cerere Adoptie [id = ");
        sb.append(id).append(", anunt = ");
        sb.append(anunt).append(", adoptator = ");
        sb.append(adoptator).append(", dataCerere = ");
        sb.append(dataCerere).append(", status = ");
        sb.append(status).append("]\n");
        return sb.toString();
    }
}
