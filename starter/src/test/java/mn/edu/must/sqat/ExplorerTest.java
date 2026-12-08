package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static mn.edu.must.sqat.GumballMachine.State.READY;
import static mn.edu.must.sqat.GumballMachine.State.SOLD_OUT;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ExplorerTest {

    private enum Event { INSERT_COIN, EJECT_COIN, TURN_CRANK, REFILL_2 }

    private static final Event[] EVENTS = Event.values();
    private int checked;
    private int violations;
    private String shortestCounterexample;

    @Test
    void allEventSequencesThroughDepthFivePreserveInvariants() {
        for (int depth = 0; depth <= 5; depth++) {
            for (int initial : new int[]{0, 1, 3}) {
                explore(initial, new Event[depth], 0);
            }
        }

        System.out.println("Checked sequences: " + checked);
        System.out.println("Violating sequences: " + violations);
        System.out.println("Shortest counterexample: "
                + (shortestCounterexample == null ? "none" : shortestCounterexample));

        assertEquals(0, violations,
                "Invariant violations found; shortest: " + shortestCounterexample);
    }

    private void explore(int initial, Event[] sequence, int index) {
        if (index < sequence.length) {
            for (Event event : EVENTS) {
                sequence[index] = event;
                explore(initial, sequence, index + 1);
            }
            return;
        }

        GumballMachine machine = new GumballMachine(initial);
        for (Event event : sequence) apply(machine, event);
        checked++;

        List<String> broken = brokenInvariants(machine);
        if (!broken.isEmpty()) {
            violations++;
            if (shortestCounterexample == null) {
                shortestCounterexample = "initialGumballs=" + initial
                        + ", events=" + List.of(sequence)
                        + ", violated=" + String.join(", ", broken);
            }
        }
    }

    private void apply(GumballMachine machine, Event event) {
        switch (event) {
            case INSERT_COIN -> machine.insertCoin();
            case EJECT_COIN -> machine.ejectCoin();
            case TURN_CRANK -> machine.turnCrank();
            case REFILL_2 -> machine.refill(2);
        }
    }

    private List<String> brokenInvariants(GumballMachine machine) {
        List<String> broken = new ArrayList<>();
        if (machine.getGumballs() < 0) broken.add("I1: gumballs >= 0");
        if ((machine.getState() == SOLD_OUT) != (machine.getGumballs() == 0)) {
            broken.add("I2: SOLD_OUT <=> gumballs == 0");
        }
        if (machine.hasCoin() != (machine.getState() == READY)) {
            broken.add("I3: hasCoin <=> state == READY");
        }
        return broken;
    }
}
