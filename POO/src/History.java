import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashMap;

/**
 * Classe représentant l'historique des plateformes.
 */
public class History implements Serializable {
    private HashMap<LocalDateTime, Platform> history;

    /**
     * Constructeur de la classe History.
     * Initialise un nouvel historique vide.
     */
    public History(){
        this.history = new HashMap<LocalDateTime, Platform>();
    }

    /**
     * Enregistre l'historique dans un fichier spécifié.
     *
     * @param path le chemin du fichier de sauvegarde
     * @throws IOException en cas d'erreur lors de la sauvegarde
     */
    public void saveHistory(String path) throws IOException {
        FileOutputStream fileOut = new FileOutputStream(path);
        ObjectOutputStream out = new ObjectOutputStream(fileOut);
        out.writeObject(this);
        out.close();
    }

    /**
     * Charge un historique depuis un fichier spécifié.
     *
     * @param path le chemin du fichier d'historique à charger
     * @return l'objet History chargé depuis le fichier
     * @throws IOException            en cas d'erreur lors de la lecture du fichier
     * @throws ClassNotFoundException si la classe History n'est pas trouvée lors de la désérialisation
     */
    public static History loadHistory(String path) throws IOException, ClassNotFoundException {
        FileInputStream fileIn = new FileInputStream(path);
        ObjectInputStream in = new ObjectInputStream(fileIn);
        History h = (History) in.readObject();
        in.close();
        return h;
    }

    /**
     * Ajoute une plateforme à l'historique.
     *
     * @param p la plateforme à ajouter
     * @return la date et l'heure d'ajout de la plateforme
     */
    public LocalDateTime addPlatform(Platform p){
        this.history.put(p.getDate(), p);
        return p.getDate();
    }

    /**
     * Récupère la plateforme correspondant à une date et une heure spécifiées.
     *
     * @param date la date et l'heure de la plateforme recherchée
     * @return la plateforme correspondante, ou null si aucune plateforme n'est trouvée pour la date spécifiée
     */
    public Platform getPlatform(LocalDateTime date){
        return this.history.get(date);
    }

    /**
     * Récupère l'ensemble de l'historique des plateformes.
     *
     * @return un HashMap contenant l'historique des plateformes avec les dates et heures comme clés
     */
    public HashMap<LocalDateTime, Platform> getHistory(){
        return this.history;
    }
}
