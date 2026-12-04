package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GumballMachineTest {

    @Test
    void initialPositiveGumballsStartsIdle() {
        GumballMachine machine = new GumballMachine(3);
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertEquals(3, machine.getGumballs());
        assertFalse(machine.hasCoin());
    }

    @Test
    void initialZeroGumballsStartsSoldOut() {
        GumballMachine machine = new GumballMachine(0);
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
        assertFalse(machine.hasCoin());
    }

    @Test
    void idleInsertCoinMovesToReady() {
        GumballMachine machine = new GumballMachine(3);
        assertTrue(machine.insertCoin());
        assertEquals(GumballMachine.State.READY, machine.getState());
        assertTrue(machine.hasCoin());
    }

    @Test
    void idleEjectCoinIsRejected() {
        GumballMachine machine = new GumballMachine(3);
        assertFalse(machine.ejectCoin());
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
    }

    @Test
    void idleTurnCrankIsRejected() {
        GumballMachine machine = new GumballMachine(3);
        assertFalse(machine.turnCrank());
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertEquals(3, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void idleRefillPositiveAddsGumballsAndStaysIdle() {
        GumballMachine machine = new GumballMachine(3);
        assertTrue(machine.refill(2));
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertEquals(5, machine.getGumballs());
    }

    @Test
    void readyInsertCoinRejectsExtraCoin() {
        GumballMachine machine = new GumballMachine(3);
        machine.insertCoin();
        assertFalse(machine.insertCoin());
        assertEquals(GumballMachine.State.READY, machine.getState());
        assertTrue(machine.hasCoin());
    }

    @Test
    void readyEjectCoinMovesToIdle() {
        GumballMachine machine = new GumballMachine(3);
        machine.insertCoin();
        assertTrue(machine.ejectCoin());
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
    }

    @Test
    void readyTurnCrankWithGumballsRemainingMovesToIdle() {
        GumballMachine machine = new GumballMachine(3);
        machine.insertCoin();
        assertTrue(machine.turnCrank());
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(2, machine.getGumballs());
        assertEquals(1, machine.getDispensed());
    }

    @Test
    void readyTurnCrankWithLastGumballMovesToSoldOut() {
        GumballMachine machine = new GumballMachine(1);
        machine.insertCoin();
        assertTrue(machine.turnCrank());
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(0, machine.getGumballs());
        assertEquals(1, machine.getDispensed());
    }

    @Test
    void soldOutAfterLastCrankClearsInsertedCoin() {
        GumballMachine machine = new GumballMachine(1);
        machine.insertCoin();
        machine.turnCrank();
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertFalse(machine.hasCoin());
    }

    @Test
    void readyRefillPositiveAddsGumballsAndStaysReady() {
        GumballMachine machine = new GumballMachine(1);
        machine.insertCoin();
        assertTrue(machine.refill(2));
        assertEquals(GumballMachine.State.READY, machine.getState());
        assertTrue(machine.hasCoin());
        assertEquals(3, machine.getGumballs());
    }

    @Test
    void soldOutInsertCoinRejectsCoin() {
        GumballMachine machine = new GumballMachine(0);
        assertFalse(machine.insertCoin());
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(0, machine.getGumballs());
    }

    @Test
    void soldOutEjectCoinIsRejected() {
        GumballMachine machine = new GumballMachine(0);
        assertFalse(machine.ejectCoin());
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertFalse(machine.hasCoin());
    }

    @Test
    void soldOutTurnCrankIsRejected() {
        GumballMachine machine = new GumballMachine(0);
        assertFalse(machine.turnCrank());
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void soldOutRefillPositiveMovesToIdle() {
        GumballMachine machine = new GumballMachine(0);
        assertTrue(machine.refill(2));
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(2, machine.getGumballs());
    }

    @Test
    void refillNonPositiveIsRejectedWithoutChange() {
        GumballMachine machine = new GumballMachine(3);
        assertFalse(machine.refill(0));
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertEquals(3, machine.getGumballs());
        assertFalse(machine.refill(-2));
        assertEquals(3, machine.getGumballs());
    }
}
