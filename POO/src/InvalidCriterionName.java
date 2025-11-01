/**
 * Exception levée lorsqu'un nom de critère invalide est utilisé.
 */
public class InvalidCriterionName extends Exception {

    /**
     * Constructeur avec un message d'erreur personnalisé.
     *
     * @param message le message d'erreur décrivant la raison de l'exception
     */
    public InvalidCriterionName(String message) {
        super(message);
    }

    /**
     * Constructeur par défaut utilisant un message d'erreur prédéfini.
     * Le message d'erreur indique qu'un nom de critère invalide a été utilisé.
     */
    public InvalidCriterionName() {
        super("Invalid criterion name!");
    }
}