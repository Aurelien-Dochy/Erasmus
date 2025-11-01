import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

/**
 * Contrôleur de la page d'accueil.
 */
public class HomeController {
    private Main main;

    @FXML
    Button goCSVImport;
    @FXML
    Button goHistoryList;

    /**
     * Définit l'instance principale de l'application.
     *
     * @param main l'instance principale de l'application
     */
    public void setMain(Main main) {
        this.main = main;
    }

    /**
     * Méthode appelée lors du clic sur le bouton "Nouvelle affectation".
     *
     * @param event l'événement du clic
     */
    public void pressedNewAffectation(ActionEvent event) {
        main.showCSVFilePicker();
    }

    /**
     * Méthode appelée lors du clic sur le bouton "Historique des affectations".
     *
     * @param event l'événement du clic
     */
    public void pressedHistoryList(ActionEvent event) {
        main.showHistoryList();
    }
}
