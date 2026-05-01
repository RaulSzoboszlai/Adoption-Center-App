package centru_adoptie.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import centru_adoptie.controllers.AdminCereriController;
import centru_adoptie.controllers.UserCererileMeleController.VizualizareCerere;

/**
 * Service-ul CerereAdoptieService gestioneaza cererile de adoptie si interactiunea lor
 * cu baza de date.
 * 1) Se verifica daca un adoptator a mai trimis deja o cerere la acelasi anunt
 * 2) Trimiterea unei cereri noi
 * 3) Listarea cererilor unui adoptator cu informatii despre anunt si animal
 * 4) Listarea cererilor in asteptare pentru admin
 * 5) actualizarea statusului unei cereri
 * Este legatura dintre interfata si tabela cereri_adoptie.
 */
public class CerereAdoptieService {
    /**
     * Verifica daca exista deja o cerere trimisa de un anumit adoptator pentru un anunt.
     * E folosita inainte de insert pentru a preveni situatia in care un utilizator aplica
     * de doua ori pentru acelasi anunt
     * @param idAdoptator id-ul utilizatorului
     * @param idAnunt id-ul anuntului
     * @return true daca exista deja o cerere sau false in caz contrar
     */
    public boolean existaCerere(int idAdoptator, int idAnunt) {
        String sql = "SELECT 1 FROM cereri_adoptie WHERE id_adoptator = ? AND id_anunt = ? LIMIT 1";
        try(Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idAdoptator);
            statement.setInt(2, idAnunt);
            try(ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        } catch(Exception e) {
            e.printStackTrace();
            return true;
        }
    }

    /**
     * Trimite o cerere noua pentru un anunt. Daca adoptatorul are deja o cerere depusa
     * pe acel anunt, meotda nu mai insereaza nimic si returneaza false
     * @param idAdoptator id-ul adoptatorului
     * @param idAnunt id-ul anuntului
     * @return true daca cererea a fost inserata cu succes sau false in caz contrar
     */
    public boolean trimiteCerere(int idAdoptator, int idAnunt) {
        if(existaCerere(idAdoptator, idAnunt)) {
            return false;
        }

        String sql = """
                INSERT INTO cereri_adoptie (id_adoptator, id_anunt, data_cerere, status)
                VALUES (?, ?, ?, 'IN_ASTEPTARE')
                """;
        try(Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idAdoptator);
            statement.setInt(2, idAnunt);
            statement.setDate(3, java.sql.Date.valueOf(LocalDate.now()));

            return statement.executeUpdate() == 1;
        } catch(Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Returneaza cererile unui adoptator cu detalii despre anunt si animal. Este pentru
     * sectiunea Cererile Mele astfel incat sa vada la ce anunt a aplicat, ce animal era in anunt,
     * data cereri si statusul curent
     * @param idAdoptator id-ul adoptatorului
     * @return lsita de cereri
     */
    public List<VizualizareCerere> gasesteDupaAdoptator(int idAdoptator) {
        List<VizualizareCerere> lista = new ArrayList<>();

        String sql = """
                SELECT c.id_cerere, c.data_cerere, c.status, a.titlu, an.specie, an.nume
                FROM cereri_adoptie c
                JOIN anunturi_adoptie a ON a.id_anunt = c.id_anunt
                JOIN animale an ON an.id_animal = a.id_animal
                WHERE c.id_adoptator = ?
                ORDER BY c.data_cerere DESC
                """;
        try(Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idAdoptator);
            try(ResultSet rs = statement.executeQuery()) {
                while(rs.next()) {
                    int idCerere = rs.getInt("id_cerere");
                    var data = rs.getDate("data_cerere");
                    var dataCerere = data != null ? data.toLocalDate() : null;
                    String status = rs.getString("status");
                    String titlu = rs.getString("titlu");
                    String specie = rs.getString("specie");
                    String nume = rs.getString("nume");
                    lista.add(new VizualizareCerere(idCerere, titlu, specie, nume, dataCerere, status));
                }
            }

        } catch(Exception e ) {
            e.printStackTrace();
        }
        return lista;
    }

    /**
     * Returneaza cererile in asteptare pentru sectiunea adminului. Ofera informatii despre
     * cerere, adoptator, anunt si animal. Rezultatul se poate folosi in sectiunea de admin
     * unde se poate aproba sau respinge cererea.
     * @return lista de cereri
     */
    public List<AdminCereriController.CerereAdminVizualizare> gasestePentruAdmin() {
        List<AdminCereriController.CerereAdminVizualizare> lista = new ArrayList<>();

        String sql = """
                SELECT c.id_cerere, c.data_cerere, u.nume AS adoptator_nume, u.email AS adoptator_email,
                    a.titlu, an.specie, an.nume AS nume_animal
                FROM cereri_adoptie c
                JOIN users u ON u.id_user = c.id_adoptator
                JOIN anunturi_adoptie a ON a.id_anunt = c.id_anunt
                JOIN animale an ON an.id_animal = a.id_animal
                WHERE c.status = 'IN_ASTEPTARE'
                ORDER BY c.data_cerere ASC
                """;
        try(Connection connection = Database.getConnection();
        PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet rs = statement.executeQuery()) {
            while(rs.next()) {
                int idCerere = rs.getInt("id_cerere");
                var d = rs.getDate("data_cerere");
                var dataCerere = d != null ? d.toLocalDate() : null;
                String adoptatorNume = rs.getString("adoptator_nume");
                String adoptatorEmail = rs.getString("adoptator_email");
                String titlu = rs.getString("titlu");
                String specie = rs.getString("specie");
                String numeAnimal = rs.getString("nume_animal");

                lista.add(new AdminCereriController.CerereAdminVizualizare(idCerere, adoptatorNume, adoptatorEmail, titlu, specie, numeAnimal, dataCerere));
            }
        } catch(Exception e) {
            e.printStackTrace();
        }

        return lista;
    }

    /**
     * Actualizeaza statusul unei cereri de adoptie. Utila cand adminul respinge manual
     * o cerere. statusNou trebuie sa faca parte din enum-ul IN_ASTEPARE, APROBATA, RESPINSA
     * @param idCerere id-ul cererii
     * @param statusNou noul status
     * @return true daca s-a facut actualizarea sau false in caz contrar
     */
    public boolean updateStatus(int idCerere, String statusNou) {
        String sql = "UPDATE cereri_adoptie SET status = ? WHERE id_cerere = ?";

        try(Connection connection = Database.getConnection();
        PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, statusNou);
            statement.setInt(2, idCerere);
            return statement.executeUpdate() == 1;
        } catch(Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
