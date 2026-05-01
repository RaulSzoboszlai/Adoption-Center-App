package centru_adoptie.controllers;

import centru_adoptie.models.Rol;
import centru_adoptie.models.User;
import centru_adoptie.services.UserService;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import java.io.IOException;
import java.util.regex.Pattern;
import javafx.stage.Stage;
import centru_adoptie.utils.Sesiune;
import centru_adoptie.utils.Navigator;

/**
 * Controller-ul pentru ecanul de login. Se ocupa de tot fluxul de autentificare:
 * 1) Citeste email-ul si parola introduse de user
 * 2) Face validarile de baza precum campuri goale sau format de email
 * 3) Apeleaza UserService pentru verificari in raport cu baza de date
 * 4) Daca login-ul reuseste salveaza utilizatorul in sesiune
 * 5) In functie de rolul lui il trimite spre dashboard-ul potrivit
 * Cuprinde si navigarea spre pagina de inregistrare.
 */
public class LoginController {
    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    private final UserService userService = new UserService();

    /**
     * Metoda apelata la apasarea pe butonul de login. Verifica daca datele sunt completate
     * si respecta formatul cerut, iar apoi incearca autentificarea prin UserService. Daca
     * reuseste user-ul e salvat in Sesiune si aplicatia navigheaza spre ecranul corespunzator.
     * Daca autetificare nu reuseste se afiseaza un mesaj de eroare pe ecran.
     */
    @FXML
    private void handleLogin() {
        String email = emailField.getText();
        String parola = passwordField.getText();
        String regexEmail = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";

        if(email.isEmpty() || parola.isEmpty()) {
            errorLabel.setText("Completeaza email si parola!");
            errorLabel.setVisible(true);
            return;
        }

        if(!Pattern.matches(regexEmail, email)) {
            errorLabel.setText("Formatul emailului nu e valid!");
            errorLabel.setVisible(true);
            return;
        }

        User user = userService.login(email, parola);

        if(user == null) {
            errorLabel.setText("Email sau parola gresita");
            errorLabel.setVisible(true);
            return;
        }

        errorLabel.setVisible(false);
        Sesiune.setUtilizatorCurent(user);
        Stage stage = (Stage) emailField.getScene().getWindow();
        if(user.getRol() == Rol.ADMIN) {
            Navigator.goTo(stage, "/fxml/admin_cereri.fxml", "Admin - Cereri");
        } else {
            Navigator.goTo(stage, "/fxml/user_dashboard.fxml", "Centru de adoptii - Dashboard");
        }

    }

    /**
     * Trimite utilizatorul pe pagina de inregistrare atunci cand este apasat
     * butonul de Sign Up din ecranul de login
     * @param event evenimentul declansat de apasarea butonului
     */
    @FXML
    private void handleGoToSignUp(javafx.event.ActionEvent event) {
        javafx.scene.Node node = (javafx.scene.Node) event.getSource();
        javafx.stage.Stage stage = (javafx.stage.Stage) node.getScene().getWindow();
        Navigator.goTo(stage, "/fxml/signup.fxml", "Centru de adoptii = Sign Up");
    }

}
