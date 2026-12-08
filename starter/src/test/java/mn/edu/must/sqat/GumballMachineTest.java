package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import static mn.edu.must.sqat.GumballMachine.State.IDLE;
import static mn.edu.must.sqat.GumballMachine.State.READY;
import static mn.edu.must.sqat.GumballMachine.State.SOLD_OUT;
import static org.junit.jupiter.api.Assertions.*;

class GumballMachineTest {

    @Test
    void constructorWithPositiveGumballsStartsInIdle() {
        GumballMachine machine = new GumballMachine(3);
        assertAll(
                () -> assertEquals(IDLE, machine.getState()),
                () -> assertEquals(3, machine.getGumballs()),
                () -> assertFalse(machine.hasCoin()),
                () -> assertEquals(0, machine.getDispensed()));
    }

    @Test
    void constructorWithZeroGumballsStartsSoldOut() {
        GumballMachine machine = new GumballMachine(0);
        assertAll(
                () -> assertEquals(SOLD_OUT, machine.getState()),
                () -> assertEquals(0, machine.getGumballs()),
                () -> assertFalse(machine.hasCoin()));
    }

    @Test
    void idleInsertCoinMovesToReady() {
        GumballMachine machine = new GumballMachine(3);
        assertTrue(machine.insertCoin());
        assertAll(
                () -> assertEquals(READY, machine.getState()),
                () -> assertTrue(machine.hasCoin()),
                () -> assertEquals(3, machine.getGumballs()));
    }

    @Test
    void idleEjectCoinStaysIdle() {
        GumballMachine machine = new GumballMachine(3);
        assertFalse(machine.ejectCoin());
        assertAll(
                () -> assertEquals(IDLE, machine.getState()),
                () -> assertFalse(machine.hasCoin()),
                () -> assertEquals(3, machine.getGumballs()));
    }

    @Test
    void idleTurnCrankStaysIdle() {
        GumballMachine machine = new GumballMachine(3);
        assertFalse(machine.turnCrank());
        assertAll(
                () -> assertEquals(IDLE, machine.getState()),
                () -> assertEquals(3, machine.getGumballs()),
                () -> assertEquals(0, machine.getDispensed()));
    }

    @Test
    void idleRefillStaysIdleAndAddsGumballs() {
        GumballMachine machine = new GumballMachine(3);
        assertTrue(machine.refill(2));
        assertAll(
                () -> assertEquals(IDLE, machine.getState()),
                () -> assertEquals(5, machine.getGumballs()),
                () -> assertFalse(machine.hasCoin()));
    }

    @Test
    void readyInsertCoinStaysReadyAndRejectsExtraCoin() {
        GumballMachine machine = readyMachine(3);
        assertFalse(machine.insertCoin());
        assertAll(
                () -> assertEquals(READY, machine.getState()),
                () -> assertTrue(machine.hasCoin()),
                () -> assertEquals(3, machine.getGumballs()));
    }

    @Test
    void readyEjectCoinMovesToIdle() {
        GumballMachine machine = readyMachine(3);
        assertTrue(machine.ejectCoin());
        assertAll(
                () -> assertEquals(IDLE, machine.getState()),
                () -> assertFalse(machine.hasCoin()),
                () -> assertEquals(3, machine.getGumballs()));
    }

    @Test
    void readyTurnCrankWithMoreThanOneGumballMovesToIdle() {
        GumballMachine machine = readyMachine(3);
        assertTrue(machine.turnCrank());
        assertAll(
                () -> assertEquals(IDLE, machine.getState()),
                () -> assertFalse(machine.hasCoin()),
                () -> assertEquals(2, machine.getGumballs()),
                () -> assertEquals(1, machine.getDispensed()));
    }

    @Test
    void readyTurnCrankWithLastGumballMovesToSoldOut() {
        GumballMachine machine = readyMachine(1);
        assertTrue(machine.turnCrank());
        assertAll(
                () -> assertEquals(SOLD_OUT, machine.getState()),
                () -> assertEquals(0, machine.getGumballs()),
                () -> assertEquals(1, machine.getDispensed()));
    }

    @Test
    void counterexampleLastGumballClearsCoin() {
        GumballMachine machine = new GumballMachine(1);
        assertTrue(machine.insertCoin());
        assertTrue(machine.turnCrank());

        assertAll(
                () -> assertEquals(SOLD_OUT, machine.getState()),
                () -> assertEquals(0, machine.getGumballs()),
                () -> assertFalse(machine.hasCoin()));
    }

    @Test
    void readyRefillStaysReadyAndAddsGumballs() {
        GumballMachine machine = readyMachine(3);
        assertTrue(machine.refill(2));
        assertAll(
                () -> assertEquals(READY, machine.getState()),
                () -> assertTrue(machine.hasCoin()),
                () -> assertEquals(5, machine.getGumballs()));
    }

    @Test
    void soldOutInsertCoinStaysSoldOut() {
        GumballMachine machine = new GumballMachine(0);
        assertFalse(machine.insertCoin());
        assertAll(
                () -> assertEquals(SOLD_OUT, machine.getState()),
                () -> assertFalse(machine.hasCoin()),
                () -> assertEquals(0, machine.getGumballs()));
    }

    @Test
    void soldOutEjectCoinStaysSoldOut() {
        GumballMachine machine = new GumballMachine(0);
        assertFalse(machine.ejectCoin());
        assertAll(
                () -> assertEquals(SOLD_OUT, machine.getState()),
                () -> assertFalse(machine.hasCoin()),
                () -> assertEquals(0, machine.getGumballs()));
    }

    @Test
    void soldOutTurnCrankStaysSoldOut() {
        GumballMachine machine = new GumballMachine(0);
        assertFalse(machine.turnCrank());
        assertAll(
                () -> assertEquals(SOLD_OUT, machine.getState()),
                () -> assertEquals(0, machine.getGumballs()),
                () -> assertEquals(0, machine.getDispensed()));
    }

    @Test
    void soldOutRefillMovesToIdle() {
        GumballMachine machine = new GumballMachine(0);
        assertTrue(machine.refill(2));
        assertAll(
                () -> assertEquals(IDLE, machine.getState()),
                () -> assertFalse(machine.hasCoin()),
                () -> assertEquals(2, machine.getGumballs()));
    }

    @Test
    void nonPositiveRefillIsIgnoredInEveryState() {
        GumballMachine idle = new GumballMachine(3);
        GumballMachine ready = readyMachine(3);
        GumballMachine soldOut = new GumballMachine(0);

        assertAll(
                () -> assertFalse(idle.refill(0)),
                () -> assertFalse(ready.refill(-1)),
                () -> assertFalse(soldOut.refill(0)),
                () -> assertEquals(IDLE, idle.getState()),
                () -> assertEquals(READY, ready.getState()),
                () -> assertEquals(SOLD_OUT, soldOut.getState()),
                () -> assertEquals(3, idle.getGumballs()),
                () -> assertEquals(3, ready.getGumballs()),
                () -> assertEquals(0, soldOut.getGumballs()));
    }

    private GumballMachine readyMachine(int gumballs) {
        GumballMachine machine = new GumballMachine(gumballs);
        assertTrue(machine.insertCoin());
        return machine;
    }
}
