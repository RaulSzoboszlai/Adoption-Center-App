package centru_adoptie.controllers;

import centru_adoptie.utils.Navigator;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import centru_adoptie.services.UserService;
import centru_adoptie.models.Rol;
import java.io.IOException;
import java.util.regex.Pattern;

/**
 * Controller-ul pentru ecranul de inregistrare. Gestioneaza fluxul de creare a unui
 * cont nou.
 * 1) Citeste datele introduse in campuri
 * 2) Valideaza informatiile: campuri obligatorii, format email si parola, confirmarea parolei
 * 3) Verifica daca email-ul exista deja in baza de date
 * 4) Creeaza contul folosind UserService cu rol de adoptator
 * Are si o actiune spre intoarcerea spre ecranul de login.
 */
public class SignupController {
    @FXML
    private TextField numeField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField parolaField;

    @FXML
    private PasswordField confirmareParolaField;

    @FXML
    private Label errorLabel;

    private final UserService userService = new UserService();

    /**
     * Trateaza apasarea butonului de Register. Metoda valideaza datele introduse:
     * 1) Toate campurile sa fie completate
     * 2) Emailul sa aiba format valid
     * 3) Parola sa respecte regulile de complexitate
     * 4) Confirmarea parolei sa coincida
     * 5) Emailul sa nu existe deja in baza de date
     * Daca toate verificarile trec, contul este creat cu rol de ADOPTATOR,
     * iar utilizatorul este trimis inapoi la pagina de login.
     * Daca apare o problema, se afiseaza un mesaj in interfata.
     */
    @FXML
    private void handleRegister() {
        String nume = numeField.getText().trim();
        String email = emailField.getText().trim();
        String parola = parolaField.getText();
        String confirmareParola = confirmareParolaField.getText();
        String regexEmail = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
        String regexParola = "^(?=.*?[A-Z])(?=.*?[a-z])(?=.*?[0-9])(?=.*?[#?!@$%^&*-]).{8,}$";

        if(nume.isEmpty() || email.isEmpty() || parola.isEmpty() || confirmareParola.isEmpty()) {
            errorLabel.setText("Completeaza toate campurile!");
            errorLabel.setVisible(true);
            return;
        }

        if(!Pattern.matches(regexEmail, email)) {
            errorLabel.setText("Formatul emailului nu e valid!");
            errorLabel.setVisible(true);
            return;
        }

        if(!Pattern.matches(regexParola, parola)) {
            errorLabel.setText("Parola: minim 8 caractere si cel putin o litera mica, o litera mare, o cifra, un caracter special!");
            errorLabel.setVisible(true);
            return;
        }

        if(!parola.equals(confirmareParola)) {
            errorLabel.setText("Parolele nu sunt la fel!");
            errorLabel.setVisible(true);
            return;
        }

        if(userService.existaEmail(email)) {
            errorLabel.setText("Exista deja un cont cu aceasta adresa de email");
            errorLabel.setVisible(true);
            return;
        }

        boolean creareCont = userService.register(nume, email, parola, Rol.ADOPTATOR);

        if(!creareCont) {
            errorLabel.setText("A aparut o eroare la crearea contului!");
            errorLabel.setVisible(true);
            return;
        }

        goToLogin();
    }

    /**
     * Intoarce utilizatorul la ecranul de login.
     * Este apelata cand utilizatorul apasa butonul de Back din pagina de inregistrare.
     * @param event evenimentul declansat de apasarea butonului
     */
    @FXML
    private void handleBackToLogin(javafx.event.ActionEvent event) {
        javafx.scene.Node node = (javafx.scene.Node) event.getSource();
        javafx.stage.Stage stage = (javafx.stage.Stage) node.getScene().getWindow();
        Navigator.goTo(stage, "/fxml/login.fxml", "Centru de adoptii - Login");

    }

    /**
     * Navigheaza utilizatorul la pagina de login dupa ce contul a fost creat.
     * Metoda separata doar ca sa pastreze handleRegister mai curat si mai usor de urmarit.
     */
    private void goToLogin() {
        javafx.stage.Stage stage = (javafx.stage.Stage) numeField.getScene().getWindow();
        Navigator.goTo(stage, "/fxml/login.fxml", "Centru de adoptii - Login");
    }
}
