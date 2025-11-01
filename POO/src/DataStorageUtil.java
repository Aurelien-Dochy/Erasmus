import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Classe utilitaire pour la gestion du stockage des données.
 */
public class DataStorageUtil {

    /**
     * Retourne le répertoire de données en fonction du système d'exploitation.
     *
     * @return le chemin du répertoire de données
     */
    public static Path getDataDirectory() {
        String os = System.getProperty("os.name").toLowerCase();
        Path dataDir;

        if (os.contains("win")) {
            String appData = System.getenv("APPDATA");
            dataDir = Paths.get(appData, "SAE2.01");
        } else if (os.contains("mac")) {
            String userHome = System.getProperty("user.home");
            dataDir = Paths.get(userHome, "Library", "Application Support", "SAE2.01");
        } else {
            String userHome = System.getProperty("user.home");
            dataDir = Paths.get(userHome, ".SAE2.01");
        }

        // Créer le dossier si nécessaire
        if (!dataDir.toFile().exists()) {
            dataDir.toFile().mkdirs();
        }

        return dataDir;
    }

    /**
     * Vérifie si un fichier existe dans le répertoire de données.
     *
     * @param fileName le nom du fichier
     * @return true si le fichier existe, false sinon
     */
    public static boolean exists(String fileName) {
        return new File(getDataDirectory().toString(), fileName).exists();
    }
}
