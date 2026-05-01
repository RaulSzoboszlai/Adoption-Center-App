package centru_adoptie.controllers;

import centru_adoptie.models.Animal;
import centru_adoptie.models.Rol;
import centru_adoptie.models.User;
import centru_adoptie.services.AnimalService;
import centru_adoptie.utils.AnimalSelectat;
import centru_adoptie.utils.Navigator;
import centru_adoptie.utils.Sesiune;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.util.List;

/**
 * Controller-ul pentru ecranul de administrare a animalelor.
 * In pagina asta, un admin poate:
 * - vedea toate animalele din baza de date (sub forma de carduri)
 * - edita un animal (deschide un ecran separat cu formularul)
 * - sterge un animal
 * - adauga un animal nou (tot intr-un ecran separat)
 * La deschiderea paginii:
 * - verifica daca exista un utilizator in sesiune
 * - verifica daca utilizatorul este ADMIN
 * - daca nu e ok, redirectioneaza (login sau dashboard user)
 * Pentru editare/creare, controller-ul foloseste {@link AnimalSelectat} ca sa tina minte
 * ce animal a fost ales si daca formularul trebuie sa fie in modul “edit” sau “create”.
 */
public class AdminAnimaleController {
    @FXML private VBox containerAnimale;
    @FXML private Label labelMesaj;

    private final AnimalService animalService = new AnimalService();

    /**
     * Este apelata automat dupa ce FXML-ul a fost incarcat.
     * Daca utilizatorul nu este logat, este trimis la login.
     * Daca este logat dar nu e admin, este trimis la dashboard-ul de user.
     * Daca este admin, se incarca lista de animale.
     */
    @FXML
    public void initialize() {
        User u = Sesiune.getUtilizatorCurent();
        if(u == null) {
            goToLogin();
            return;
        }
        if(u.getRol() != Rol.ADMIN) {
            Stage stage = (Stage) containerAnimale.getScene().getWindow();
            Navigator.goTo(stage, "/fxml/user_dashboard.fxml", "Dashboard");
            return;
        }

        incarcaAnimale();
    }

    /**
     * Citeste toate animalele din baza de date si le afiseaza in UI.
     * Daca nu exista animale, afiseaza un mesaj prietenos.
     * Daca exista, pentru fiecare animal creeaza un card si il adauga in container.
     */
    private void incarcaAnimale() {
        labelMesaj.setVisible(false);
        containerAnimale.getChildren().clear();

        List<Animal> lista = animalService.findAll();
        if(lista.isEmpty()) {
            labelMesaj.setText("Nu s-au gasit animale inregistrare!");
            labelMesaj.setStyle("-fx-text-fill: #444;");
            labelMesaj.setVisible(true);
            return;
        }

        for(Animal a : lista) {
            containerAnimale.getChildren().add(cardAnimal(a));
        }
    }

