package centru_adoptie.controllers;

import centru_adoptie.models.AnuntAdoptie;
import centru_adoptie.models.User;
import centru_adoptie.utils.Navigator;
import centru_adoptie.utils.Selectat;
import centru_adoptie.utils.Sesiune;
import javafx.fxml.FXML;
import centru_adoptie.services.CerereAdoptieService;
import javafx.scene.control.Label;
import javafx.stage.Stage;

/**
 * Controller-ul pentru ecranul de detalii al unui anunt de adoptie pentru utilizator.
 * Rolul lui este sa afiseze informatii complete despre anuntul selectat din dashboard:
 * - titlul anuntului
 * - date despre animal (specie, nume, varsta, sex)
 * - descrierea anuntului
 * Controller-ul gestioneaza si actiunile principale de pe aceasta pagina:
 * - trimiterea unei cereri de adoptie pentru anuntul curent
 * - navigarea inapoi la lista de anunturi sau spre Cererile mele
 * - logout (curata sesiunea si anuntul selectat, apoi revine la login)
 * Anuntul care trebuie afisat este luat din utilitarul Selectat (adica anuntul ales in ecranul anterior).
 */
public class UserDetaliiAnuntController {
    @FXML private Label labelWelcome;
    @FXML private Label labelTitlu;
    @FXML private Label labelAnimal;
    @FXML private Label labelInfo;
    @FXML private Label labelDescriere;
    @FXML private Label labelMesaj;

    private AnuntAdoptie anunt;
    private CerereAdoptieService cerereService = new CerereAdoptieService();

    /**
     * Este apelata automat de JavaFX dupa ce FXML-ul a fost incarcat.
     * Verifica daca exista un utilizator in sesiune, apoi preia anuntul selectat
     * si il afiseaza in UI. Daca nu exista utilizator sau nu exista anunt selectat,
     * afiseaza un mesaj potrivit sau trimite utilizatorul la login.
     */
    @FXML
    public void initialize() {
        User u = Sesiune.getUtilizatorCurent();
        if(u == null) {
            goToLogin();
            return;
        }

        labelMesaj.setText("Bun venit " + u.getNume());

        anunt = Selectat.getAnunt();
        if(anunt == null) {
            labelMesaj.setText("Nu exista anunt selectat!");
            labelMesaj.setVisible(true);
            return;
        }

        labelTitlu.setText("Titlu: " + anunt.getTitlu());
        String specie = anunt.getAnimal() != null ? String.valueOf(anunt.getAnimal().getSpecie()) : "-";
        String nume = anunt.getAnimal() != null ? String.valueOf(anunt.getAnimal().getNume()) : "-";
        labelMesaj.setText("Animel:  " + "Specie [" + specie + "] " + " - Nume [" + nume + "]" );
        String info = "";
        if(anunt.getAnimal() != null) {
            info = "Varsta: " + anunt.getAnimal().getVarsta() + ", Sex: " + anunt.getAnimal().getSex();
        }

        labelInfo.setText("Info: " + info);
        labelDescriere.setText(anunt.getDescriere());
    }

    /**
     * Navigheaza inapoi la dashboard-ul utilizatorului (lista de anunturi).
     * Este apelata cand utilizatorul apasa butonul de Back/Inapoi.
     */
    @FXML
    private void onBack() {
        Stage stage = (Stage) labelTitlu.getScene().getWindow();
        Navigator.goTo(stage, "/fxml/user_dashboard.fxml", "Anunturi Adoptie");
    }

    /**
     * Navigheaza spre ecranul Cererile mele.
     * Utilizatorul poate vedea aici toate cererile trimise si statusul lor.
     */
    @FXML
    private void onCererileMele() {
        Stage stage = (Stage) labelTitlu.getScene().getWindow();
        Navigator.goTo(stage, "/fxml/user_cereri.fxml", "Cererile Mele");
    }

    /**
     * Delogheaza utilizatorul din aplicatie.
     * Curata sesiunea si anuntul selectat, apoi revine la ecranul de login.
     */
    @FXML
    private void onLogout() {
        Sesiune.curatare();
        Selectat.curatare();
        goToLogin();
    }

    /**
     * Trimite o cerere de adoptie pentru anuntul curent.
     * Inainte de trimitere verifica existenta utilizatorului in sesiune si existenta anuntului selectat.
     * Daca cererea se trimite cu succes, afiseaza un mesaj verde.
     * Daca cererea exista deja sau nu se poate insera, afiseaza un mesaj rosu.
     */
    @FXML
    private void onTrimiteCerere() {
        User u = Sesiune.getUtilizatorCurent();
        if(u == null || anunt == null || anunt.getId() == null) {
            labelMesaj.setText("Eroare: utilizator sau anunt inexistent");
            labelMesaj.setVisible(true);
            return;
        }
        boolean ok = cerereService.trimiteCerere(u.getId(), anunt.getId());

        if(ok) {
            labelMesaj.setText("Cerere trimisa!");
            labelMesaj.setStyle("-fx-text-fill: green;");
            labelMesaj.setVisible(true);
        } else {
            labelMesaj.setText("Ai trimis o cerere pentru acest anunt deja!");
            labelMesaj.setStyle("-fx-text-fill: red;");
            labelMesaj.setVisible(true);
        }
    }

    /**
     * Navigheaza spre pagina de login.
     * Este folosita ca metoda comuna atunci cand nu exista utilizator in sesiune
     * sau dupa logout.
     */
    @FXML
    private void goToLogin() {
        Stage stage = (Stage) labelTitlu.getScene().getWindow();
        Navigator.goTo(stage, "/fxml/login.fxml", "Centru de adoptii - Login");
    }

}
