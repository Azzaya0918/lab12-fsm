package mn.edu.must.sqat;

import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Мини bounded model checker: гүн 0..5, эхний бохь {0,1,3}, 4 event. */
class ExplorerTest {

    enum Ev { INSERT, EJECT, CRANK, REFILL }

    static void apply(GumballMachine m, Ev e) {
        switch (e) {
            case INSERT -> m.insertCoin();
            case EJECT  -> m.ejectCoin();
            case CRANK  -> m.turnCrank();
            case REFILL -> m.refill(2);
        }
    }

    /** Зөрчигдсөн инвариантын нэр, эсвэл null. */
    static String check(GumballMachine m) {
        if (!(m.getGumballs() >= 0)) return "I1";
        if ((m.getState() == State.SOLD_OUT) != (m.getGumballs() == 0)) return "I2";
        if (m.hasCoin() != (m.getState() == State.READY)) return "I3";
        return null;
    }

    @Test
    void invariantsHoldForAllSequencesUpToDepth5() {
        Ev[] evs = Ev.values();
        int[] starts = {0, 1, 3};
        int total = 0, bad = 0;
        String shortest = null;

        for (int depth = 0; depth <= 5; depth++) {          // гүнийг өсгөж хайна
            int combos = (int) Math.pow(evs.length, depth);
            for (int init : starts) {
                for (int code = 0; code < combos; code++) {
                    GumballMachine m = new GumballMachine(init);
                    StringBuilder seq = new StringBuilder();
                    int c = code;
                    for (int i = 0; i < depth; i++) {
                        Ev e = evs[c % evs.length];
                        c /= evs.length;
                        apply(m, e);
                        seq.append(i == 0 ? "" : ", ").append(e);
                    }
                    total++;
                    String v = check(m);
                    if (v != null) {
                        bad++;
                        if (shortest == null) {
                            shortest = "эхний бохь=" + init + ", дараалал=[" + seq + "], зөрчигдсөн=" + v
                                    + " (state=" + m.getState() + ", hasCoin=" + m.hasCoin()
                                    + ", gumballs=" + m.getGumballs() + ")";
                        }
                    }
                }
            }
            System.out.println("гүн " + depth + " хүртэл: шалгасан=" + total + ", зөрчилтэй=" + bad);
        }
        System.out.println("Шалгасан дарааллын нийт тоо: " + total);
        System.out.println("Зөрчилтэй дарааллын тоо: " + bad);
        System.out.println("Хамгийн богино сөрөг жишээ: " + (shortest == null ? "олдсонгүй" : shortest));
        assertEquals(0, bad, "Инвариант зөрчигдлөө. Хамгийн богино сөрөг жишээ: " + shortest);
    }
}
