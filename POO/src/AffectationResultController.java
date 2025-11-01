import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Contrôleur de la fenêtre des résultats d'affectation.
 */
public class AffectationResultController {
    private Main main;

    @FXML
    ListView<Couple> couplesListView;
    @FXML
    TextArea coupleDetails;

    // Création du menu contextuel
    ContextMenu contextMenu = new ContextMenu();
    MenuItem editHostItem = new MenuItem("Modifier l'hôte");
    MenuItem editGuestItem = new MenuItem("Modifier l'invité");

    /**
     * Définit l'instance principale de l'application.
     *
     * @param main l'instance principale de l'application
     */
    public void setMain(Main main) {
        this.main = main;
    }

    /**
     * Initialise les listes des couples d'affectation.
     *
     * @param couples la liste des couples d'affectation
     */
    public void setListViews(ArrayList<Couple> couples) {
        couplesListView.getItems().clear();
        couplesListView.refresh();
        contextMenu.getItems().addAll(editHostItem, editGuestItem);
        couplesListView.setContextMenu(contextMenu);
        for (Couple c : couples) {
            this.couplesListView.getItems().add(c);
        }
        this.couplesListView.setCellFactory(hostListView -> new CellRender());
        this.couplesListView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            editHostItem.setDisable(false);
            editGuestItem.setDisable(false);
            if (newValue != null) {
                Couple selectedCouple = newValue;
                if(newValue.getHost().getCriterion(CriterionName.GHOST).getValue().equals("yes")){
                    editHostItem.setDisable(true);
                    coupleDetails.setText("ID: " + selectedCouple.getGuest().getId() + "\n" +
                            "Nom: " + selectedCouple.getGuest().getName() + "\n" +
                            "Nationalité: " + selectedCouple.getGuest().getNationality().name() + "\n" +
                            "Âge: " + (LocalDate.now().getYear() - selectedCouple.getGuest().getBirthYear()) + "\n" +
                            "Hobbies: " + selectedCouple.getGuest().getCriterion(CriterionName.HOBBIES).getValue() + "\n" +
                            "Genre: " + selectedCouple.getGuest().getCriterion(CriterionName.GENDER).getValue() + " / Préférence: - " + selectedCouple.getGuest().getCriterion(CriterionName.PAIR_GENDER).getValue() + "\n" +
                            "Régime particulier: " + selectedCouple.getGuest().getCriterion(CriterionName.GUEST_FOOD).getValue() + "\n" +
                            "Allergies: " + selectedCouple.getGuest().getCriterion(CriterionName.GUEST_ANIMAL_ALLERGY).getValue());

                }else if(newValue.getGuest().getCriterion(CriterionName.GHOST).getValue().equals("yes")){
                    editGuestItem.setDisable(true);
                    coupleDetails.setText( "Nom: " + selectedCouple.getHost().getName() + "\n" +
                            "Nationalité: " + selectedCouple.getHost().getNationality().name() + "\n" +
                            "Âge: " + (LocalDate.now().getYear() - selectedCouple.getHost().getBirthYear()) + "\n" +
                            "Hobbies: " + selectedCouple.getHost().getCriterion(CriterionName.HOBBIES).getValue() + "\n" +
                            "Genre: " + selectedCouple.getHost().getCriterion(CriterionName.GENDER).getValue() + " / Préférence: - " + selectedCouple.getHost().getCriterion(CriterionName.PAIR_GENDER).getValue() + "\n" +
                            "Régime particulier: " + selectedCouple.getHost().getCriterion(CriterionName.GUEST_FOOD).getValue() + "\n" +
                            "Allergies: " + selectedCouple.getHost().getCriterion(CriterionName.GUEST_ANIMAL_ALLERGY).getValue() );
                }else{
                    coupleDetails.setText(
                            "Hôte:\n" +
                                    "ID: " + selectedCouple.getHost().getId() + "\n" +
                                    "Nom: " + selectedCouple.getHost().getName() + "\n" +
                                    "Nationalité: " + selectedCouple.getHost().getNationality().name() + "\n" +
                                    "Âge: " + (LocalDate.now().getYear() - selectedCouple.getHost().getBirthYear()) + "\n" +
                                    "Hobbies: " + selectedCouple.getHost().getCriterion(CriterionName.HOBBIES).getValue() + "\n" +
                                    "Genre: " + selectedCouple.getHost().getCriterion(CriterionName.GENDER).getValue() + " / Préférence: - " + selectedCouple.getHost().getCriterion(CriterionName.PAIR_GENDER).getValue() + "\n" +
                                    "Régime particulier: " + selectedCouple.getHost().getCriterion(CriterionName.GUEST_FOOD).getValue() + "\n" +
                                    "Allergies: " + selectedCouple.getHost().getCriterion(CriterionName.GUEST_ANIMAL_ALLERGY).getValue() +
                                    "\n\nInvité:\n" +
                                    "ID: " + selectedCouple.getGuest().getId() + "\n" +
                                    "Nom: " + selectedCouple.getGuest().getName() + "\n" +
                                    "Nationalité: " + selectedCouple.getGuest().getNationality().name() + "\n" +
                                    "Âge: " + (LocalDate.now().getYear() - selectedCouple.getGuest().getBirthYear()) + "\n" +
                                    "Hobbies: " + selectedCouple.getGuest().getCriterion(CriterionName.HOBBIES).getValue() + "\n" +
                                    "Genre: " + selectedCouple.getGuest().getCriterion(CriterionName.GENDER).getValue() + " / Préférence: - " + selectedCouple.getGuest().getCriterion(CriterionName.PAIR_GENDER).getValue() + "\n" +
                                    "Régime particulier: " + selectedCouple.getGuest().getCriterion(CriterionName.GUEST_FOOD).getValue() + "\n" +
                                    "Allergies: " + selectedCouple.getGuest().getCriterion(CriterionName.GUEST_ANIMAL_ALLERGY).getValue()
                    );
                }

            }
        });
        editHostItem.setOnAction(event -> {
            main.showTeenagerProfile(couplesListView.getSelectionModel().getSelectedItem().getHost());
        });

        editGuestItem.setOnAction(event -> {
            main.showTeenagerProfile(couplesListView.getSelectionModel().getSelectedItem().getGuest());
        });
    }

    /**
     * Retourne à la fenêtre principale.
     */
    public void goBack() {
        main.start(new Stage());
    }

    /**
     * Enregistre les résultats d'affectation.
     */
    public void saveResult() {
        main.saveResult();
    }

    /**
     * Réexécute l'affectation.
     */
    public void runAgain() {
        couplesListView.getItems().clear();
        main.showAffectationResult();
    }

    /**
     * Exporte les résultats au format CSV.
     */
    public void exportCSV() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Enregistrer un fichier");
        fileChooser.showSaveDialog(new Stage());
    }

    /**
     * Classe interne pour personnaliser l'affichage des couples dans la liste.
     */
    static class CellRender extends ListCell<Couple> {
        @Override
        public void updateItem(Couple item, boolean empty) {
            super.updateItem(item, empty);
            if (item != null) {
                String text = "";
                if (Main.manuallyAffected.contains(item.getHost()) && Main.manuallyAffected.contains(item.getGuest())) {
                    text += " (manuel) ";
                }
                setText(text + item.getHost().getName() + " - " + item.getGuest().getName());
            }
        }
    }
}
