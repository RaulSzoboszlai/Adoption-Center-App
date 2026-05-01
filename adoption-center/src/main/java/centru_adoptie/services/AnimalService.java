package centru_adoptie.services;

import centru_adoptie.models.Animal;
import centru_adoptie.models.Specie;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Service-ul AnimalService se ocupa de operatiile legate de animalele din baza de date.
 * Clasa asta se ocupa practic de functionalitatile de tip CRUD:
 * 1) Listarea tuturor animalelor pentru admin
 * 2) Listarea animalelor care sunt valabile pentru anunturi
 * 3) Adaugarea unui animal nou
 * 4) Editarea unui animal
 * 5) Stergerea unui animal
 * Metodele construiesc obiecte Animal pe baza datelor din tabela animale si se ocupa
 * de interactiunea directa cu baza de date.
 */
public class AnimalService {
    /**
     * Returneaza animalele disponibile pentru crearea unui anunt, ceea ce inseamna
     * animalele neadoptate si nu sunt asociate deja unui anunt.
     * @return lista de animale dispnibile pentru crearea unui anunt
     */
    public List<Animal> findDisponibilePentruAnunt() {
        List<Animal> lista = new ArrayList<>();

        String sql = """
                SELECT an.id_animal, an.specie, an.nume, an.varsta, an.varsta, an.sex, an.descriere, an.adoptat
                FROM animale an
                WHERE an.adoptat = 0 AND NOT EXISTS (
                    SELECT 1 FROM anunturi_adoptie aa
                    WHERE aa.id_animal = an.id_animal AND aa.status = 'ACTIV'
                    )
                ORDER BY an.id_animal DESC
                """;

        try(Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet rs = statement.executeQuery()) {
            while(rs.next()) {
                Animal a = new Animal(
                        rs.getInt("id_animal"),
                        Specie.valueOf(rs.getString("specie").toUpperCase()),
                        rs.getString("nume"),
                        rs.getInt("varsta"),
                        rs.getString("sex"),
                        rs.getString("descriere"),
                        rs.getBoolean("adoptat")
                );
                lista.add(a);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }

    /**
     * Returneaza toate animalele din baza de date, ordonate dupa id descrescator.
     * Folosita in mare parte pentru sectiunea de admin unde se afiseaza lista completa.
     * @return lista cu toate animalele
     */
    public List<Animal> findAll() {
        List<Animal> lista = new ArrayList<>();
        String sql = "SELECT * FROM animale ORDER BY id_animal DESC";

        try(Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet rs = statement.executeQuery()) {
            while(rs.next()) {
                Specie specie = Specie.valueOf(rs.getString("specie").toUpperCase());
                Animal a = new Animal(rs.getInt("id_animal"),
                        specie,
                        rs.getString("nume"),
                        rs.getInt("varsta"),
                        rs.getString("sex"),
                        rs.getString("descriere"),
                        rs.getBoolean("adoptat"));
                lista.add(a);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }

    /**
     * Metoda care creeaza un animal nou in tabele animale. Animalul este implicit
     * ca neadoptat, iar specia e salvata sub format text folosind enum-ul corespunzator.
     * @param specie specia animalului
     * @param nume numele animalului
     * @param varsta varsta animalului
     * @param sex sexul animalului
     * @param descriere descriere optionala a animalului
     * @return true daca a reusit inserare sau flase in caz contrar
     */
    public boolean create(Specie specie, String nume, int varsta, String sex, String descriere) {
        String sql = "INSERT INTO animale (specie, nume, varsta, sex, descriere, adoptat) VALUES (?, ?, ?, ?, ?, 0)";
        try(Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, specie.name());
            statement.setString(2, nume);
            statement.setInt(3, varsta);
            statement.setString(4, sex);
            statement.setString(5, descriere);

            return statement.executeUpdate() == 1;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Sterge un animal din baza de date folosind id-ul acestuia
     * @param idAnimal id-ul animalului propus spre stergere
     * @return true daca stergerea a avut succes sau false in caz contrar
     */
    public boolean deleteById(int idAnimal) {
        String sql = "DELETE FROM animale WHERE id_animal = ?";
        try(Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idAnimal);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Actualizeaza datele unui animal deja existent. Se poate modifica campurile
     * de specie, nume, varsta, sex, descriere. Campul de adoptat nu poate fi modificat.
     * @param idAnimal id-ul animalului
     * @param specie noua specie a animalului
     * @param nume noul nume al animalului
     * @param varsta noua varsta a animalului
     * @param sex noul sex al animalului
     * @param descriere noua descriere
     * @return true daca a reusit actualizarea sau false in caz contrar
     */
    public boolean update(int idAnimal,Specie specie, String nume, int varsta, String sex, String descriere) {
        String sql = "UPDATE animale SET specie=?, nume=?, varsta=?, sex=?, descriere=? WHERE id_animal=?";
        try(Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, specie.name());
            statement.setString(2, nume);
            statement.setInt(3, varsta);
            statement.setString(4, sex);
            statement.setString(5, descriere);
            statement.setInt(6, idAnimal);

            return statement.executeUpdate() == 1;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
