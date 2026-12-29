package demo;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Propagation;

@SpringBootTest
class TransactionTest {
    @Autowired M1Service m1;
    @Autowired M2Service m2;
    @Autowired ItemRepository items;

    @BeforeEach
    void clean() { items.deleteAll(); }

    void attempt(Runnable call) {
        try {
            call.run();
        } catch (RuntimeException e) {
            System.out.println("caller got: " + e.getClass().getSimpleName());
        }
    }

    void verify(String title, Report r, boolean m1Saved, boolean m2Saved) {
        var saved = items.names();
        System.out.printf("%-28s | m1: %s | m2: %s | same=%s | saved=%s%n",
                title, r.m1, r.m2, r.sameTransaction(), saved);
        assertEquals(m1Saved, saved.contains("m1"), "m1 saved");
        assertEquals(m2Saved, saved.contains("m2"), "m2 saved");
    }

    @ParameterizedTest
    @CsvSource({
        "REQUIRED,false,false", "REQUIRES_NEW,false,true", "NESTED,false,false",
        "SUPPORTS,false,false", "NOT_SUPPORTED,false,true", "MANDATORY,false,false",
        "NEVER,false,false"})
    void m1FailsAfterM2(Propagation p, boolean m1Saved, boolean m2Saved) {
        var r = new Report();
        attempt(() -> m1.m1Fails(p, r));
        verify("m1 fails, " + p, r, m1Saved, m2Saved);
    }

    @ParameterizedTest
    @CsvSource({
        "REQUIRED,false,false", "REQUIRES_NEW,true,false", "NESTED,true,false",
        "SUPPORTS,false,false", "NOT_SUPPORTED,true,true", "MANDATORY,false,false",
        "NEVER,true,false"})
    void m2FailsAndM1Catches(Propagation p, boolean m1Saved, boolean m2Saved) {
        var r = new Report();
        attempt(() -> m1.m2Fails(p, r));
        verify("m2 fails, " + p, r, m1Saved, m2Saved);
    }

    @ParameterizedTest
    @CsvSource({
        "REQUIRED,true", "REQUIRES_NEW,true", "NESTED,true", "SUPPORTS,true",
        "NOT_SUPPORTED,true", "MANDATORY,false", "NEVER,true"})
    void m1HasNoTransaction(Propagation p, boolean m2Saved) {
        var r = new Report();
        attempt(() -> m1.m1WithoutTx(p, r));
        verify("m1 no tx, " + p, r, true, m2Saved);
    }

    @ParameterizedTest
    @CsvSource({"READ_UNCOMMITTED,1", "READ_COMMITTED,0", "REPEATABLE_READ,0", "SERIALIZABLE,0"})
    void isolationOfM2(String level, long rowsSeen) {
        var r = new Report();
        m1.m1Calls(x -> {
            switch (level) {
                case "READ_UNCOMMITTED" -> m2.newReadUncommitted(x);
                case "READ_COMMITTED" -> m2.newReadCommitted(x);
                case "REPEATABLE_READ" -> m2.newRepeatableRead(x);
                default -> m2.newSerializable(x);
            }
        }, r);
        verify("new tx, " + level, r, true, true);
        assertEquals(level, r.m2.isolation());
        assertEquals(rowsSeen, r.rowsSeenByM2);
    }

    @Test
    void joinedM2KeepsM1Isolation() {
        var r = new Report();
        m1.m1Calls(m2::joinSerializable, r);
        verify("join, asks SERIALIZABLE", r, true, true);
        assertEquals("READ_COMMITTED", r.m2.isolation());
        assertEquals(1, r.rowsSeenByM2);
    }

    @Test
    void sameClassIgnoresRequiresNew() {
        var r = new Report();
        m1.sameClass(r);
        verify("same class", r, true, false); // ownM2 saves nothing
        assertTrue(r.sameTransaction());
    }
}
