import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Contrôleur de l'affectation manuelle.
 */
public class ManualAffectController {

    private Main main;
    private Stage stage;
    private Teenager selectedStudent;

    @FXML
    ListView<Teenager> studentsListView;
    @FXML
    TextArea studentDetails;

    /**
     * Définit l'instance principale de l'application et l'étudiant sélectionné.
     *
     * @param main           l'instance principale de l'application
     * @param selectedStudent l'étudiant sélectionné
     */
    public void setMain(Main main, Teenager selectedStudent) {
        this.main = main;
        this.selectedStudent = selectedStudent;
    }

    /**
     * Définit la fenêtre de la scène.
     *
     * @param stage la fenêtre de la scène
     */
    public void setStage(Stage stage) {
        this.stage = stage;
    }

    /**
     * Définit la liste des étudiants à afficher dans la liste.
     *
     * @param platform la plateforme contenant les étudiants
     * @param country  le pays à filtrer
     */
    public void setStudentsListView(Platform platform, Country country) {
        List<Country> countries = new ArrayList<>(platform.getCountries());
        countries.remove(country);
        Country otherCountry = countries.get(0);
        for (Teenager teenager : platform.getStudents()) {
            if (teenager.getNationality().equals(otherCountry) && !teenager.getCriterion(CriterionName.GHOST).getValue().equals("yes")) {
                this.studentsListView.getItems().add(teenager);
            }
        }
        this.studentsListView.setCellFactory(studentsListView -> new StudentsListController.CellRender());
        this.studentsListView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                Teenager selectedStudent = newValue;
                studentDetails.setText(
                        "ID: " + selectedStudent.getId() + "\n" +
                                "Nom: " + selectedStudent.getName() + "\n" +
                                "Nationalité: " + selectedStudent.getNationality().name() +
                                "\n Âge: " + (LocalDate.now().getYear() - selectedStudent.getBirthYear()) +
                                "\n Hobbies: " + selectedStudent.getCriterion(CriterionName.HOBBIES).getValue() +
                                "\n Genre: " + selectedStudent.getCriterion(CriterionName.GENDER).getValue() +
                                "\n Régime particulier: " + selectedStudent.getCriterion(CriterionName.GUEST_FOOD).getValue() +
                                "\n Allergies: " + selectedStudent.getCriterion(CriterionName.GUEST_ANIMAL_ALLERGY).getValue()
                );
            }
        });
    }

    /**
     * Effectue l'affectation entre l'étudiant sélectionné et l'étudiant choisi dans la liste.
     */
    public void affect() {
        Teenager selectedStudent = this.studentsListView.getSelectionModel().getSelectedItem();
        main.affect(selectedStudent, this.selectedStudent);
        stage.close();
    }

    /**
     * Annule l'affectation manuelle et ferme la fenêtre.
     */
    public void cancel() {
        stage.close();
    }
}
