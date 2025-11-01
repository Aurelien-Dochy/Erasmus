import java.io.Serializable;

/**
 * Représente un couple de personnes.
 * La classe Couple implémente l'interface Serializable pour permettre la sérialisation des objets.
 */
public class Couple implements Serializable {

    private final Teenager host;
    private final Teenager guest;

    /**
     * Constructeur de la classe Couple.
     *
     * @param host  l'hôte du couple
     * @param guest l'invité du couple
     */
    public Couple(Teenager host, Teenager guest) {
        this.host = host;
        this.guest = guest;
    }

    /**
     * Retourne l'hôte du couple.
     *
     * @return l'objet Teenager représentant l'hôte du couple
     */
    public Teenager getHost() {
        return this.host;
    }

    /**
     * Retourne l'invité du couple.
     *
     * @return l'objet Teenager représentant l'invité du couple
     */
    public Teenager getGuest() {
        return this.guest;
    }

    /**
     * Retourne une représentation sous forme de chaîne de caractères du couple.
     *
     * @return une chaîne de caractères représentant le couple sous la forme "hôte - invité"
     */
    @Override
    public String toString() {
        return this.host.getName() + " - " + this.guest.getName();
    }

    /*public boolean sameAs(Couple<T, S> other){
        return this.host.equals(other.getPremier()) && this.guest.equals(other.getGuest());
    }*/

    /*public static <T, S> boolean sameCouples(Couple<T, S> c1, Couple<T, S> c2){

    }*/

}
