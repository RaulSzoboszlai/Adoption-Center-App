package centru_adoptie.services;

import centru_adoptie.models.Animal;
import centru_adoptie.models.AnuntAdoptie;
import centru_adoptie.models.Specie;
import centru_adoptie.models.StatusAnunt;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Service-ul AnuntAdoptieService gestioneaza anunturile de adoptie si legatura lor cu
 * animalele din baza de date. Clasa ofera operatii pentru anunturi:
 * 1) Listarea anunturilor active
 * 2) Verificarea daca un animal e asociat unui anunt
 * 3) Crearea unui anunt nou
 * 4) Inchiderea unui anunt cand adoptia e finalizata sau nu mai e disponibil
 * La incarcarea anuntului se construieste un obiect AnuntAdoptie si un obiect Animal
 * aferent, anunturile fiind afisate impreuna cu detalii despre animal.
 */
public class AnuntAdoptieService {
    /**
     * Returneaza anunturile de adoptie care sunt active. Se realizeaza un join intre
     * anunturi_adoptie si animale pentru a realiza complet obiecte anunt+animal, cum
     * va fi nevoie in dashboard-ul utilizatorului.
     * @return lista cu anunturi active ordonate descrescator dupa data anuntului
     */
    public List<AnuntAdoptie> gasesteActiv() {
        List<AnuntAdoptie> lista = new ArrayList<>();
        String sql = """
                SELECT
                    a.id_anunt, a.titlu, a.descriere, a.data_anunt, a.status,
                    an.id_animal, an.specie, an.nume, an.varsta, an.sex, an.descriere AS descriere_animal, an.adoptat
                FROM anunturi_adoptie a
                JOIN animale an ON an.id_animal = a.id_animal
                WHERE a.status = 'ACTIV'
                ORDER BY a.data_anunt DESC
                """;
        try(Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet rs = statement.executeQuery()) {
            while(rs.next()) {
                Animal animal = new Animal(
                        rs.getInt("id_animal"),
                        Specie.valueOf(rs.getString("specie").toUpperCase()),
                        rs.getString("nume"),
                        rs.getInt("varsta"),
                        rs.getString("sex"),
                        rs.getString("descriere_animal"),
                        rs.getBoolean("adoptat")
                );

                AnuntAdoptie anunt = new AnuntAdoptie(
                        rs.getInt("id_anunt"),
                        animal,
                        null,
                        rs.getString("titlu"),
                        rs.getString("descriere"),
                        rs.getDate("data_anunt").toLocalDate(),
                        StatusAnunt.valueOf(rs.getString("status"))
                );

                lista.add(anunt);
            }

        } catch(Exception e) {
            e.printStackTrace();
        }

        return lista;
    }

    /**
     * Verifica daca exista deja un anunt activ pentru un animal. Folosit inainte de
     * crearea unui anunt nou, pentru ca un animal sa nu apara de doua ori in anunturi active.
     * @param idAnimal id-ul animalului supus verificarii
     * @return true daca exista deja un anunt activ sau false in caz contrar
     */
    public boolean existaAnuntActivPeAnimal(int idAnimal) {
        String sql = "SELECT 1 FROM anunturi_adoptie WHERE id_animal = ? AND status = 'ACTIV' LIMIT 1";
        try(Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idAnimal);
            try(ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return true;
        }
    }

    /**
     * Creeaza un anunt nou de adoptie pentru un animal. Inainte sa insereze anuntul,
     * metoda verifica daca animalul e asociat deja unui anunt activ. Data anuntului e
     * pusa automat la creare ca data curenta, iar statusul e activ implicit.
     * @param idAnimal id-ul animalului
     * @param idAdmin id-ul adminului
     * @param titlu titlul anuntului
     * @param descriere descrierea anuntului
     * @return true daca anuntul a fost creat sau false in caz contrar
     */
    public boolean create(int idAnimal, int idAdmin, String titlu, String descriere) {
        if(existaAnuntActivPeAnimal(idAnimal))
            return false;
        String sql = """
                INSERT INTO anunturi_adoptie (id_animal, id_admin, titlu, descriere, data_anunt, status)
                VALUES (?, ?, ?, ?, ?, 'ACTIV')
                """;

        try(Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idAnimal);
            statement.setInt(2, idAdmin);
            statement.setString(3, titlu);
            statement.setString(4, descriere);
            statement.setDate(5, Date.valueOf(LocalDate.now()));

            return statement.executeUpdate() == 1;
        } catch (Exception e ) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Inchide un anunt de adoptie. Schimba statusul din ACTIV in INCHIS. Se apeleaza
     * cand adoptia s-a finalizat sau cand decide adminul.
     * @param idAnunt id-ul anuntului
     * @return true daca s-a inchis sau false in caz contrar
     */
    public boolean inchideAnunt(int idAnunt) {
        String sql = "UPDATE anunturi_adoptie SET status = 'INCHIS' WHERE id_anunt = ?";
        try(Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idAnunt);
            return statement.executeUpdate() == 1;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}