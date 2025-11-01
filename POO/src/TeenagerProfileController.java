import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

/**
 * Contrôleur de la fenêtre de profil d'un adolescent.
 */
public class TeenagerProfileController {
    private Main main;
    private Stage stage;
    private Teenager t;

    @FXML
    TextField name;
    @FXML
    TextField hobbies;
    @FXML
    TextField guestFood;
    @FXML
    TextField hostFood;
    @FXML
    DatePicker birthDate;
    @FXML
    ComboBox<String> gender;
    @FXML
    CheckBox hasAnimals;
    @FXML
    CheckBox animalAllergy;
    @FXML
    ToggleGroup pairGender;
    @FXML
    RadioButton pairGenderMale;
    @FXML
    RadioButton pairGenderFemale;
    @FXML
    RadioButton pairGenderUnspecified;

    /**
     * Définit l'instance principale de l'application.
     *
     * @param main l'instance principale de l'application
     */
    public void setMain(Main main){
        this.main = main;
    }

    /**
     * Définit la fenêtre de la vue du profil de l'adolescent.
     *
     * @param stage la fenêtre de la vue du profil de l'adolescent
     */
    public void setStage(Stage stage){
        this.stage = stage;
    }

    /**
     * Définit l'adolescent associé au profil.
     *
     * @param t l'adolescent associé au profil
     */
    public void setTeenager(Teenager t){
        this.t = t;
    }

    /**
     * Remplit les champs de la vue avec les informations de l'adolescent.
     */
    public void setContents(){
        name.setText(t.getName());
        hobbies.setText(t.getCriterion(CriterionName.HOBBIES).getValue());
        guestFood.setText(t.getCriterion(CriterionName.GUEST_FOOD).getValue());
        hostFood.setText(t.getCriterion(CriterionName.HOST_FOOD).getValue());
        birthDate.setValue(t.getBirthDate());
        gender.getItems().addAll("male", "female", "other");
        gender.setValue(t.getCriterion(CriterionName.GENDER).getValue());
        switch (t.getCriterion(CriterionName.PAIR_GENDER).getValue()) {
            case "male" -> pairGender.selectToggle(pairGenderMale);
            case "female" -> pairGender.selectToggle(pairGenderFemale);
            default -> pairGender.selectToggle(pairGenderUnspecified);
        }
        hasAnimals.setSelected(t.getCriterion(CriterionName.HOST_HAS_ANIMAL).getValue().equals("yes"));
        animalAllergy.setSelected(t.getCriterion(CriterionName.GUEST_ANIMAL_ALLERGY).getValue().equals("yes"));
    }

    /**
     * Sauvegarde les modifications apportées au profil de l'adolescent.
     */
    public void save(){
        t.setName(name.getText());
        t.getCriterion(CriterionName.HOBBIES).setValue(hobbies.getText());
        t.getCriterion(CriterionName.GUEST_FOOD).setValue(guestFood.getText());
        t.getCriterion(CriterionName.HOST_FOOD).setValue(hostFood.getText());
        t.setBirthDate(birthDate.getValue());
        t.getCriterion(CriterionName.GENDER).setValue(gender.getValue());
        if(pairGender.getSelectedToggle().equals(pairGenderMale)){
            t.getCriterion(CriterionName.PAIR_GENDER).setValue("male");
        }else if(pairGender.getSelectedToggle().equals(pairGenderFemale)){
            t.getCriterion(CriterionName.PAIR_GENDER).setValue("female");
        }
        if(hasAnimals.isSelected()){
            t.getCriterion(CriterionName.HOST_HAS_ANIMAL).setValue("yes");
        }else{
            t.getCriterion(CriterionName.HOST_HAS_ANIMAL).setValue("no");
        }
        if(animalAllergy.isSelected()) {
            t.getCriterion(CriterionName.GUEST_ANIMAL_ALLERGY).setValue("yes");
        }else{
            t.getCriterion(CriterionName.GUEST_ANIMAL_ALLERGY).setValue("no");
        }
        stage.close();
        System.out.println(t);
    }

    /**
     * Annule les modifications apportées au profil de l'adolescent et ferme la fenêtre.
     */
    public void cancel(){
        stage.close();
    }
}
