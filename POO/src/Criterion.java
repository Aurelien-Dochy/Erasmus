import java.io.Serializable;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

/**
 * Représente un critère de matchmaking pouf l'affectation.
 * Chaque critère est défini par un nom et une valeur.
 */
public class Criterion implements Serializable {

    private CriterionName name;
    private String value;

    /**
     * Définit la valeur du critère.
     *
     * @param value la valeur du critère
     */
    public void setValue(String value) {
        this.value = value;
    }

    /**
     * Récupère le nom du critère.
     *
     * @return le nom du critère
     */
    public CriterionName getName() {
        return this.name;
    }

    /**
     * Récupère la valeur du critère.
     *
     * @return la valeur du critère
     */
    public String getValue() {
        return this.value;
    }

    /**
     * Constructeur de la classe Criterion.
     *
     * @param name  le nom du critère
     * @param value la valeur du critère
     */
    public Criterion(CriterionName name, String value){
        this.name = name;
        this.value = value;
    }

    /**
     * Retourne une représentation sous forme de chaîne de caractères du critère.
     *
     * @return la représentation sous forme de chaîne de caractères du critère
     */
    @Override
    public String toString() {
        return "Criterion{" +
                "name=" + name +
                ", value='" + value + '\'' +
                '}';
    }

    /**
     * Vérifie si le critère est valide.
     *
     * @return true si le critère est valide, sinon lance une exception InvalidCriterionValue
     * @throws InvalidCriterionValue si la valeur du critère est invalide
     */
    public boolean isValid() throws InvalidCriterionValue {
        if (this.name.getTYPE() == 'B') {
            if (this.value.equals("yes") || this.value.equals("no")) {
                return true;
            } else {
                throw new InvalidCriterionValue("Invalid criterion value: supposed to be 'yes' or 'no' but is: " + this.value);
            }
        }

        switch (this.name) {
            case GENDER -> {
                if (!(this.value.equals("male") || this.value.equals("female") || this.value.equals("other"))) {
                    throw new InvalidCriterionValue("Invalid criterion value: supposed to be 'male', 'female' or 'other' but is: " + this.value);
                }
            }
            case PAIR_GENDER -> {
                if (!(this.value.equals("male") || this.value.equals("female") || this.value.equals("other") || this.value.equals(""))) {
                    throw new InvalidCriterionValue("Invalid criterion value: supposed to be 'male', 'female', 'other' or empty but is: " + this.value);
                }
            }
            case HISTORY -> {
                if (!(this.value.equals("same") || this.value.equals("other") || this.value.equals(""))) {
                    throw new InvalidCriterionValue("Invalid criterion value: supposed to be 'same', 'other' or empty but is: " + this.value);
                }
            }
            case HOST_FOOD, GUEST_FOOD -> {
                if (!(this.value.equals("nonuts") || this.value.equals("vegetarian") || this.value.equals("nonuts,vegetarian") || this.value.equals("vegetarian,nonuts"))) {
                    throw new InvalidCriterionValue("Invalid criterion value: supposed to be 'nonuts', 'vegetarian', 'nonuts,vegetarian' or 'vegetarian,nonuts' but is: " + this.value);
                }
            }
        }

        return true;
    }

    /**
     * Vérifie si les critères de nourriture de l'hôte et de l'invité sont compatibles.
     *
     * @param hostFood  le critère de nourriture de l'hôte
     * @param guestFood le critère de nourriture de l'invité
     * @return true si les critères de nourriture sont compatibles, sinon lance une exception InvalidCriterionName
     * @throws InvalidCriterionName si les noms des critères de nourriture sont invalides
     */
    public static boolean foodCompatible(Criterion hostFood, Criterion guestFood) throws InvalidCriterionName {
        if (!hostFood.getName().equals(CriterionName.HOST_FOOD) || !guestFood.getName().equals(CriterionName.GUEST_FOOD)) {
            throw new InvalidCriterionName("Invalid criterion name: supposed to be 'HOST_FOOD' or 'GUEST_FOOD' but is: " + hostFood.getName() + " and " + guestFood.getName());
        }

        List<String> hostFoodList = parseList(hostFood.value);
        List<String> guestFoodList = parseList(guestFood.value);
        return (guestFoodList.isEmpty() || new HashSet<>(hostFoodList).containsAll(guestFoodList));
    }

    /**
     * Analyse une chaîne de caractères et retourne une liste de valeurs séparées par des virgules.
     *
     * @param s la chaîne de caractères à analyser
     * @return une liste de valeurs séparées par des virgules
     */
    public static List<String> parseList(String s) {
        return Arrays.asList(s.split(","));
    }

    /**
     * Vérifie si une liste est vide.
     *
     * @param l la liste à vérifier
     * @return true si la liste est vide, sinon false
     */
    private static boolean isEmpty(List<String> l) {
        return (l.size() == 1 && l.get(0).equals(""));
    }

    /**
     * Calcule le nombre de valeurs communes entre deux critères.
     *
     * @param hostCriterion  le critère de l'hôte
     * @param guestCriterion le critère de l'invité
     * @return le nombre de valeurs communes entre les deux critères
     * @throws InvalidCriterionName si les noms des critères sont invalides
     */
    public static int commonValues(Criterion hostCriterion, Criterion guestCriterion) throws InvalidCriterionName {
        List<String> hostHobbiesList = parseList(hostCriterion.value);
        List<String> guestHobbiesList = parseList(guestCriterion.value);

        if (isEmpty(hostHobbiesList) || isEmpty(guestHobbiesList)) {
            return 0;
        }

        return (int) hostHobbiesList.stream().filter(guestHobbiesList::contains).count();
    }
}
