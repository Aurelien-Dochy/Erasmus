import java.io.File;
import java.util.Scanner;

public class UsePlatform {
    private Platform platform;
    private boolean isCSVLoaded;
    private boolean isConfigLoaded;
    private boolean isCountryFiltred;
    private boolean isAffectationPerformed;

    public UsePlatform() {
        platform = new Platform();
        isCSVLoaded = false;
        isConfigLoaded = false;
        isCountryFiltred = false;
        isAffectationPerformed = false;
    }

    public void run() {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Bienvenue dans l'application d'affectation!");

        File configFile = new File("config.csv");
        if (configFile.exists()) {
            loadConfigFile(configFile);
            isCSVLoaded = true;
            isConfigLoaded = true;
            isCountryFiltred = true;
            performAffectation();
            isAffectationPerformed = true;
        }

        boolean running = true;
        while (running) {
            System.out.println("\nMenu:");
            System.out.println("1. Charger un fichier CSV");
            System.out.println("2. Charger les configurations à partir d'un fichier");
            System.out.println("3. Afficher la liste des étudiants");
            System.out.println("4. Effectuer l'affectation");
            System.out.println("5. Exporter le résultat d'affectation");
            System.out.println("6. Quitter");

            System.out.print("Choix : ");
            String choiceStr = scanner.nextLine();
            int choice;
            try {
                choice = Integer.parseInt(choiceStr);
            } catch (NumberFormatException e) {
                System.out.println("Choix invalide! Veuillez réessayer.");
                continue;
            }
            switch (choice) {
                case 1:
                    loadCSV(scanner);
                    break;
                case 2:
                    loadConfig(scanner);
                    break;
                case 3:
                    displayStudentsList();
                    break;
                case 4:
                    if (isCSVLoaded && !isAffectationPerformed) {
                        filterCountries(scanner);
                        performAffectation();
                        displayAffectationResults();
                        isAffectationPerformed = true;
                    } else if (isAffectationPerformed) {
                        displayAffectationResults();
                    }
                    break;
                case 5:
                    exportAffectationResult(scanner);
                    break;
                case 6:
                    running = false;
                    break;
                default:
                    System.out.println("Choix invalide! Veuillez réessayer.");
            }
        }

        System.out.println("Merci d'avoir utilisé l'application d'affectation. Au revoir!");
    }

    private void loadCSV(Scanner scanner) {
        if (!isCSVLoaded) {
            System.out.print("Chemin du fichier CSV : ");
            String csvPath = scanner.nextLine();
            try {
                platform.importCsv(csvPath);
                System.out.println("Fichier CSV chargé avec succès!");
                isCSVLoaded = true;
            } catch (Exception e) {
                System.out.println("Erreur lors du chargement du fichier CSV : " + e.getMessage());
            }
        } else {
            System.out.println("Le fichier CSV est déjà chargé!");
        }
    }

    private void loadConfig(Scanner scanner) {
        if (!isConfigLoaded) {
            System.out.print("Chemin du fichier de configuration : ");
            String configPath = scanner.nextLine();
            try {
                platform.loadConfig(configPath);
                System.out.println("Configurations chargées avec succès!");
                isConfigLoaded = true;
                isCSVLoaded = true;
            } catch (Exception e) {
                System.out.println("Erreur lors du chargement des configurations : " + e.getMessage());
            }
        } else {
            System.out.println("Les configurations sont déjà chargées!");
        }
    }

    private void displayStudentsList() {
        if (isCSVLoaded) {
            System.out.println("Liste des étudiants :");
            for (Teenager student : platform.getStudents()) {
                System.out.println(student);
            }
        } else {
            System.out.println("Le fichier CSV n'est pas encore chargé!");
        }
    }

    private void filterCountries(Scanner scanner) {
        if (platform.getCountries().size() >= 2) {
            System.out.println("Choisissez deux pays parmi la liste suivante :");
            int index = 1;
            for (Country country : platform.getCountries()) {
                System.out.println(index + ". " + country);
                index++;
            }

            System.out.print("Choix du premier pays : ");
            int firstCountryIndex = scanner.nextInt();
            scanner.nextLine(); // Clear the newline character
            System.out.print("Choix du deuxième pays : ");
            int secondCountryIndex = scanner.nextInt();
            scanner.nextLine(); // Clear the newline character

            if (firstCountryIndex >= 1 && firstCountryIndex <= platform.getCountries().size()
                    && secondCountryIndex >= 1 && secondCountryIndex <= platform.getCountries().size()
                    && firstCountryIndex != secondCountryIndex) {
                Country firstCountry = platform.getCountries().get(firstCountryIndex - 1);
                Country secondCountry = platform.getCountries().get(secondCountryIndex - 1);
                platform.filterCountries(firstCountry, secondCountry);
                System.out.println("Pays sélectionnés avec succès : " + firstCountry + ", " + secondCountry);
                isCountryFiltred = true;
            } else {
                System.out.println("Choix de pays invalide! Veuillez réessayer.");
            }
        } else {
            System.out.println("Il n'y a pas suffisamment de pays disponibles pour effectuer le filtrage.");
        }
    }

    private void performAffectation() {
        if (isCSVLoaded && isCountryFiltred && !isAffectationPerformed) {
            try {
                platform.proceedAffectation();
                System.out.println("Affectation effectuée avec succès!");
                isAffectationPerformed = true;
            } catch (Exception e) {
                System.out.println("Erreur lors de l'affectation : " + e.getMessage());
            }
        } else if (!isCSVLoaded) {
            System.out.println("Le fichier CSV n'est pas encore chargé!");
        } else if (!isCountryFiltred) {
            System.out.println("Les pays n'ont pas encore été filtrés!");
        } else {
            System.out.println("L'affectation a déjà été effectuée!");
        }
    }

    private void exportAffectationResult(Scanner scanner) {
        if (isCSVLoaded && isAffectationPerformed) {
            System.out.print("Chemin du fichier d'exportation : ");
            String exportPath = scanner.nextLine();
            try {
                platform.exportResult(exportPath);
                System.out.println("Résultat d'affectation exporté avec succès!");
            } catch (Exception e) {
                System.out.println("Erreur lors de l'exportation du résultat d'affectation : " + e.getMessage());
            }
        } else if (!isCSVLoaded) {
            System.out.println("Le fichier CSV n'est pas encore chargé!");
        } else if (!isAffectationPerformed) {
            System.out.println("L'affectation n'a pas encore été effectuée!");
        }
    }

    private void loadConfigFile(File configFile) {
        try {
            platform.loadConfig(configFile.getAbsolutePath());
            System.out.println("Fichier de configuration chargé avec succès!");
            isConfigLoaded = true;
        } catch (Exception e) {
            System.out.println("Erreur lors du chargement du fichier de configuration : " + e.getMessage());
        }
    }

    private void displayAffectationResults() {
        if (isCSVLoaded && isConfigLoaded && isAffectationPerformed) {
            System.out.println("Résultats d'affectation :");
            for (Couple students : platform.getCouples()) {
                System.out.println(students);
            }
        }
    }

    public static void main(String[] args) {
        UsePlatform application = new UsePlatform();
        application.run();
    }
}
