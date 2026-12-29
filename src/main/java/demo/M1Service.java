package demo;

import java.util.function.Consumer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
public class M1Service {
    private final ItemRepository items;
    private final M2Service m2;
    private final Probe probe;

    public M1Service(ItemRepository items, M2Service m2, Probe probe) {
        this.items = items;
        this.m2 = m2;
        this.probe = probe;
    }

    private void start(Report r) {
        r.m1 = probe.state();
        items.save(new Item("m1"));
    }

    private void callM2(Propagation p, Report r, boolean fail) {
        switch (p) {
            case REQUIRED -> m2.required(r, fail);
            case REQUIRES_NEW -> m2.requiresNew(r, fail);
            case NESTED -> m2.nested(r, fail);
            case SUPPORTS -> m2.supports(r, fail);
            case NOT_SUPPORTED -> m2.notSupported(r, fail);
            case MANDATORY -> m2.mandatory(r, fail);
            case NEVER -> m2.never(r, fail);
        }
    }

    /** m2 succeeds, then m1 fails. */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void m1Fails(Propagation p, Report r) {
        start(r);
        callM2(p, r, false);
        throw new RuntimeException("m1 failed");
    }

    /** m2 fails, m1 catches it and tries to commit. */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void m2Fails(Propagation p, Report r) {
        start(r);
        try {
            callM2(p, r, true);
        } catch (RuntimeException e) {
            System.out.println("m1 caught: " + e.getClass().getSimpleName());
        }
    }

    /** m1 has NO transaction, and fails after m2. */
    public void m1WithoutTx(Propagation p, Report r) {
        start(r);
        callM2(p, r, false);
        throw new RuntimeException("m1 failed");
    }

    /** For isolation tests: run any m2 variant while m1 is still uncommitted. */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void m1Calls(Consumer<Report> call, Report r) {
        start(r);
        call.accept(r);
    }

    // Same class: REQUIRES_NEW below is ignored (no proxy)
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void sameClass(Report r) {
        start(r);
        ownM2(r);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void ownM2(Report r) { r.m2 = probe.state(); }
}
