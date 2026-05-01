package centru_adoptie.controllers;

import centru_adoptie.models.Animal;
import centru_adoptie.models.Rol;
import centru_adoptie.models.Specie;
import centru_adoptie.models.User;
import centru_adoptie.services.AnimalService;
import centru_adoptie.utils.AnimalSelectat;
import centru_adoptie.utils.Navigator;
import centru_adoptie.utils.Sesiune;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controller-ul pentru formularul de adaugare / editare a unui animal (partea de admin).
 * Ecranul acesta functioneaza in doua moduri:
 * - MOD CREARE: adminul adauga un animal nou
 * - MOD EDITARE: adminul modifica un animal existent
 * Modul este decis cu ajutorul utilitarului {@link AnimalSelectat}:
 * - daca este "mod edit" si exista un animal setat, formularul se pre-populeaza cu datele lui
 * - altfel, formularul porneste gol pentru creare
 * Controller-ul se ocupa si de:
 * - verificarea sesiunii (trebuie sa fie utilizator logat)
 * - verificarea rolului (trebuie sa fie ADMIN)
 * - validarea campurilor introduse (specie, nume, varsta, sex)
 * - salvarea in baza de date prin {@link AnimalService}
 * - navigarea inapoi la lista de animale sau la login
 */
public class AdminAnimaleFormController {
    @FXML private Label labelTitlu;
    @FXML private ComboBox<Specie> comboSpecie;
    @FXML private TextField textNume;
    @FXML private TextField textVarsta;
    @FXML private TextField textSex;
    @FXML private TextArea textDescriere;
    @FXML private Label labelMesaj;

    private final AnimalService animalService = new AnimalService();

    private boolean modEditare;
    private Animal animal;

    /**
     * Este apelata automat dupa incarcarea FXML-ului.
     * Face verificarile de baza (sesiune + rol admin), incarca valorile pentru
     * ComboBox-ul de specie si decide daca formularul este in modul de editare sau creare.
     * Daca este editare, completeaza campurile cu datele animalului selectat.
     */
    @FXML
    public void initialize() {
        User u = Sesiune.getUtilizatorCurent();
        if(u == null) {
            goToLogin();
            return;
        }
        if(u.getRol() != Rol.ADMIN) {
            Stage stage = (Stage) labelTitlu.getScene().getWindow();
            Navigator.goTo(stage, "/fxml/user_dashboard.fxml", "Dashboard");
        }

        comboSpecie.setItems(FXCollections.observableArrayList(Specie.values()));
        modEditare = AnimalSelectat.isModEdit();
        animal = AnimalSelectat.getAnimal();

        if(modEditare && animal != null) {
            labelTitlu.setText("Editeaza Animal");
            comboSpecie.setValue(animal.getSpecie());
            textNume.setText(animal.getNume());
            textVarsta.setText(String.valueOf(animal.getVarsta()));
            textSex.setText(animal.getSex());
            textDescriere.setText(animal.getDescriere());
        } else {
            labelTitlu.setText("Adauga animal");
        }
    }

    /**
     * Salveaza datele din formular.
     * Face validari simple:
     * - specie, nume, varsta si sex sunt obligatorii
     * - varsta trebuie sa fie un numar intreg pozitiv (sau 0)
     * In functie de mod:
     * - daca e editare: apeleaza update()
     * - daca e creare: apeleaza create()
     * La final, revine in lista de animale si curata {@link AnimalSelectat}.
     */
    @FXML
    private void onSave() {
        labelMesaj.setVisible(false);

        Specie specie = comboSpecie.getValue();
        String nume = textNume.getText() != null ? textNume.getText().trim() : "";
        String varstaStr = textVarsta.getText() != null ? textVarsta.getText().trim() : "";
        String sex = textSex.getText() != null ? textSex.getText().trim() : "";
        String descriere = textDescriere.getText() != null ? textDescriere.getText().trim() : "";

        if(specie == null || nume.isEmpty() || varstaStr.isEmpty() || sex.isEmpty()) {
            showError("Completeaza specie, nume, varsta si sex");
            return;
        }

        int varsta;
        try {
            varsta = Integer.parseInt(varstaStr);
            if(varsta < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showError("Varsta trebuie sa fie un numar pozitiv");
            return;
        }

        boolean ok;
        if(modEditare && animal != null) {
            ok = animalService.update(animal.getId(), specie, nume, varsta, sex, descriere);
        } else {
            ok = animalService.create(specie, nume, varsta, sex, descriere);
        }

        if(!ok) {
            showError("Animalul nu a putut fi salvat!");
            return;
        }

        labelMesaj.setText("Animal Salvat!");
        labelMesaj.setStyle("-fx-text-fill: green");
        labelMesaj.setVisible(true);

        Stage stage = (Stage) labelTitlu.getScene().getWindow();
        Navigator.goTo(stage, "/fxml/admin_animale.fxml", "Admin - Animale");
        AnimalSelectat.curatare();
    }

    /**
     * Revine la lista de animale fara sa salveze nimic.
     */
    @FXML
    private void onBackToAnimale() {
        Stage stage = (Stage) labelTitlu.getScene().getWindow();
        Navigator.goTo(stage, "/fxml/admin_animale.fxml", "Admin - Animale");
    }

    /**
     * Delogheaza utilizatorul curent.
     * Curata sesiunea si orice selectie de animal ramasa, apoi navigheaza spre login.
     */
    @FXML
    private void onLogout() {
        Sesiune.curatare();
        AnimalSelectat.curatare();
        goToLogin();
    }

    /**
     * Navigheaza spre ecranul de login.
     */
    private void goToLogin() {
        Stage stage = (Stage) labelTitlu.getScene().getWindow();
        Navigator.goTo(stage, "/fxml/login.fxml", "Centru de adoptii - Login");
    }

    /**
     * Afiseaza un mesaj de eroare in formular.
     * @param mesaj textul care trebuie afisat utilizatorului
     */
    private void showError(String mesaj) {
        labelMesaj.setText(mesaj);
        labelMesaj.setStyle("-fx-text-fill: red;");
        labelMesaj.setVisible(true);
    }
}
