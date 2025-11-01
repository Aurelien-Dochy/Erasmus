import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe principale de l'application d'affectation des étudiants.
 */
public class Main extends Application {

    History platformHistory;
    private List<Stage> openStages = new ArrayList<>();
    Platform platform;

    Stage mainStage;

    private StudentsListController controller;

    protected static ArrayList<Teenager> manuallyAffected;

    /**
     * Méthode principale qui démarre l'application.
     *
     * @param stage la fenêtre principale de l'application
     */
    @Override
    public void start(Stage stage) {
        closeOpenStages();
        try {
            mainStage = stage;
            manuallyAffected = new ArrayList<>();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Home.fxml"));
            Parent root = loader.load();
            HomeController controller = loader.getController();
            if(!DataStorageUtil.exists("history.affec")){
                History h = new History();
                h.saveHistory(Path.of(DataStorageUtil.getDataDirectory().toString(), "history.affec").toString());
            }
            platformHistory = History.loadHistory(Path.of(DataStorageUtil.getDataDirectory().toString(), "history.affec").toString());
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Affectation");
            stage.setResizable(false);
            stage.show();
            openStages.add(stage);
            controller.setMain(this);
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    /**
     * Affiche la liste de l'historique des affectations.
     */
    public void showHistoryList() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("HistoryList.fxml"));
            Parent root = loader.load();
            HistoryListController controller = loader.getController();

            Scene scene = new Scene(root);
            mainStage.setScene(scene);
            mainStage.setTitle("Historique des affectations");
            mainStage.setResizable(false);
            mainStage.show();
            controller.setMain(this);
            controller.setHistoryListView(platformHistory);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Affiche le sélecteur de fichiers CSV.
     */
    public void showCSVFilePicker() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choisir un fichier CSV");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichier CSV", "*.csv"));
        File selectedFile = fileChooser.showOpenDialog(new Stage());
        if (selectedFile != null) {
            try {
                Platform p = new Platform();
                p.importCsv(selectedFile.getAbsolutePath());
                platform = p;
                showSelectCountries();
            } catch (IOException e) {
                e.printStackTrace();
            } catch (InvalidFileStructure e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Affiche le sélecteur de pays.
     */
    public void showSelectCountries() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("SelectCountries.fxml"));
            Parent root = loader.load();
            SelectCountriesController controller = loader.getController();
            Scene scene = new Scene(root);
            mainStage.setScene(scene);
            mainStage.setTitle("Sélection des pays");
            mainStage.setResizable(false);
            mainStage.show();
            controller.setMain(this);
            controller.setCountriesListView(platform.getCountries());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Affiche la liste des étudiants pour les pays sélectionnés.
     *
     * @param c1 le premier pays sélectionné
     * @param c2 le deuxième pays sélectionné
     */
    public void showStudentsList(Country c1, Country c2) {
        platform.filterCountries(c1, c2);
        FXMLLoader loader = new FXMLLoader(getClass().getResource("StudentsList.fxml"));
        Parent root = null;
        try {
            root = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        controller = loader.getController();
        controller.setMain(this);
        Scene scene = new Scene(root);
        mainStage.setScene(scene);
        mainStage.setResizable(false);
        mainStage.setTitle("Liste des étudiants");
        mainStage.show();
        controller.setStudentsListView(platform);
    }

    /**
     * Affiche la fenêtre d'affectation manuelle pour un étudiant et un pays donnés.
     *
     * @param t l'étudiant sélectionné
     * @param c le pays sélectionné
     */
    public void showManualAffect(Teenager t, Country c){
        FXMLLoader loader = new FXMLLoader(getClass().getResource("ManualAffect.fxml"));
        Parent root;
        try {
            root = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        ManualAffectController controller = loader.getController();
        controller.setMain(this, t);
        Scene scene = new Scene(root);
        Stage stage = new Stage();
        controller.setStage(stage);
        stage.setScene(scene);
        stage.setResizable(false);
        stage.setTitle("Affecter un étudiant");
        stage.show();
        openStages.add(stage);
        controller.setStudentsListView(platform, c);
    }

    /**
     * Affiche les résultats d'affectation.
     */
    public void showAffectationResult(){
        try {
            platform.proceedAffectation(manuallyAffected);
        } catch (InvalidCriterionName e) {
            throw new RuntimeException(e);
        }
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AffectationResult.fxml"));
            Parent root = loader.load();
            AffectationResultController controller = loader.getController();
            Scene scene = new Scene(root);
            mainStage.setScene(scene);
            mainStage.setResizable(false);
            mainStage.setTitle("Résultats d'affectation");
            mainStage.show();
            controller.setMain(this);
            controller.setListViews(platform.getCouples());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Méthode pour fermer les autres fenêtres ouvertes.
     */
    private void closeOpenStages() {
        for (Stage stage : openStages) {
            stage.close();
        }
        openStages.clear();
    }

    /**
     * Enregistre les résultats d'affectation dans l'historique.
     */
    public void saveResult() {
        platformHistory.addPlatform(platform);
        try {
            platformHistory.saveHistory(Path.of(DataStorageUtil.getDataDirectory().toString(), "history.affec").toString());
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Succès");
            alert.setHeaderText("Votre affectation a été sauvegardée");
            alert.setContentText("Vous pouvez la retrouver dans l'historique.");
            alert.showAndWait();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Affiche les résultats d'affectation à partir d'une plateforme donnée.
     *
     * @param p la plateforme d'affectation
     */
    public void showAffectationResult(Platform p) {
        platform = p;
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AffectationResult.fxml"));
            Parent root = loader.load();
            AffectationResultController controller = loader.getController();
            Scene scene = new Scene(root);
            mainStage.setScene(scene);
            mainStage.setResizable(false);
            mainStage.setTitle("Résultats d'affectation");
            mainStage.show();
            controller.setMain(this);
            controller.setListViews(platform.getCouples());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Effectue une affectation manuelle entre deux étudiants.
     *
     * @param t                l'étudiant à affecter
     * @param selectedStudent l'étudiant sélectionné
     */
    public void affect(Teenager t, Teenager selectedStudent) {
        platform.affect(t, selectedStudent);
        ArrayList<Teenager> students = new ArrayList<>();
        students.add(t);
        students.add(selectedStudent);
        controller.setStudentAffected(students);
        manuallyAffected.addAll(students);
    }

    /**
     * Affiche la fenêtre des paramètres des critères.
     */
    public void showCriterionSettings(){
        FXMLLoader loader = new FXMLLoader(getClass().getResource("CriterionSettings.fxml"));
        Parent root = null;
        try {
            root = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        CriterionSettingsController controller = loader.getController();
        Scene scene = new Scene(root);
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.setResizable(false);
        stage.setTitle("Paramètres des critères");
        stage.show();
        controller.setMain(this);
        controller.setStage(stage);
        controller.setSliders();
    }

    /**
     * Affiche le profil d'un étudiant.
     *
     * @param t l'étudiant sélectionné
     */
    public void showTeenagerProfile(Teenager t){
        FXMLLoader loader = new FXMLLoader(getClass().getResource("TeenagerProfile.fxml"));
        Parent root;
        try{
            root = loader.load();
        }catch (IOException e){
            throw new RuntimeException(e);
        }
        TeenagerProfileController controller = loader.getController();
        Scene scene = new Scene(root);
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.setResizable(false);
        stage.setTitle("Profil d'un étudiant");
        stage.show();
        controller.setMain(this);
        controller.setStage(stage);
        controller.setTeenager(t);
        controller.setContents();
        System.out.println(t); 
    }
}
