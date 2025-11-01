import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import fr.ulille.but.sae2_02.graphes.Arete;
import fr.ulille.but.sae2_02.graphes.GrapheNonOrienteValue;

import org.junit.jupiter.api.BeforeEach;

public class AffectationTestV2 {
    private Teenager t1, t2, t3, t4, t5, t6, t7, t8;
    private Criterion c1, c2, c3, c4, c5, c6, c7, c8, c9, c10;
    private ArrayList<Teenager> es = new ArrayList<Teenager>();
    private ArrayList<Teenager> fr = new ArrayList<Teenager>();
    private ArrayList<Couple> couples = new ArrayList<Couple>();

    @BeforeEach
    public void initialization() {
        c1 = new Criterion(CriterionName.HISTORY, "same");
        c2 = new Criterion(CriterionName.HISTORY, "other");
        c3 = new Criterion(CriterionName.HISTORY, "");

        c4 = new Criterion(CriterionName.HOBBIES, "sports");
        c5 = new Criterion(CriterionName.HOBBIES, "culture");
        c6 = new Criterion(CriterionName.HOBBIES, "reading");
        c7 = new Criterion(CriterionName.HOBBIES, "sports,culture");
        c8 = new Criterion(CriterionName.HOBBIES, "sports,reading");
        c9 = new Criterion(CriterionName.HOBBIES, "culture,reading");
        c10 = new Criterion(CriterionName.HOBBIES, "sports,culture,reading");

        t1 = new Teenager("Manuel", Country.SPAIN, LocalDate.parse("1999-12-01"));
        t2 = new Teenager("Maria", Country.SPAIN, LocalDate.parse("2000-06-08"));
        t3 = new Teenager("Antonio", Country.SPAIN, LocalDate.parse("1999-05-14"));
        t4 = new Teenager("Pablo", Country.SPAIN, LocalDate.parse("1998-04-17"));
        t5 = new Teenager("Cyril", Country.FRANCE, LocalDate.parse("2002-04-11"));
        t6 = new Teenager("Jean-Luc", Country.FRANCE, LocalDate.parse("2000-03-28"));
        t7 = new Teenager("Jean-Marie", Country.FRANCE, LocalDate.parse("1998-10-04"));
        t8 = new Teenager("Marine", Country.FRANCE, LocalDate.parse("2001-06-30"));

        t1.addCriterion(c3);
        t2.addCriterion(c3);
        t3.addCriterion(c1);
        t4.addCriterion(c2);
        t5.addCriterion(c3);
        t6.addCriterion(c1);
        t7.addCriterion(c1);
        t8.addCriterion(c2);

        ArrayList<Teenager> es = new ArrayList<Teenager>();
        ArrayList<Teenager> fr = new ArrayList<Teenager>();
        es.add(t1);
        es.add(t2);
        es.add(t3);
        es.add(t4);
        fr.add(t5);
        fr.add(t6);
        fr.add(t7);
        fr.add(t8);
    }

    @Test
    public void exempleMinimal() {
        try {
            GrapheNonOrienteValue<Teenager> graphe = AffectationUtil.newGraph(fr, es);

            List<Arete<Teenager>> calcul = AffectationUtil.resultatCalcul(graphe, fr, es);
            History h = new History();
            Platform p = new Platform();
            p.addStudents(fr);
            p.addStudents(es);
            p.addCountry(Country.FRANCE);
            p.addCountry(Country.SPAIN);
            p.proceedAffectation();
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
            LocalDateTime time = h.addPlatform(p);
            assertEquals(p, h.getPlatform(time));
        } catch (InvalidCriterionName e) {
            System.out.println(e.getCause());
        }
    }

    @Test
    public void exemple2() {
        t1.addCriterion(c4);
        t2.addCriterion(c7);
        t3.addCriterion(c5);
        t4.addCriterion(c8);
        t5.addCriterion(c6);
        t6.addCriterion(c9);
        t7.addCriterion(c10);
        couples.add(new Couple(t1, t2));
        couples.add(new Couple(t3, t4));
        couples.add(new Couple(t5, t6));
        couples.add(new Couple(t7, t8));
        try {
            History h = new History();
            Platform p = new Platform();
            p.addStudents(fr);
            p.addStudents(es);
            p.addCountry(Country.FRANCE);
            p.addCountry(Country.SPAIN);
            p.proceedAffectation();
            LocalDateTime time = h.addPlatform(p);
            assertEquals(p, h.getPlatform(time));

            GrapheNonOrienteValue<Teenager> graphe = AffectationUtil.newGraphHistory(fr, es, h.getPlatform(time));

            List<Arete<Teenager>> calcul = AffectationUtil.resultatCalcul(graphe, fr, es);
            for (int i = 0; i < calcul.size(); i++) {
                Teenager tt1 = fr.get(calcul.size() - 1 - i);
                Teenager tt2 = es.get(calcul.size() - 1 - i);
                for (Arete<Teenager> a : calcul) {
                    if (a.getExtremite1().getName().equals(tt1.getName())
                            && a.getExtremite2().getName().equals(tt2.getName())) {
                        for (Couple c : couples) {
                            if (c.getHost() == a.getExtremite1() && c.getGuest() == a.getExtremite2()) {
                                assertEquals(a.getPoids(), AffectationUtil.weight(tt1, tt2, c));
                            }
                        }
                    }
                }
            }
        } catch (InvalidCriterionName e) {
            System.out.println(e.getCause());
        }
    }
}