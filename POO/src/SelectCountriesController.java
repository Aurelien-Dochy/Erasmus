import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Contrôleur de la sélection des pays.
 */
public class SelectCountriesController {
    private Main main;

    @FXML
    ListView<Country> hostCountriesListView;
    @FXML
    ListView<Country> guestCountriesListView;
    @FXML
    Button applyCountries;
    @FXML
    Button goBack;

    /**
     * Définit l'instance principale de l'application.
     *
     * @param main l'instance principale de l'application
     */
    public void setMain(Main main) {
        this.main = main;
    }

    /**
     * Retourne à la page principale.
     */
    public void goBack() {
        main.start(new Stage());
    }

    /**
     * Définit la liste des pays à afficher dans les listes.
     *
     * @param countries la liste des pays à afficher
     */
    public void setCountriesListView(List<Country> countries){
        // Gestionnaire d'événements de sélection
        this.hostCountriesListView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            MultipleSelectionModel<Country> selectionModel = hostCountriesListView.getSelectionModel();
            Country c = selectionModel.getSelectedItem();
            guestCountriesListView.getItems().clear();
            for (Country country : countries){
                if (!country.equals(c)){
                    guestCountriesListView.getItems().add(country);
                }
            }
            guestCountriesListView.refresh();
        });
        for (Country c : countries){
            this.hostCountriesListView.getItems().add(c);
        }
        this.hostCountriesListView.setCellFactory(countriesListView -> new SelectCountriesController.CellRender());
        this.guestCountriesListView.setCellFactory(countriesListView -> new SelectCountriesController.CellRender());
    }

    /**
     * Applique les pays sélectionnés et affiche la liste des étudiants correspondants.
     *
     * @param event l'événement du bouton "Appliquer"
     */
    public void applyCountries(ActionEvent event) {
        List<Country> selectedCountries = Arrays.asList(this.hostCountriesListView.getSelectionModel().getSelectedItem(), this.guestCountriesListView.getSelectionModel().getSelectedItem());
        if (this.hostCountriesListView.getSelectionModel().getSelectedItem() != null && this.guestCountriesListView.getSelectionModel().getSelectedItem() != null){
            main.showStudentsList(selectedCountries.get(0), selectedCountries.get(1));
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText("Erreur de sélection");
            alert.setContentText("Vous devez sélectionner exactement 2 pays");
            alert.showAndWait();
        }
    }

    /**
     * Rendu personnalisé des cellules de la liste des pays.
     */
    static class CellRender extends ListCell<Country> {
        @Override
        public void updateItem(Country item, boolean empty){
            super.updateItem(item, empty);
            if (item != null){
                setText(item.toString());
            }
        }
    }
}
