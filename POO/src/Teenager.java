import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
/**
 * Représente un adolescent participant dans une plateforme d'échange d'étudiants.
 * Un adolescent est caractérisé par son identifiant, son nom, ses critères de sélection, sa nationalité et sa date de naissance.
 */
public class Teenager implements Serializable {
    private int id;
    private String name;
    private ArrayList<Criterion> requirements;
    private Country nationality;
    private LocalDate birthDate;
    static int increment = 0;

    /**
     * Constructeur de la classe Teenager avec le nom, la nationalité et la date de naissance.
     *
     * @param name        Le nom de l'adolescent.
     * @param nationality La nationalité de l'adolescent.
     * @param birthDate   La date de naissance de l'adolescent.
     */
    public Teenager(String name, Country nationality, LocalDate birthDate) {
        this.id = increment;
        this.name = name;
        this.nationality = nationality;
        this.requirements = new ArrayList<Criterion>();
        this.birthDate = birthDate;
        increment++;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public int getId() {
        return id;
    }

    public LocalDate getBirthDate() {
        return this.birthDate;
    }

    public String getName() {
        return name;
    }

    public int getBirthYear() {
        return birthDate.getYear();
    }

    public Country getNationality() {
        return this.nationality;
    }

    @Override
    public String toString() {
        return "Teenager{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", requirements=" + requirements +
                ", nationality=" + nationality +
                ", birthDate=" + birthDate +
                '}';
    }
    
    public ArrayList<Criterion> getRequirements() {
        return requirements;
    }

    /**
     * Ajoute un critère de sélection à l'adolescent.
     *
     * @param c Le critère à ajouter.
     */
    public void addCriterion(Criterion c) {
        this.requirements.add(c);
    }

    /**
     * Retourne le critère de sélection correspondant au nom donné.
     *
     * @param cName Le nom du critère.
     * @return Le critère correspondant, ou un nouveau critère avec le nom donné s'il n'est pas trouvé.
     */
    public Criterion getCriterion(CriterionName cName) {
        for (Criterion c : this.requirements) {
            if (c.getName() == cName) {
                return c;
            }
        }
        Criterion c = new Criterion(cName, "");
        if(c.getName() != CriterionName.GHOST) this.addCriterion(c);
        return c;
    }

    /**
     * Constructeur de la classe Teenager avec le nom et la nationalité.
     * Note: Cette méthode est dépréciée et il est recommandé d'utiliser le constructeur avec la date de naissance.
     *
     * @param name        Le nom de l'adolescent.
     * @param nationality La nationalité de l'adolescent.
     */
    @Deprecated
    public Teenager(String name, Country nationality) {
        this.id = increment;
        this.name = name;
        this.nationality = nationality;
        this.requirements = new ArrayList<Criterion>();
        increment++;
    }

    /**
     * Supprime les critères de sélection invalides de l'adolescent.
     * Les critères invalides sont supprimés en utilisant la méthode isValid() de la classe Criterion.
     * Les critères invalides sont ceux qui ne satisfont pas les conditions définies par leur nom.
     */
    public void purgeInvalidRequirement() {
        this.requirements.removeIf(c -> {
            try {
                return !c.isValid();
            } catch (InvalidCriterionValue e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * Vérifie si l'adolescent est compatible avec un autre adolescent invité.
     * Les critères de sélection des deux adolescents sont comparés pour vérifier leur compatibilité.
     *
     * @param t L'adolescent invité.
     * @return True si les adolescents sont compatibles, False sinon.
     * @throws InvalidCriterionName si un nom de critère invalide est rencontré lors de la comparaison.
     */
    public boolean compatibleWithGuest(Teenager t) throws InvalidCriterionName {
        this.purgeInvalidRequirement();
        t.purgeInvalidRequirement();
        for (Criterion c : t.getRequirements()) {
            switch (c.getName()) {
                case GUEST_FOOD -> {
                    if (!Criterion.foodCompatible(this.getCriterion(CriterionName.HOST_FOOD), c)) return false;
                }
                case GUEST_ANIMAL_ALLERGY -> {
                    if (c.getValue().equals("yes") && this.getCriterion(CriterionName.HOST_HAS_ANIMAL).getValue().equals("yes"))
                        return false;
                }
            }
        }
        if ((this.getNationality().equals(Country.FRANCE) || t.getNationality().equals(Country.FRANCE)) && (Criterion.commonValues(this.getCriterion(CriterionName.HOBBIES), t.getCriterion(CriterionName.HOBBIES)) == 0)) {
            return false;
        }
        return true;
    }
}
