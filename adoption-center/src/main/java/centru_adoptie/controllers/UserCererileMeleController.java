package centru_adoptie.controllers;

import centru_adoptie.models.CerereAdoptie;
import centru_adoptie.models.User;
import centru_adoptie.services.CerereAdoptieService;
import centru_adoptie.utils.Navigator;
import centru_adoptie.utils.Sesiune;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.List;

/**
 * Controller-ul pentru ecranul Cererile mele pentru utilizator.
 * Pagina asta este locul unde un adoptator isi vede toate cererile trimise:
 * - pentru ce anunt a aplicat
 * - ce animal era in anunt
 * - cand a fost trimisa cererea
 * - ce status are IN_ASTEPTARE / APROBATA / RESPINSA
 * La deschiderea paginii:
 * - verifica daca exista utilizator in sesiune, altfel te trimite la login
 * - incarca cererile din baza de date prin CerereAdoptieService
 * - afiseaza rezultatele sub forma de carduri intr-un VBox
 * Din pagina se poate naviga inapoi la anunturi sau se poate face logout.
 */
public class UserCererileMeleController {
    /**
     * Un mic model de ecran folosit doar pentru afisare.
     * In loc sa folosim direct CerereAdoptie din models, aici avem exact campurile
     * care ne intereseaza pentru UI: titlu anunt + date despre animal + data + status.
     */
    public static class VizualizareCerere {
        public int idCerere;
        public String titluAnunt;
        public String specie;
        public String numeAnimal;
        public LocalDate dataCerere;
        public String status;

        public VizualizareCerere(int idCerere, String titluAnunt, String specie, String numeAnimal, LocalDate dataCerere, String stauts) {
            this.idCerere = idCerere;
            this.titluAnunt = titluAnunt;
            this.specie = specie;
            this.numeAnimal = numeAnimal;
            this.dataCerere = dataCerere;
            this.status = stauts;
        }
    }

    @FXML private Label labelWelcome;
    @FXML private Label labelCount;
    @FXML private Label labelMesaj;
    @FXML private VBox containerCereri;

    private CerereAdoptieService cerereService = new CerereAdoptieService();

    /**
     * Este apelata automat de JavaFX dupa ce FXML-ul a fost incarcat.
     * Verifica daca utilizatorul este logat, apoi:
     * - incarca lista cererilor trimise de utilizator
     * - afiseaza numarul lor
     * - construieste cate un card pentru fiecare cerere
     * Daca nu exista cereri, afiseaza un mesaj simplu in UI.
     */
    @FXML
    public void initialize() {
        User u = Sesiune.getUtilizatorCurent();
        if(u == null) {
            goToLogin();
            return;
        }
        labelWelcome.setText("Bun venit " + u.getNume());
        List<VizualizareCerere> cereri = cerereService.gasesteDupaAdoptator(u.getId());
        labelCount.setText(cereri.size() + " cereri");
        containerCereri.getChildren().clear();

        if(cereri.isEmpty()) {
            labelMesaj.setText("Nu ai cereri trimise!");
            labelMesaj.setVisible(true);
            return;
        }

        for(VizualizareCerere c : cereri) {
            containerCereri.getChildren().add(creareCard(c));
        }
    }

    /**
     * Creeaza un card vizual pentru o cerere.
     * Cardul include:
     * - titlul anuntului
     * - animalul (specie + nume)
     * - data cererii si statusul
     * @param c cererea care trebuie afisata
     * @return un AnchorPane configurat ca un card pentru lista de cereri
     */
    private AnchorPane creareCard(VizualizareCerere c) {
        AnchorPane card = new AnchorPane();
        card.setPrefWidth(570);
        card.setPrefHeight(110);
        card.setStyle("-fx-backgorund-color: white; -fx-border-color: #dddddd; -fx-border-radius: 8; -fx-background-radius: 8;");

        Label titlu = new Label(c.titluAnunt);
        titlu.setFont(Font.font("Arial Black", 14));
        titlu.setLayoutX(14);
        titlu.setLayoutY(12);

        Label info = new Label("Animal: " + c.specie + " - " + c.numeAnimal);
        info.setFont(Font.font("Arial", 12));
        info.setLayoutX(14);
        info.setLayoutY(42);

        Label meta = new Label("Data: " + (c.dataCerere != null ? c.dataCerere : "-") + ", Status " + c.status);
        meta.setFont(Font.font("Arial", 12));
        meta.setStyle("-fx-text-fill: #555;");
        meta.setLayoutX(14);
        meta.setLayoutY(64);

        card.getChildren().addAll(titlu, info, meta);
        return card;
    }

    /**
     * Navigheaza inapoi la pagina cu anunturi (dashboard-ul utilizatorului).
     * Este folosita cand utilizatorul apasa butonul “Anunturi” din sidebar.
     */
    @FXML
    private void onAnunturi() {
        Stage stage = (Stage) labelWelcome.getScene().getWindow();
        Navigator.goTo(stage, "/fxml/user_dashboard.fxml", "Anunturi de adoptie");
    }

    /**
     * Handler pentru butonul Cererile mele.
     * In pagina asta utilizatorul este deja pe Cererile mele, deci momentan nu e nevoie
     * sa faca ceva.
     */
    @FXML
    private void onCererileMele() {}

    /**
     * Delogheaza utilizatorul.
     * Curata sesiunea si revine la pagina de login.
     */
    @FXML
    private void onLogout() {
        Sesiune.curatare();
        goToLogin();
    }

    /**
     * Navigheaza spre ecranul de login.
     * Este folosita cand utilizatorul nu mai este in sesiune sau dupa logout.
     */
    public void goToLogin() {
        Stage stage = (Stage) labelWelcome.getScene().getWindow();
        Navigator.goTo(stage, "/fxml/login.fxml", "Centru de adoptii - Login");
    }


}
