/**
 * Exception levée lorsqu'une valeur de critère invalide est utilisée.
 */
public class InvalidCriterionValue extends Exception {

    /**
     * Constructeur avec un message d'erreur personnalisé.
     *
     * @param message le message d'erreur décrivant la raison de l'exception
     */
    public InvalidCriterionValue(String message) {
        super(message);
    }

    /**
     * Constructeur par défaut utilisant un message d'erreur prédéfini.
     * Le message d'erreur indique qu'une valeur de critère invalide a été utilisée.
     */
    public InvalidCriterionValue() {
        super("Invalid criterion value");
    }
}