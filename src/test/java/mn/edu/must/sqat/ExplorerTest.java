package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExplorerTest {

    private enum Event {
        INSERT_COIN,
        EJECT_COIN,
        TURN_CRANK,
        REFILL_2
    }

    @Test
    void exploreAllShortSequencesAndCheckInvariants() {
        Event[] events = Event.values();
        int[] initialGumballs = {0, 1, 3};
        int checked = 0;
        int violations = 0;
        String shortest = null;
        int shortestInitial = -1;
        int shortestDepth = -1;
        String shortestBroken = null;

        for (int depth = 0; depth <= 5; depth++) {
            List<Event[]> sequences = generateSequences(events, depth);
            for (int initial : initialGumballs) {
                for (Event[] sequence : sequences) {
                    GumballMachine machine = new GumballMachine(initial);
                    for (Event event : sequence) {
                        apply(machine, event);
                    }
                    checked++;

                    List<String> broken = brokenInvariants(machine);
                    if (!broken.isEmpty()) {
                        violations++;
                        if (shortest == null) {
                            shortestInitial = initial;
                            shortestDepth = depth;
                            shortest = formatSequence(sequence);
                            shortestBroken = String.join(", ", broken);
                        }
                        System.out.println("Зөрчил: эхний_бохь=" + initial
                                + ", дараалал=" + formatSequence(sequence)
                                + ", инвариант=" + String.join(", ", broken));
                    }
                }
            }
        }

        System.out.println("Шалгасан дараалал нийт: " + checked);
        System.out.println("Зөрчилтэй дараалал: " + violations);
        if (shortest == null) {
            System.out.println("Хамгийн богино сөрөг жишээ: олдоогүй");
        } else {
            System.out.println("Хамгийн богино сөрөг жишээ: эхний_бохь=" + shortestInitial
                    + ", гүн=" + shortestDepth
                    + ", дараалал=" + shortest
                    + ", инвариант=" + shortestBroken);
        }

        assertEquals(0, violations, "Бондолттой model checker инвариантын зөрчил оллоо");
    }

    private static void apply(GumballMachine machine, Event event) {
        switch (event) {
            case INSERT_COIN -> machine.insertCoin();
            case EJECT_COIN -> machine.ejectCoin();
            case TURN_CRANK -> machine.turnCrank();
            case REFILL_2 -> machine.refill(2);
        }
    }

    private static List<String> brokenInvariants(GumballMachine machine) {
        List<String> broken = new ArrayList<>();
        if (machine.getGumballs() < 0) {
            broken.add("I1");
        }
        if ((machine.getState() == GumballMachine.State.SOLD_OUT)
                != (machine.getGumballs() == 0)) {
            broken.add("I2");
        }
        if (machine.hasCoin() != (machine.getState() == GumballMachine.State.READY)) {
            broken.add("I3");
        }
        return broken;
    }

    private static List<Event[]> generateSequences(Event[] events, int depth) {
        List<Event[]> result = new ArrayList<>();
        generateSequences(events, depth, new Event[depth], 0, result);
        return result;
    }

    private static void generateSequences(Event[] events, int depth, Event[] prefix,
                                          int position, List<Event[]> result) {
        if (position == depth) {
            result.add(prefix.clone());
            return;
        }
        for (Event event : events) {
            prefix[position] = event;
            generateSequences(events, depth, prefix, position + 1, result);
        }
    }

    private static String formatSequence(Event[] sequence) {
        if (sequence.length == 0) {
            return "<empty>";
        }
        List<String> names = new ArrayList<>();
        for (Event event : sequence) {
            names.add(event.name());
        }
        return String.join(" -> ", names);
    }
}
