package centru_adoptie.controllers;

import centru_adoptie.models.Rol;
import centru_adoptie.models.User;
import centru_adoptie.services.AdoptieService;
import centru_adoptie.services.CerereAdoptieService;
import centru_adoptie.utils.Navigator;
import centru_adoptie.utils.Sesiune;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.scene.control.Button;

import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Controller-ul pentru ecranul de administrare a cererilor de adoptie.
 * Aici adminul vede toate cererile aflate in asteptare si poate lua o decizie:
 * - aproba cererea (ceea ce duce la finalizarea adoptiei, inchiderea anuntului si marcarea animalului ca adoptat)
 * - respinge cererea (ii schimba statusul in RESPINSA)
 * La deschiderea paginii:
 * - verifica daca exista utilizator in sesiune
 * - verifica daca utilizatorul este ADMIN (altfel redirectioneaza spre dashboard-ul de user)
 * - incarca lista de cereri si o afiseaza sub forma de carduri
 * Pe pagina exista si navigare catre celelalte sectiuni de admin (Anunturi, Animale) si optiunea de Logout.
 */
public class AdminCereriController {
    /**
     * Un mic “model de ecran” folosit pentru afisarea cererilor in lista adminului.
     * Este un obiect simplu care contine exact informatiile necesare in UI:
     * date despre adoptator, anunt si animal, plus data cererii.
     */
    public static class CerereAdminVizualizare {
        public int idCerere;
        public String adoptatorNume;
        public String adoptatorEmail;
        public String titluAnunt;
        public String specie;
        public String numeAnimal;
        public LocalDate dataCerere;

        public CerereAdminVizualizare(int idCerere, String adoptatorNume, String adoptatorEmail, String titluAnunt, String specie, String numeAnimal, LocalDate dataCerere) {
            this.idCerere = idCerere;
            this.adoptatorNume = adoptatorNume;
            this.adoptatorEmail = adoptatorEmail;
            this.titluAnunt = titluAnunt;
            this.specie = specie;
            this.numeAnimal = numeAnimal;
            this.dataCerere = dataCerere;
        }
    }

    @FXML private VBox containerCereri;
    @FXML private Label labelMesaj;

    private CerereAdoptieService cerereService = new CerereAdoptieService();
    private AdoptieService adoptieService = new AdoptieService();

    /**
     * Este apelata automat de JavaFX dupa ce FXML-ul a fost incarcat.
     * Verifica daca exista un utilizator in sesiune si daca acesta este admin.
     * - daca nu exista utilizator, trimite la login
     * - daca utilizatorul nu este admin, il redirectioneaza spre dashboard-ul de user
     * - daca totul e ok, incarca lista de cereri in asteptare
     */
    @FXML
    public void initialize() {
        User u = Sesiune.getUtilizatorCurent();
        if (u == null) {
            goToLogin();
            return;
        }
        if(u.getRol() != Rol.ADMIN) {
            Stage stage = (Stage) containerCereri.getScene().getWindow();
            Navigator.goTo(stage, "/fxml/user_dashboard.fxml", "Dashboard");
            return;
        }

        incarcaCereri();
    }

    /**
     * Incarca cererile aflate in asteptare si le afiseaza in UI.
     * Curata containerul, ascunde mesajele vechi, iar apoi:
     * - daca nu exista cereri, afiseaza un mesaj prietenos
     * - altfel, creeaza cate un card pentru fiecare cerere si le adauga in container
     */
    private void incarcaCereri() {
        labelMesaj.setVisible(false);
        containerCereri.getChildren().clear();
        List<CerereAdminVizualizare> lista = cerereService.gasestePentruAdmin();

        if(lista.isEmpty()) {
            labelMesaj.setText("Nu exista cereri in asteptare!");
            labelMesaj.setStyle("-fx-text-fill: #444;");
            labelMesaj.setVisible(true);
            return;
        }

        for(CerereAdminVizualizare c : lista) {
            containerCereri.getChildren().add(creareCard(c));
        }
    }