    /**
     * Construieste un card vizual pentru un animal.
     * Cardul afiseaza:
     * - specie + nume (titlu)
     * - varsta, sex, adoptat
     * - un rezumat scurt din descriere
     * In plus, cardul are doua actiuni:
     * - “Editeaza”: salveaza animalul in {@link AnimalSelectat} si deschide formularul
     * - “Sterge”: sterge animalul din baza de date, apoi reincarca lista
     * @param a animalul pentru care se construieste cardul
     * @return un AnchorPane care reprezinta cardul
     */
    private AnchorPane cardAnimal(Animal a) {
        AnchorPane card = new AnchorPane();
        card.setPrefWidth(610);
        card.setPrefHeight(130);
        card.setStyle("-fx-background-color: white; -fx-border-color: #dddddd; -fx-border-radius: 8; -fx-background-radius: 8;");

        Label titlu = new Label(a.getSpecie() + " - " + a.getNume());
        titlu.setFont(Font.font("Arial Black",14));
        titlu.setLayoutX(14);
        titlu.setLayoutY(12);

        Label info = new Label("Varsta: " + a.getVarsta() + ", Sex: " + a.getSex() +", Adoptat: " + (a.getAdoptat() ? "DA" : "NU"));
        info.setFont(Font.font("Arial", 12));
        info.setLayoutX(14);
        info.setLayoutY(42);

        Label descriere = new Label(scurtareText(a.getDescriere(), 90));
        descriere.setFont(Font.font("Arial", 12));
        descriere.setStyle("-fx-text-fill: #555");
        descriere.setLayoutX(14);
        descriere.setLayoutY(66);
        descriere.setPrefWidth(380);

        Button editBtn = new Button("Editeaza");
        editBtn.setPrefWidth(110);
        editBtn.setPrefHeight(34);
        editBtn.setLayoutX(380);
        editBtn.setLayoutY(46);
        editBtn.setStyle("-fx-background-color: #16706c; -fx-text-fill: white; -fx-cursor: hand;");
        editBtn.setFont(Font.font("Arial Black", 12));

        Button deleteBtn = new Button("Sterge");
        deleteBtn.setPrefWidth(110);
        deleteBtn.setPrefHeight(34);
        deleteBtn.setLayoutX(495);
        deleteBtn.setLayoutY(46);
        deleteBtn.setStyle("-fx-background-color: #ffffff; -fx-border-color: #16706c; -fx-border-radius:2; -fx-text-fill: #16706c; -fx-cursor: hand;");
        deleteBtn.setFont(Font.font("Arial Black", 12));

        editBtn.setOnAction(e -> {
            AnimalSelectat.setPentruEdit(a);
            Stage stage = (Stage) containerAnimale.getScene().getWindow();
            Navigator.goTo(stage, "/fxml/admin_animale_form.fxml", "Admin - Editare Animal");
        });

        deleteBtn.setOnAction(e -> {
            boolean ok = animalService.deleteById(a.getId());
            if(!ok) {
                labelMesaj.setText("Animalul nu a putut sa fie sters!");
                labelMesaj.setStyle("-fx-text-fill: red;");
                labelMesaj.setVisible(true);
                return;
            }
            labelMesaj.setText("Animalul a fost sters!");
            labelMesaj.setStyle("-fx-text-fill: green;");
            labelMesaj.setVisible(true);
            incarcaAnimale();
        });

        card.getChildren().addAll(titlu, info, descriere, editBtn, deleteBtn);
        return card;
    }

    /**
     * Scurteaza un text (de obicei descrierea) ca sa nu ocupe prea mult loc in card.
     * Daca textul este null, intoarce un string gol.
     * @param text textul original
     * @param dimMax numarul maxim de caractere dorit
     * @return textul scurtat sau textul original daca e deja suficient de scurt
     */
    public String scurtareText(String text, int dimMax) {
        if(text == null) {
            return "";
        }
        text = text.trim();
        if(text.length() <= dimMax)
            return text;
        else
            return text.substring(0, dimMax) + "...";
    }

    /**
     * Deschide formularul de adaugare animal.
     * Seteaza {@link AnimalSelectat} in modul de creare, apoi navigheaza
     * spre ecranul de formular.
     */
    @FXML
    private void onAddAnimal() {
        AnimalSelectat.setPentruCreare();
        Stage stage = (Stage) containerAnimale.getScene().getWindow();
        Navigator.goTo(stage, "/fxml/admin_animale_form.fxml", "Admin - Adauga animal");
    }

    /**
     * Navigheaza spre sectiunea de cereri (admin).
     */
    @FXML
    private void onCereri() {
        Stage stage = (Stage) containerAnimale.getScene().getWindow();
        Navigator.goTo(stage, "/fxml/admin_cereri.fxml", "Admin - Cereri");
    }

    /**
     * Navigheaza spre sectiunea de anunturi (admin).
     */
    @FXML
    private void onAnunturi() {
        Stage stage = (Stage) containerAnimale.getScene().getWindow();
        Navigator.goTo(stage, "/fxml/admin_anunturi.fxml", "Admin - Anunturi");
    }

    /**
     * Handler pentru butonul Animale.
     * In aceasta pagina suntem deja pe animale, deci nu face nimic.
     * (Optional: poti folosi pentru refresh.)
     */
    @FXML
    private void onAnimale() {}

    /**
     * Delogheaza utilizatorul curent.
     * Curata sesiunea si revine la ecranul de login.
     */
    @FXML
    private void onLogout() {
        Sesiune.curatare();
        goToLogin();
    }

    /**
     * Navigheaza spre ecranul de login.
     */
    private void goToLogin() {
        Stage stage = (Stage) containerAnimale.getScene().getWindow();
        Navigator.goTo(stage, "/fxml/login.fxml", "Centru de adoptii - Login");
    }
}
