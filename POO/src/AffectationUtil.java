import java.util.ArrayList;
import java.util.List;

import fr.ulille.but.sae2_02.graphes.Arete;
import fr.ulille.but.sae2_02.graphes.CalculAffectation;
import fr.ulille.but.sae2_02.graphes.GrapheNonOrienteValue;

/**
 * Classe utilitaire pour les opérations d'affectation.
 */
public class AffectationUtil {
    public static int impGender = 1;
    public static int impHobbies = 1;
    public static int impAge = 1;
    public static int impAnimal = 1; // coeff
    public static int impFood = 1; // coeff
    public static int history = 10;

    /**
     * Calcule le poids de l’arête entre host et visitor dans le graphe modèle.
     * Doit faire appel à la méthode compatibleWithGuest(Teenager) de Teenager.
     * Peut avoir d’autres paramètres si nécessaire.
     *
     * @param host    l'hôte
     * @param visitor le visiteur
     * @return le poids de l'arête
     * @throws InvalidCriterionName si le nom du critère est invalide
     */
    public static double weight(Teenager host, Teenager visitor) throws InvalidCriterionName {
        int weight = 10;
        if(host.getCriterion(CriterionName.GHOST).getValue().equals("yes") || visitor.getCriterion(CriterionName.GHOST).getValue().equals("yes")){
            return 999999999;
        }
        int commonHobbies = Criterion.commonValues(host.getCriterion(CriterionName.HOBBIES), visitor.getCriterion(CriterionName.HOBBIES));
        double ageDiff = Math.abs(host.getBirthYear() - visitor.getBirthYear());
        weight = (weight - impHobbies * commonHobbies);
        if(ageDiff <= 1.5){
            weight = weight - impAge;
        }
        if(commonHobbies == 0 && (host.getNationality().equals(Country.FRANCE) || visitor.getNationality().equals(Country.FRANCE))){
            weight = weight + 5;
        }
        if (host.getCriterion(CriterionName.GENDER).getValue().equals(visitor.getCriterion(CriterionName.PAIR_GENDER).getValue())) {
            weight -= impGender;
        }
        if (host.getCriterion(CriterionName.PAIR_GENDER).getValue().equals(visitor.getCriterion(CriterionName.GENDER).getValue())) {
            weight -= impGender;
        }
        if (host.getCriterion(CriterionName.HOST_HAS_ANIMAL).getValue().equals(visitor.getCriterion(CriterionName.GUEST_ANIMAL_ALLERGY).getValue())) {
            weight += 5 * impAnimal;
        }
        if (Criterion.commonValues(host.getCriterion(CriterionName.HOST_FOOD), visitor.getCriterion(CriterionName.GUEST_FOOD)) == 0) {
            weight += 5 * impFood;
        } else {
            weight -= impFood * Criterion.commonValues(host.getCriterion(CriterionName.HOST_FOOD), visitor.getCriterion(CriterionName.GUEST_FOOD));
        }
        return weight;
    }

    /**
     * Calcule le poids de l'arête entre l'hôte et le visiteur dans le graphe modèle,
     * en prenant en compte un ancien couple.
     * Doit faire appel à la méthode compatibleWithGuest(Teenager) de Teenager.
     * Peut avoir d'autres paramètres si nécessaire.
     *
     * @param host    l'hôte
     * @param visitor le visiteur
     * @param old     l'ancien couple
     * @return le poids de l'arête
     * @throws InvalidCriterionName si le nom du critère est invalide
     */
    public static double weight(Teenager host, Teenager visitor, Couple old) throws InvalidCriterionName {
        double weight = weight(host, visitor);
        if (old.getHost().getCriterion(CriterionName.HISTORY).getValue().equals("other")
                || old.getGuest().getCriterion(CriterionName.HISTORY).getValue().equals("other")) {
            weight += history;
        }
        if (old.getHost().getCriterion(CriterionName.HISTORY).getValue().equals("same")
                && old.getGuest().getCriterion(CriterionName.HISTORY).getValue().equals("same")) {
            weight -= history;
        }
        return weight;
    }

    /**
     * Crée un nouveau graphe non orienté avec les listes de Teenagers données.
     *
     * @param list1 la première liste de Teenagers
     * @param list2 la deuxième liste de Teenagers
     * @return le graphe non orienté créé
     * @throws InvalidCriterionName si le nom du critère est invalide
     */
    public static GrapheNonOrienteValue<Teenager> newGraph(ArrayList<Teenager> list1, ArrayList<Teenager> list2)
            throws InvalidCriterionName {
        GrapheNonOrienteValue<Teenager> rendu = new GrapheNonOrienteValue<Teenager>();
        ArrayList<Teenager> students = new ArrayList<Teenager>(list1);
        students.addAll(list2);
        for (Teenager student : students) {
            rendu.ajouterSommet(student);
        }
        for (Teenager teenager : list1) {
            for (Teenager value : list2) {
                rendu.ajouterArete(teenager, value, weight(teenager, value));
            }
        }
        return rendu;
    }

    /**
     * Crée un nouveau graphe non orienté avec les listes de Teenagers données,
     * en tenant compte de l'historique des couples sur la plateforme.
     *
     * @param list1 la première liste de Teenagers
     * @param list2 la deuxième liste de Teenagers
     * @param p     la plateforme
     * @return le graphe non orienté créé
     * @throws InvalidCriterionName si le nom du critère est invalide
     */
    public static GrapheNonOrienteValue<Teenager> newGraphHistory(ArrayList<Teenager> list1, ArrayList<Teenager> list2,
            Platform p)
            throws InvalidCriterionName {
        List<Couple> list3 = p.getCouples();
        GrapheNonOrienteValue<Teenager> rendu = new GrapheNonOrienteValue<Teenager>();
        ArrayList<Teenager> students = new ArrayList<Teenager>(list1);
        students.addAll(list2);
        for (Teenager student : students) {
            rendu.ajouterSommet(student);
        }
        for (Teenager teenager : list1) {
            for (Teenager value : list2) {
                for (Couple c : list3) {
                    if (c.getHost() == teenager && c.getGuest() == value) {
                        rendu.ajouterArete(teenager, value, weight(teenager, value, c));
                    }
                }
            }
        }
        return rendu;
    }

    /**
     * Calcule l'affectation à partir du graphe non orienté et des listes de Teenagers.
     *
     * @param a le graphe non orienté
     * @param b la première liste de Teenagers
     * @param c la deuxième liste de Teenagers
     * @return la liste des arêtes résultant du calcul d'affectation
     */
    public static List<Arete<Teenager>> resultatCalcul(GrapheNonOrienteValue<Teenager> a, ArrayList<Teenager> b,
            ArrayList<Teenager> c) {
        CalculAffectation<Teenager> d = new CalculAffectation<Teenager>(a, b, c);
        return d.calculerAffectation();
    }
}