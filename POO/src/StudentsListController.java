import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Contrôleur de la liste des étudiants.
 */
public class StudentsListController {
    private Main main;

    @FXML
    ListView<Teenager> studentsListView;
    @FXML
    TextArea studentDetails;
    @FXML
    Button goAffect;
    @FXML
    Button deleteStudent;

    public static ArrayList<Teenager> studentsAffected;

    /**
     * Définit l'instance principale de l'application.
     *
     * @param main l'instance principale de l'application
     */
    public void setMain(Main main){
        this.main = main;
    }

    /**
     * Définit la liste des étudiants à afficher dans la vue.
     *
     * @param p la plateforme contenant la liste des étudiants
     */
    public void setStudentsListView(Platform p){
        for (Teenager t : p.getStudents()){
            if(!t.getCriterion(CriterionName.GHOST).getValue().equals("yes")) {
                this.studentsListView.getItems().add(t);
            }
        }
        goAffect.setDisable(true);
        deleteStudent.setDisable(true);
        this.studentsListView.setCellFactory(studentsListView -> new StudentsListController.CellRender());
        this.studentsListView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                goAffect.setDisable(false);
                deleteStudent.setDisable(false);
                Teenager selectedStudent = newValue;
                studentDetails.setText(
                        "ID: " + selectedStudent.getId() + "\n" +
                                "Nom: " + selectedStudent.getName() + "\n" +
                                "Nationalité: " + selectedStudent.getNationality().name()
                                + "\n Âge: " + (LocalDate.now().getYear() - selectedStudent.getBirthYear())
                                + "\n Hobbies: " + selectedStudent.getCriterion(CriterionName.HOBBIES).getValue()
                                + "\n Genre: " + selectedStudent.getCriterion(CriterionName.GENDER).getValue() + " / Préférence: - "+ selectedStudent.getCriterion(CriterionName.PAIR_GENDER).getValue()
                                + "\n Régime particulier: " + selectedStudent.getCriterion(CriterionName.GUEST_FOOD).getValue()
                                + "\n Allergies: " + selectedStudent.getCriterion(CriterionName.GUEST_ANIMAL_ALLERGY).getValue()
                );
                goAffect.setDisable(studentsAffected != null && studentsAffected.contains(selectedStudent));
                deleteStudent.setDisable(studentsAffected != null && studentsAffected.contains(selectedStudent));
            }
        });
    }

    /**
     * Effectue l'affectation manuelle d'un étudiant à un pays.
     */
    public void manualAffect(){
        Teenager t = this.studentsListView.getSelectionModel().getSelectedItem();
        Country c = t.getNationality();
        main.showManualAffect(t, c);
        goAffect.setDisable(true);
        deleteStudent.setDisable(true);
    }

    /**
     * Affiche la page de résultat de l'affectation.
     */
    public void goAlgo(){
        main.showAffectationResult();
    }

    /**
     * Affiche la page des paramètres des critères.
     */
    public void goCriterionSettings(){
        main.showCriterionSettings();
    }

    /**
     * Supprime l'étudiant sélectionné de la liste.
     */
    public void deleteStudent(){
        // TODO
    }

    /**
     * Définit la liste des étudiants affectés à des pays.
     *
     * @param studentsAffected la liste des étudiants affectés
     */
    public void setStudentAffected(ArrayList<Teenager> studentsAffected){
        StudentsListController.studentsAffected = studentsAffected;
        studentsListView.refresh();
        studentsListView.getSelectionModel().clearSelection();
    }

    /**
     * Rendu personnalisé des cellules de la liste des étudiants.
     */
    static class CellRender extends ListCell<Teenager> {
        @Override
        public void updateItem(Teenager item, boolean empty){
            super.updateItem(item, empty);
            if (item != null){
                if (studentsAffected != null && studentsAffected.contains(item)) {
                    setStyle("-fx-font-weight: bold; -fx-underline: true;");
                } else {
                    setStyle("");
                }
                setText(item.getId()+" - "+item.getName()+ ": "+item.getNationality().name());
            }
        }
    }

    /**
     * Retourne à la page principale.
     */
    public void goBack() {
        main.start(new Stage());
    }
}
