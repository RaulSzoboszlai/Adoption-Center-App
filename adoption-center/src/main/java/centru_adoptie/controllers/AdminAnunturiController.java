package centru_adoptie.controllers;

import centru_adoptie.models.Animal;
import centru_adoptie.models.AnuntAdoptie;
import centru_adoptie.models.Rol;
import centru_adoptie.models.User;
import centru_adoptie.services.AnimalService;
import centru_adoptie.services.AnuntAdoptieService;
import centru_adoptie.utils.Navigator;
import centru_adoptie.utils.Sesiune;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.util.List;

/**
 * Controller-ul pentru ecranul de administrare a anunturilor de adoptie.
 * In pagina asta adminul are doua lucruri principale de facut:
 * 1) Sa creeze anunturi noi:
 *    - alege un animal disponibil din ComboBox
 *    - completeaza un titlu si o descriere
 *    - apasa Creeaza
 * 2) Sa gestioneze anunturile active:
 *    - vede o lista (carduri) cu anunturile care sunt inca ACTIVE
 *    - poate inchide un anunt din buton (anuntul devine INCHIS)
 * La deschiderea paginii:
 * - verifica sesiunea si rolul (doar ADMIN are acces aici)
 * - incarca animalele disponibile pentru anunt (neadoptate si fara anunt activ)
 * - incarca lista de anunturi active si o afiseaza
 * Pagina are si navigare catre celelalte sectiuni de admin (Cereri, Animale) + Logout.
 */
public class AdminAnunturiController {
    @FXML private ComboBox<Animal> animalComboBox;
    @FXML private TextField textTitlu;
    @FXML private TextArea textDescriere;
    @FXML private Label labelMesajForm;
    @FXML private VBox containerAnunturi;
    @FXML private Label labelMesajLista;

    private AnimalService animalService = new AnimalService();
    private AnuntAdoptieService anuntService = new AnuntAdoptieService();

    /**
     * Este apelata automat dupa ce FXML-ul a fost incarcat.
     * Verifica daca exista utilizator in sesiune si daca este ADMIN.
     * - daca nu exista utilizator: redirectioneaza la login
     * - daca utilizatorul nu e admin: il duce la dashboard-ul de user
     * Daca totul e ok, incarca:
     * - animalele disponibile pentru crearea unui anunt
     * - anunturile active pentru lista
     */
    @FXML
    public void initialize() {
        User u = Sesiune.getUtilizatorCurent();
        if(u == null) {
            goToLogin();
            return;
        }
        if(u.getRol() != Rol.ADMIN) {
            Stage stage = (Stage) animalComboBox.getScene().getWindow();
            Navigator.goTo(stage, "/fxml/user_dashboard.fxml", "Dashboard");
            return;
        }
        incarcaAnimaleDisponibile();
        incarcaAnunturiActive();
    }

