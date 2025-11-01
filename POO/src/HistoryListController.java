import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

/**
 * Contrôleur de la liste d'historique des affectations.
 */
public class HistoryListController {
    private Main main;

    @FXML
    Button goLoadAffectation;
    @FXML
    Button goBack;
    @FXML
    ListView<Platform> historyListView;

    /**
     * Définit l'instance principale de l'application.
     *
     * @param main l'instance principale de l'application
     */
    public void setMain(Main main) {
        this.main = main;
    }

    /**
     * Méthode appelée lors du clic sur le bouton "Retour".
     *
     * @param event l'événement du clic
     */
    public void goBack(ActionEvent event) {
        main.start(new Stage());
    }

    /**
     * Définit la liste d'historique des affectations à afficher.
     *
     * @param h l'objet History contenant l'historique des affectations
     */
    public void setHistoryListView(History h) {
        for (Platform p : h.getHistory().values()) {
            this.historyListView.getItems().add(p);
        }
        this.historyListView.setCellFactory(historyListView -> new CellRender());
    }

    /**
     * Méthode appelée lors du chargement d'une affectation sélectionnée.
     *
     * @param event l'événement du clic
     */
    public void loadAffectation(ActionEvent event) {
        Platform p = this.historyListView.getSelectionModel().getSelectedItem();
        if (p != null) {
            main.showAffectationResult(p);
        }
    }

    /**
     * Classe interne pour personnaliser l'affichage des éléments de la liste.
     */
    static class CellRender extends ListCell<Platform> {
        @Override
        public void updateItem(Platform item, boolean empty) {
            super.updateItem(item, empty);
            if (item != null) {
                setText(item.getName());
            }
        }
    }
}
