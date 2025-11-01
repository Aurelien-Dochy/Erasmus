/**
 * Représente les noms des critères utilisés pour le matchmaking de l'affectation
 * Chaque nom de critère est associé à un type de données.
 */
public enum CriterionName {

    // B: BOOLEAN, T: TEXT, N: NUM, D: DATE
    GUEST_ANIMAL_ALLERGY('B'), // Allergie aux animaux du participant invité (oui/non)
    HOST_HAS_ANIMAL('B'), // Présence d'un animal chez l'hôte (oui/non)
    GUEST_FOOD('T'), // Préférences alimentaires du participant invité (texte)
    HOST_FOOD('T'), // Préférences alimentaires de l'hôte (texte)
    HOBBIES('T'), // Loisirs du participant (texte)
    GENDER('T'), // Genre du participant (texte)
    PAIR_GENDER('T'), // Genre souhaité du partenaire d'échange (texte)
    HISTORY('T'), // Relation précédente entre les participants (texte)
    GHOST('B'), // Teenager fantôme (pas d'affectation)
    COUNTRY('T'); // Pays d'origine du participant (texte)

    private final char TYPE;

    /**
     * Constructeur de l'énumération CriterionName.
     *
     * @param TYPE le type de données associé au nom du critère
     */
    CriterionName(char TYPE) {
        this.TYPE = TYPE;
    }


    /**
     * Récupère le type de données associé au nom du critère.
     *
     * @return le type de données associé au nom du critère
     */
    public char getTYPE() {
        return this.TYPE;
    }
}