    /**
     * Creeaza un card vizual pentru o cerere, cu butoane de Aproba/Respinge.
     * La apasarea butonului:
     * - Aproba: ruleaza logica de finalizare a adoptiei prin AdoptieService
     * - Respinge: schimba statusul cererii in RESPINSA prin CerereAdoptieService
     * Dupa orice actiune reusita, lista se reincarca pentru a reflecta schimbarile.
     * @param c cererea care trebuie afisata
     * @return un AnchorPane configurat ca un card pentru UI
     */
    private AnchorPane creareCard(CerereAdminVizualizare c) {
        AnchorPane card = new AnchorPane();
        card.setPrefWidth(560);
        card.setPrefHeight(140);
        card.setStyle("-fx-background-color: white; -fx-border-color: #dddddd; -fx-border-radius: 8; -fx-background-radius: 8;");

        Label title = new Label("Anunt: " + c.titluAnunt);
        title.setFont(Font.font("Arial Black", 14));
        title.setLayoutX(14);
        title.setLayoutY(12);

        Label animal = new Label("Animal: " + c.specie + " - " + c.numeAnimal);
        animal.setFont(Font.font("Arial", 12));
        animal.setLayoutX(14);
        animal.setLayoutY(42);

        Label adoptator = new Label("Adoptator: " + c.adoptatorNume + " (" + c.adoptatorEmail + ")");
        adoptator.setFont(Font.font("Arial", 12));
        adoptator.setLayoutX(14);
        adoptator.setLayoutY(64);

        Label data = new Label("Data cererii: " + (c.dataCerere != null ? c.dataCerere : "-"));
        data.setFont(Font.font("Arial", 12));
        data.setStyle("-fx-text-fill: #555;");
        data.setLayoutX(14);
        data.setLayoutY(86);

        Button btnAproba = new Button("Aproba");
        btnAproba.setPrefWidth(110);
        btnAproba.setPrefHeight(34);
        btnAproba.setLayoutX(360);
        btnAproba.setLayoutY(52);
        btnAproba.setStyle("-fx-background-color: #16706c; -fx-text-fill: white; -fx-cursor: hand;");

        Button btnRespinge = new Button("Respinge");
        btnRespinge.setPrefWidth(110);
        btnRespinge.setPrefHeight(34);
        btnRespinge.setLayoutX(470);
        btnRespinge.setLayoutY(52);
        btnRespinge.setStyle("-fx-background-color: #ffffff; -fx-border-color: #16706c; -fx-text-fill: #16706c; -fx-cursor: hand;");

        btnAproba.setOnAction(e -> {
            User admin = Sesiune.getUtilizatorCurent();
            if(admin == null) {
                showError("Eroare!");
                return;
            }

            boolean ok = adoptieService.finalizeazaAdoptie(c.idCerere, admin.getId());
            if (!ok) {
                showError("Eroare la aprobarea cererii.");
                return;
            }
            showOk("Cererea a fost aprobata!");
            incarcaCereri();
        });

        btnRespinge.setOnAction(e -> {
            boolean ok = cerereService.updateStatus(c.idCerere, "RESPINSA");
            if (!ok) {
                showError("Eroare la respingerea cererii.");
                return;
            }
            showOk("Cererea a fost respinsă.");
            incarcaCereri();
        });

        card.getChildren().addAll(title, animal, adoptator, data, btnAproba, btnRespinge);
        return card;
    }

    /**
     * Afiseaza un mesaj de eroare in interfata, colorat in rosu.
     * @param mesaj textul care trebuie afisat utilizatorului
     */
    private void showError(String mesaj) {
        labelMesaj.setText(mesaj);
        labelMesaj.setStyle("-fx-text-fill: red;");
        labelMesaj.setVisible(true);
    }

    /**
     * Afiseaza un mesaj de succes in interfata, colorat in verde.
     * @param mesaj textul care trebuie afisat utilizatorului
     */
    private void showOk(String mesaj) {
        labelMesaj.setText(mesaj);
        labelMesaj.setStyle("-fx-text-fill: green");
        labelMesaj.setVisible(true);
    }

    /**
     * Handler pentru butonul "Cereri" din sidebar.
     * In pagina asta suntem deja pe sectiunea de cereri, deci momentan nu face nimic.
     */
    @FXML
    private void onCereri() {}

    /**
     * Navigheaza spre sectiunea de administrare a anunturilor.
     */
    @FXML
    private void onAnunturi() {
        Stage stage = (Stage) containerCereri.getScene().getWindow();
        Navigator.goTo(stage, "/fxml/admin_anunturi.fxml", "Admin - Anunturi");
    }

    /**
     * Navigheaza spre sectiunea de administrare a animalelor.
     */
    @FXML
    private void onAnimale() {
        Stage stage = (Stage) containerCereri.getScene().getWindow();
        Navigator.goTo(stage, "/fxml/admin_animale.fxml", "Admin - Animale");
    }

    /**
     * Delogheaza adminul.
     * Curata sesiunea si revine la login.
     */
    @FXML
    private void onLogout() {
        Sesiune.curatare();
        goToLogin();
    }

    /**
     * Navigheaza spre pagina de login.
     * Metoda incearca sa obtina Stage-ul in siguranta, chiar daca unele componente
     * nu sunt atasate inca la scena.
     */
    private void goToLogin() {
        Stage stage = (Stage) (labelMesaj != null && labelMesaj.getScene() != null
                ? labelMesaj.getScene().getWindow()
                : containerCereri.getScene().getWindow());
        Navigator.goTo(stage, "/fxml/login.fxml", "Centru de adoptii - Login");
    }
}
