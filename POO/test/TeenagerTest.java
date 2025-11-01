package POO;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

public class TeenagerTest {

    private Teenager t1, t2, t3;
    private Criterion c1, c2, c3, c4, c5, c6, c7;
    
    @BeforeEach
    public void initTest() {
        t1 = new Teenager("Chielézé");
        t2 = new Teenager("Nylo");
        t3 = new Teenager("Veste");

        c1 = new Criterion(CriterionName.GUEST_ANIMAL_ALLERGY, "yes");
        c2 = new Criterion(CriterionName.GUEST_ANIMAL_ALLERGY, "no");
        c3 = new Criterion(CriterionName.HOST_HAS_ANIMAL, "yes");
        c4 = new Criterion(CriterionName.GUEST_FOOD, "vegetarian");
        c5 = new Criterion(CriterionName.GUEST_FOOD, "nonuts,deatheater");
        c6 = new Criterion(CriterionName.GUEST_FOOD, "nonuts");
        c7 = new Criterion(CriterionName.HOST_FOOD, "nonuts,vegetarian");
    }
    
    @Test
    public void testScenar1() {
        assertTrue(c1.isValid());
        assertTrue(c2.isValid());
        assertTrue(c3.isValid());
        assertTrue(c4.isValid());
        assertFalse(c5.isValid());
        assertTrue(c6.isValid());
        assertTrue(c7.isValid());
    }

    @Test
    public void testScenar2() {
        t1.addCriterion(c1);
        t2.addCriterion(c2);
        t3.addCriterion(c3);
        assertFalse(t3.compatibleWithGuest(t1));
        assertTrue(t2.compatibleWithGuest(t3));
    }

    @Test
    public void testScenar3() {
        t1.addCriterion(c4);
        t2.addCriterion(c6);
        assertFalse(t1.compatibleWithGuest(t2));

        assertFalse(t3.compatibleWithGuest(t2));
        t3.addCriterion(c7);
        assertTrue(t3.compatibleWithGuest(t2));
    }
}
