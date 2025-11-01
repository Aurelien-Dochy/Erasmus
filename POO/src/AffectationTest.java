import java.util.List;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import fr.ulille.but.sae2_02.graphes.Arete;
import fr.ulille.but.sae2_02.graphes.GrapheNonOrienteValue;

import java.time.LocalDate;

public class AffectationTest {
    private Teenager t1, t2, t3, t4, t5, t6, t7;
    private Criterion c1, c2, c3, c4, h1, h2, h3, h4, h5;

    @BeforeEach
    public void initialization() {
        t1 = new Teenager("Paella", Country.SPAIN, LocalDate.parse("1945-05-08"));
        t2 = new Teenager("Baguette", Country.FRANCE, LocalDate.parse("2002-08-25"));
        t3 = new Teenager("Spaghetti", Country.ITALY, LocalDate.parse("2001-06-30"));
        t4 = new Teenager("Fromage", Country.FRANCE, LocalDate.parse("2000-12-31"));
        t5 = new Teenager("Sangria", Country.SPAIN, LocalDate.parse("1999-04-01"));
        t6 = new Teenager("Champagne", Country.FRANCE, LocalDate.parse("1999-04-01"));
        t7 = new Teenager("Pescado", Country.SPAIN, LocalDate.parse("1999-04-01"));

        c1 = new Criterion(CriterionName.HOST_HAS_ANIMAL, "yes");
        c2 = new Criterion(CriterionName.GUEST_ANIMAL_ALLERGY, "yes");
        c3 = new Criterion(CriterionName.HOST_HAS_ANIMAL, "no");
        c4 = new Criterion(CriterionName.GUEST_ANIMAL_ALLERGY, "no");

        h1 = new Criterion(CriterionName.HOBBIES, "culture,science");
        h2 = new Criterion(CriterionName.HOBBIES, "culture,science,technology");
        h3 = new Criterion(CriterionName.HOBBIES, "technology");
        h4 = new Criterion(CriterionName.HOBBIES, "science");
        h5 = new Criterion(CriterionName.HOBBIES, "culture");
    }

    // Le test demandé dans la sae est la fonction scenarSAE
    @Test
    public void scenar1() throws InvalidCriterionName {
        t1.addCriterion(c1);
        t3.addCriterion(c4);
        assertEquals(69.0, AffectationUtil.weight(t1, t3));
        t1.addCriterion(h3);
        assertEquals(69.0, AffectationUtil.weight(t1, t3));
        t3.addCriterion(h3);
        assertEquals(68.0, AffectationUtil.weight(t1, t3));
    }

    @Test
    public void scenar2() throws InvalidCriterionName {
        t1.addCriterion(c1);
        t2.addCriterion(c2);
        assertEquals(75.0, AffectationUtil.weight(t1, t2), 0.001);
    }

    @Test
    public void scenar3() throws InvalidCriterionName {
        t1.addCriterion(h1);
        t2.addCriterion(h2);
        t3.addCriterion(h2);
        assertEquals(73.0, AffectationUtil.weight(t1, t2));
        assertEquals(16.0, AffectationUtil.weight(t2, t3));
    }

    @Test
    public void scenar4() throws InvalidCriterionName {
        t1.addCriterion(c3);
        t1.addCriterion(h4);
        t2.addCriterion(c2);
        t2.addCriterion(h5);
        t3.addCriterion(c2);
        t3.addCriterion(h4);
        assertEquals(70.0, AffectationUtil.weight(t1, t2));
        assertEquals(68.0, AffectationUtil.weight(t1, t3));
    }

    @Test
    public void scenarSAE() {
        ArrayList<Teenager> fr = new ArrayList<Teenager>();
        ArrayList<Teenager> es = new ArrayList<Teenager>();
        fr.add(t2);
        fr.add(t4);
        fr.add(t6);
        es.add(t1);
        es.add(t5);
        es.add(t7);
        try {
            GrapheNonOrienteValue<Teenager> graphe = AffectationUtil.newGraph(fr, es);

            List<Arete<Teenager>> calcul = AffectationUtil.resultatCalcul(graphe, fr, es);
            for (int i = 0; i < calcul.size(); i++) {
                Teenager tt1 = fr.get(calcul.size() - 1 - i);
                Teenager tt2 = es.get(calcul.size() - 1 - i);
                for (Arete<Teenager> a : calcul) {
                    if (a.getExtremite1().getName().equals(tt1.getName())
                            && a.getExtremite2().getName().equals(tt2.getName())) {
                        assertEquals(a.getPoids(), AffectationUtil.weight(tt1, tt2));
                    }
                }
            }
        } catch (InvalidCriterionName e) {
            System.out.println(e.getCause());
        }
    }
}