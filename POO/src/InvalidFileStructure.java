/**
 * Exception levée lorsqu'une structure de fichier invalide est détectée.
 */
public class InvalidFileStructure extends Exception {

    /**
     * Constructeur avec un message d'erreur personnalisé.
     *
     * @param message le message d'erreur décrivant la raison de l'exception
     */
    public InvalidFileStructure(String message) {
        super(message);
    }

    /**
     * Constructeur par défaut utilisant un message d'erreur prédéfini.
     * Le message d'erreur indique qu'une structure de fichier invalide a été détectée.
     */
    public InvalidFileStructure() {
        super("Invalid file structure!");
    }
}
