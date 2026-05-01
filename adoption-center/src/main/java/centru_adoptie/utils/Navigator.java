package centru_adoptie.utils;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Clasa Navigator e o clasa utilitara cara ajuta la navigarea intre ecranele aplicatiei.
 * Ajuta pentru a nu repeta acelasi cod mereu in controllere. Ea asigura logica de
 * incarcare a fisierelor FXML si schimbarea scenei intr-o fereastra Stage.
 * 1) Incarca layout-ul dintr-un fisier FXML
 * 2) Creeaza o scena noua
 * 3) O seteaza pe fereastra curent
 * 4) Actualizeaza titlul ferestrei
 */
public class Navigator {
    public Navigator() {}

    /**
     * Schimba ecranul curent cu unul nou, incarcat dintr-un fisier FXML.
     * Folosim metoda asta in controllere atunci cand utilizatorul navigheaza
     * intre sectiuni (animale, cereri, anunturi etc.)
     * @param stage fereastra principala unde se va incarca noua scena
     * @param fxml calea catre fisierul FXML care defineste noul ecran
     * @param title titlul care o sa fie afisat in vara ferestrei
     */
    public static void goTo(Stage stage, String fxml, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(Navigator.class.getResource(fxml));
            Scene scene = new Scene(loader.load());
            stage.setScene(scene);
            stage.setTitle(title);
            stage.show();
        } catch(Exception e) {
            e.printStackTrace();
        }
    }
}
