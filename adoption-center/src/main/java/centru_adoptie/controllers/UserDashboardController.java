package centru_adoptie.controllers;

import centru_adoptie.models.AnuntAdoptie;
import centru_adoptie.models.User;
import centru_adoptie.services.AnuntAdoptieService;
import centru_adoptie.utils.Navigator;
import centru_adoptie.utils.Sesiune;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller-ul pentru dashboard-ul utilizatorului (adoptator).
 * Aici se intampla partea de home screen dupa login pentru un utilizator normal:
 * - verifica daca exista un utilizator in sesiune (altfel te trimite la login)
 * - afiseaza un mesaj de bun venit
 * - incarca anunturile active din baza de date si le afiseaza sub forma de carduri
 * - ofera un search simplu care filtreaza anunturile dupa specie
 * - permite navigarea spre pagina cu cererile mele si spre pagina de detalii a unui anunt
 * - gestioneaza logout-ul (curata sesiunea si revine la login)
 * UI-ul este randat dinamic: pentru fiecare anunt se genereaza un card JavaFX
 * care contine informatii de baza si un buton de detalii.
 */
public class UserDashboardController {
    @FXML private Label labelWelcome;
    @FXML private Label labelCount;
    @FXML private TextField searchField;
    @FXML private VBox containerAnunturi;

    private final AnuntAdoptieService anuntService = new AnuntAdoptieService();

    private List<AnuntAdoptie> toateAnunturile = new ArrayList<>();

    /**
     * Este apelata automat de JavaFX dupa ce FXML-ul a fost incarcat.
     * Verifica daca exista un utilizator curent in sesiune, apoi:
     * - seteaza mesajul de bun venit
     * - incarca anunturile active
     * - afiseaza lista initiala
     * - porneste mecanismul de filtrare live din search bar (dupa specie)
     */
    @FXML
    public void initialize() {
        User u = Sesiune.getUtilizatorCurent();
        if(u == null) {
            goToLogin();
            return;
        }

        labelWelcome.setText("Bun venit " + u.getNume());

        toateAnunturile = anuntService.gasesteActiv();
        render(toateAnunturile);

        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            String q = newVal == null ? "" : newVal.trim().toLowerCase();
            if(q.isEmpty()) {
                render(toateAnunturile);
            } else {
                List<AnuntAdoptie> filtered = toateAnunturile.stream()
                        .filter(a -> a.getAnimal() != null
                                && a.getAnimal().getSpecie() != null
                                && a.getAnimal().getSpecie().toString().toLowerCase().contains(q))
                        .toList();
                render(filtered);
            }
        });
    }

    /**
     * Re-randeaza lista de anunturi in container.
     * Curata continutul existent, actualizeaza contorul de rezultate
     * si adauga pe rand carduri pentru fiecare anunt primit.
     * @param lista lista de anunturi care trebuie afisata
     */
    private void render(List<AnuntAdoptie> lista) {
        containerAnunturi.getChildren().clear();
        labelCount.setText(lista.size() + " rezultate");
        for(AnuntAdoptie a : lista) {
            containerAnunturi.getChildren().add(createCard(a));
        }
    }

    /**
     * Construieste un “card” vizual pentru un anunt.
     * Cardul contine:
     * - titlul anuntului
     * - informatii rapide despre animal (specie, nume, varsta, sex)
     * - o descriere scurtata
     * - buton de detalii care salveaza anuntul selectat si navigheaza la ecranul de detalii
     * @param anunt anuntul pentru care se creeaza cardul
     * @return un AnchorPane configurat ca card pentru lista din dashboard
     */
    private AnchorPane createCard(AnuntAdoptie anunt) {
        AnchorPane card = new AnchorPane();
        card.setPrefWidth(570);
        card.setPrefHeight(120);
        card.setStyle("-fx-background-color: white; -fx-border-color: #dddddd; -fx-border-radius: 8; -fx-background-radius: 8;");

        Label title = new Label(anunt.getTitlu());
        title.setFont(Font.font("Arial Black", 14));
        title.setLayoutX(14);
        title.setLayoutY(12);

        String specie = anunt.getAnimal() != null ? String.valueOf(anunt.getAnimal().getSpecie()) : "-";
        String nume = anunt.getAnimal() != null ? anunt.getAnimal().getNume() : "-";
        int varsta = anunt.getAnimal() != null ? anunt.getAnimal().getVarsta() : 0;
        String sex = anunt.getAnimal() != null ? anunt.getAnimal().getSex() : "-";

        Label info = new Label("Specie: " + specie + " | Nume: " + nume + " | Vârstă: " + varsta + " | Sex: " + sex);
        info.setFont(Font.font("Arial", 12));
        info.setLayoutX(14);
        info.setLayoutY(44);

        Label desc = new Label(shorten(anunt.getDescriere(), 90));
        desc.setFont(Font.font("Arial", 12));
        desc.setStyle("-fx-text-fill: #555;");
        desc.setLayoutX(14);
        desc.setLayoutY(66);
        desc.setPrefWidth(380);

        Button btn = new Button("Vezi detalii");
        btn.setStyle("-fx-background-color: #16706c; -fx-text-fill: white; -fx-cursor: hand;");
        btn.setPrefWidth(130);
        btn.setPrefHeight(34);
        btn.setLayoutX(420);
        btn.setLayoutY(42);

        btn.setOnAction(e -> {
            centru_adoptie.utils.Selectat.setAnunt(anunt);
            Stage stage = (Stage) containerAnunturi.getScene().getWindow();
            Navigator.goTo(stage, "/fxml/user_detalii_anunt.fxml", "Detalii anunt");
        });

        card.getChildren().addAll(title, info, desc, btn);
        return card;
    }

    /**
     * Scurteaza un text la un numar maxim de caractere, ca sa arate bine in lista.
     * Daca textul este mai lung decat limita, se taie si se adauga "...".
     * @param s textul original
     * @param max numarul maxim de caractere
     * @return textul scurtat sau originalul daca e deja suficient de scurt
     */
    private String shorten(String s, int max) {
        if (s == null) return "";
        s = s.trim();
        return s.length() <= max ? s : s.substring(0, max) + "...";
    }

    /**
     * Handler pentru butonul Anunturi din sidebar.
     * In momentul de fata nu face nimic deoarece dashboard-ul este deja pagina cu anunturi.
     * Se poate folosi daca vrei sa faci refresh la lista sau sa revii la lista din detalii.
     */
    @FXML
    private void onAnunturi() {}

    /**
     * Navigheaza spre ecranul Cererile mele.
     * Este folosit atunci cand utilizatorul vrea sa vada toate cererile trimise
     * si statusul lor.
     */
    @FXML
    private void onCererileMele() {
        Stage stage = (Stage) labelWelcome.getScene().getWindow();
        Navigator.goTo(stage, "/fxml/user_cereri.fxml", "Cererile mele");
    }

    /**
     * Delogheaza utilizatorul.
     * Curata sesiunea curenta si trimite utilizatorul inapoi la pagina de login.
     */
    @FXML
    private void onLogout() {
        Sesiune.curatare();
        goToLogin();
    }

    /**
     * Navigheaza spre pagina de login.
     * Metoda incearca sa obtina Stage-ul in siguranta chiar si in situatii in care
     * anumite componente nu sunt inca atasate la scena.
     */
    private void goToLogin() {
        Stage stage = (Stage) (labelWelcome != null && labelWelcome.getScene() != null
                ? labelWelcome.getScene().getWindow()
                : searchField.getScene().getWindow());
        Navigator.goTo(stage, "/fxml/login.fxml", "Centru de adoptii - Login");
    }
}