    /**
     * Incarca in ComboBox animalele care pot primi un anunt nou.
     * Lista vine din AnimalService si include doar animalele:
     * - care nu sunt adoptate
     * - care nu au deja un anunt ACTIV
     * In plus, configureaza cum arata fiecare element din lista (CellFactory),
     * ca sa se afiseze mai “uman”: id + specie + nume + varsta.
     */
    private void incarcaAnimaleDisponibile() {
        List<Animal> animale = animalService.findDisponibilePentruAnunt();
        animalComboBox.setItems(FXCollections.observableArrayList(animale));
        animalComboBox.setCellFactory(animalListView -> new ListCell<>() {
            @Override
            protected void updateItem(Animal item, boolean empty) {
                super.updateItem(item, empty);
                if(empty || item == null)
                    setText(null);
                else
                    setText(item.getId() + " - " + item.getSpecie() + " - " + item.getNume() + " - " + item.getVarsta() + " ani");
            }
        });
        animalComboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Animal item, boolean empty) {
                super.updateItem(item, empty);
                if(empty || item == null)
                    setText(null);
                else
                    setText(item.getId() + " - " + item.getSpecie() + " - " + item.getNume() + " - " + item.getVarsta() + " ani");
            }
        });
    }

    /**
     * Incarca lista de anunturi active si le afiseaza ca “carduri” intr-un VBox.
     * Daca lista este goala, afiseaza un mesaj in loc sa lase ecranul “mort”.
     */
    private void incarcaAnunturiActive() {
        labelMesajLista.setVisible(false);
        containerAnunturi.getChildren().clear();

        List<AnuntAdoptie> lista = anuntService.gasesteActiv();
        if(lista.isEmpty()) {
            labelMesajLista.setText("Nu exista anunturi active!");
            labelMesajLista.setStyle("-fx-text-fill: #444;");
            labelMesajLista.setVisible(true);
            return;
        }

        for(AnuntAdoptie a : lista) {
            containerAnunturi.getChildren().add(cardAnunt(a));
        }
    }

    /**
     * Creeaza un card vizual pentru un anunt.
     * Cardul afiseaza:
     * - titlul anuntului
     * - animalul + statusul anuntului
     * - data publicarii
     * Include si un buton “Inchide” care schimba statusul in INCHIS,
     * apoi reincarca lista de anunturi si lista de animale disponibile.
     * @param a anuntul care trebuie afisat
     * @return un AnchorPane formatat ca un card
     */
    private AnchorPane cardAnunt(AnuntAdoptie a) {
        AnchorPane card = new AnchorPane();
        card.setPrefWidth(610);
        card.setPrefHeight(110);
        card.setStyle("-fx-background-color: white; -fx-border-color: #dddddd; -fx-border-radius: 8; -fx-background-radius: 8;");

        Label titlu = new Label(a.getTitlu());
        titlu.setFont(Font.font("Arial Black", 14));
        titlu.setLayoutX(14);
        titlu.setLayoutY(12);

        String specie = (a.getAnimal() != null && a.getAnimal().getSpecie() != null) ? a.getAnimal().getSpecie().toString() : "-";
        String nume = (a.getAnimal() != null) ? a.getAnimal().getNume() : "-";

        Label info = new Label("Animal: " + specie + " - " + nume + " | Status: " + a.getStatus());
        info.setFont(Font.font("Arial", 12));
        info.setLayoutX(14);
        info.setLayoutY(44);

        Label data = new Label("Data anunț: " + a.getDataAnunt());
        data.setFont(Font.font("Arial", 12));
        data.setStyle("-fx-text-fill: #555;");
        data.setLayoutX(14);
        data.setLayoutY(66);

        Button btnInchide = new Button("Închide");
        btnInchide.setPrefWidth(110);
        btnInchide.setPrefHeight(34);
        btnInchide.setLayoutX(480);
        btnInchide.setLayoutY(38);
        btnInchide.setStyle("-fx-background-color: #ffffff; -fx-border-color: #16706c; -fx-text-fill: #16706c; -fx-cursor: hand;");

        btnInchide.setOnAction(e -> {
            if (a.getId() == null) return;
            boolean ok = anuntService.inchideAnunt(a.getId());
            if (!ok) {
                labelMesajLista.setText("Eroare la închiderea anunțului.");
                labelMesajLista.setStyle("-fx-text-fill: red;");
                labelMesajLista.setVisible(true);
                return;
            }
            labelMesajLista.setText("Anunț închis.");
            labelMesajLista.setStyle("-fx-text-fill: green;");
            labelMesajLista.setVisible(true);
            incarcaAnimaleDisponibile();
            incarcaAnunturiActive();
        });

        card.getChildren().addAll(titlu, info, data, btnInchide);
        return card;
    }

    /**
     * Creeaza un anunt nou pe baza campurilor completate in formular.
     * Verifica:
     * - ca adminul exista in sesiune
     * - ca este selectat un animal
     * - ca titlul nu este gol
     * Daca totul este ok, apeleaza AnuntAdoptieService pentru inserarea anuntului,
     * apoi reseteaza formularul si reincarca datele (lista de animale + lista de anunturi).
     */
    @FXML
    private void onCreeazaAnunt() {
        labelMesajForm.setVisible(false);

        User admin = Sesiune.getUtilizatorCurent();
        if(admin == null) {
            goToLogin();
            return;
        }

        Animal animal = animalComboBox.getValue();
        String titlu = textTitlu.getText() != null ? textTitlu.getText().trim() : "";
        String descriere = textDescriere.getText() != null ? textDescriere.getText().trim() : "";

        if(animal == null) {
            showFormError("Selecteaza un animal!");
            return;
        }

        if(titlu.isEmpty()) {
            showFormError("Completeaza titlu!");
            return;
        }

        boolean ok = anuntService.create(animal.getId(), admin.getId(), titlu, descriere);
        if(!ok) {
            showFormError("Nu s-a putut crea anuntul!");
            return;
        }

        labelMesajForm.setText("Anunt creat!");
        labelMesajForm.setStyle("-fx-text-fill: green;");
        labelMesajForm.setVisible(true);

        textTitlu.clear();
        textDescriere.clear();
        animalComboBox.getSelectionModel().clearSelection();
        incarcaAnimaleDisponibile();
        incarcaAnunturiActive();
    }

    /**
     * Afiseaza un mesaj de eroare legat de formular (ex: campuri lipsa).
     * @param mesaj textul care trebuie afisat
     */
    private void showFormError(String mesaj) {
        labelMesajForm.setText(mesaj);
        labelMesajForm.setStyle("-fx-text-fill: red;");
        labelMesajForm.setVisible(true);
    }

    /**
     * Navigheaza spre sectiunea de administrare a cererilor.
     */
    @FXML
    private void onCereri() {
        Stage stage = (Stage) animalComboBox.getScene().getWindow();
        Navigator.goTo(stage, "/fxml/admin_cereri.fxml", "Admin - Cereri");
    }

    /**
     * Handler pentru butonul “Anunturi”.
     * In pagina asta suntem deja pe anunturi, deci momentan nu face nimic.
     */
    @FXML
    private void onAnunturi() {}

    /**
     * Navigheaza spre sectiunea de administrare a animalelor.
     */
    @FXML
    private void onAnimale() {
        Stage stage = (Stage) animalComboBox.getScene().getWindow();
        Navigator.goTo(stage, "/fxml/admin_animale.fxml", "Admin - Animale");
    }

    /**
     * Delogheaza adminul din aplicatie.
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
        Stage stage = (Stage) animalComboBox.getScene().getWindow();
        Navigator.goTo(stage, "/fxml/login.fxml", "Centru de adoptii - Login");
    }

}


