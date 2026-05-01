package centru_adoptie.services;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;

/**
 * Service-ul AdoptieService se ocupa de finalizarea unei adoptii atunci cand adminul accepta o cerere
 * 1) Afla pentru ce anunt si ce adoptator este cererea aprobata
 * 2) Inregistreaza adoptia in tabela adoptii
 * 3) Marcheaza cererea ca aprobata
 * 4) Respinge automat celelalte cereri ramase pe anuntul respectiv
 * 5) Inchide anuntul, astfel sa nu mai poata primi cereri
 * 6) Marcheaza animalul ca adoptat
 * Operatiile sunt rulate intr-p tranzactie, ca sa nu ramana baza de date intr-o stare nefinalizata
 * daca apare vreo eroare pe parcurs.
 */
public class AdoptieService {
    /**
     * Finalizeaza o adoptie cand adminul aproba o cerere. Metoda ruleaza mai multe update-uri
     * si inserari intr-o tranzactie, astfel incat toate modificarile sa fie aplicate impreuna.
     * @param idCerere id-ul cererii care a fost aprobata
     * @param idAdmin id-ul adminului care aproba cererea si finalizeaza adoptia
     * @return true daca s-a finalizat adoptia cu succes sau false in caz contrar
     */
    public boolean finalizeazaAdoptie(int idCerere, int idAdmin) {
        String sqlGetAnuntSiAdoptator = """
                SELECT id_anunt, id_adoptator
                FROM cereri_adoptie
                WHERE id_cerere = ?
                """;
        String sqlAdoptie = """
                INSERT INTO adoptii (id_anunt, id_adoptator, id_admin, data_adoptie)
                VALUES (?, ?, ?, ?)
                """;
        String sqlUpdateCerereAprobata = "UPDATE cereri_adoptie SET status = 'APROBATA' WHERE id_cerere = ?";
        String sqlRespingeAltele = """
                UPDATE cereri_adoptie
                SET status = 'RESPINSA'
                WHERE id_anunt = ? AND id_cerere <> ? AND status = 'IN_ASTEPTARE'
                """;
        String sqlInchideAnunt = """
                UPDATE anunturi_adoptie
                SET status = 'INCHIS'
                WHERE id_anunt = ?
                """;
        String sqlAdoptatAnimal = """
                UPDATE animale a
                JOIN anunturi_adoptie an ON an.id_animal = a.id_animal
                SET a.adoptat = 1
                WHERE an.id_anunt = ?
                """;
        Date data = Date.valueOf(LocalDate.now());
        try(Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int idAnunt;
                int idAdoptator;

                try(PreparedStatement statement = connection.prepareStatement(sqlGetAnuntSiAdoptator)) {
                    statement.setInt(1, idCerere);
                    try(ResultSet rs = statement.executeQuery()) {
                        if(!rs.next()) {
                            connection.rollback();
                            return false;
                        }
                        idAnunt = rs.getInt("id_anunt");
                        idAdoptator = rs.getInt("id_adoptator");
                    }
                }

                try(PreparedStatement statement = connection.prepareStatement(sqlAdoptie)) {
                    statement.setInt(1, idAnunt);
                    statement.setInt(2, idAdoptator);
                    statement.setInt(3, idAdmin);
                    statement.setDate(4, data);

                    int inserareAdoptie = statement.executeUpdate();
                    if(inserareAdoptie != 1) {
                        connection.rollback();
                        return false;
                    }
                }

                try(PreparedStatement statement = connection.prepareStatement(sqlUpdateCerereAprobata)) {
                    statement.setInt(1, idCerere);

                    int update = statement.executeUpdate();
                    if(update != 1) {
                        connection.rollback();
                        return false;
                    }
                }

                try(PreparedStatement statement = connection.prepareStatement(sqlRespingeAltele)) {
                    statement.setInt(1, idAnunt);
                    statement.setInt(2, idCerere);
                    statement.executeUpdate();
                }

                try(PreparedStatement statement = connection.prepareStatement(sqlInchideAnunt)) {
                    statement.setInt(1, idAnunt);
                    statement.executeUpdate();
                }

                try(PreparedStatement statement = connection.prepareStatement(sqlAdoptatAnimal)) {
                    statement.setInt(1, idAnunt);
                    statement.executeUpdate();
                }
                connection.commit();
                return true;

            } catch (Exception e) {
                connection.rollback();
                e.printStackTrace();
                return false;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
