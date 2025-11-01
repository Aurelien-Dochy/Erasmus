import javafx.fxml.FXML;
import javafx.scene.control.Slider;
import javafx.stage.Stage;

/**
 * Contrôleur des paramètres des critères d'affectation.
 */
public class CriterionSettingsController {

    private Main main;
    private Stage stage;

    @FXML
    Slider impGender;
    @FXML
    Slider impHobbies;
    @FXML
    Slider impAge;
    @FXML
    Slider impFood;
    @FXML
    Slider impAnimal;

    /**
     * Définit l'instance principale de l'application.
     *
     * @param main l'instance principale de l'application
     */
    public void setMain(Main main){
        this.main = main;
    }

    /**
     * Définit la fenêtre de dialogue associée au contrôleur.
     *
     * @param stage la fenêtre de dialogue
     */
    public void setStage(Stage stage){
        this.stage = stage;
    }

    /**
     * Initialise les curseurs des paramètres avec les valeurs actuelles.
     */
    public void setSliders(){
        impGender.adjustValue(AffectationUtil.impGender);
        impHobbies.adjustValue(AffectationUtil.impHobbies);
        impAge.adjustValue(AffectationUtil.impAge);
        impFood.adjustValue(AffectationUtil.impFood);
        impAnimal.adjustValue(AffectationUtil.impAnimal);
    }

    /**
     * Applique les nouveaux paramètres des critères.
     */
    public void apply(){
        AffectationUtil.impGender = (int) impGender.getValue();
        AffectationUtil.impHobbies = (int) impHobbies.getValue();
        AffectationUtil.impAge = (int) impAge.getValue();
        AffectationUtil.impFood = (int) impFood.getValue();
        AffectationUtil.impAnimal = (int) impAnimal.getValue();
        this.stage.close();
    }

    /**
     * Ferme la fenêtre de dialogue sans appliquer les modifications.
     */
    public void close(){
        this.stage.close();
    }
}
