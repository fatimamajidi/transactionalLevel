package demo;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
public class M2Service {
    private final ItemRepository items;
    private final Probe probe;

    public M2Service(ItemRepository items, Probe probe) {
        this.items = items;
        this.probe = probe;
    }

    private void run(Report r, boolean fail) {
        r.m2 = probe.state();
        r.rowsSeenByM2 = items.count();
        items.save(new Item("m2"));
        if (fail) throw new IllegalStateException("m2 failed");
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void required(Report r, boolean fail) { run(r, fail); }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void requiresNew(Report r, boolean fail) { run(r, fail); }

    @Transactional(propagation = Propagation.NESTED)
    public void nested(Report r, boolean fail) { run(r, fail); }

    @Transactional(propagation = Propagation.SUPPORTS)
    public void supports(Report r, boolean fail) { run(r, fail); }

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void notSupported(Report r, boolean fail) { run(r, fail); }

    @Transactional(propagation = Propagation.MANDATORY)
    public void mandatory(Report r, boolean fail) { run(r, fail); }

    @Transactional(propagation = Propagation.NEVER)
    public void never(Report r, boolean fail) { run(r, fail); }

    @Transactional(propagation = Propagation.REQUIRES_NEW, isolation = Isolation.READ_UNCOMMITTED)
    public void newReadUncommitted(Report r) { run(r, false); }

    @Transactional(propagation = Propagation.REQUIRES_NEW, isolation = Isolation.READ_COMMITTED)
    public void newReadCommitted(Report r) { run(r, false); }

    @Transactional(propagation = Propagation.REQUIRES_NEW, isolation = Isolation.REPEATABLE_READ)
    public void newRepeatableRead(Report r) { run(r, false); }

    @Transactional(propagation = Propagation.REQUIRES_NEW, isolation = Isolation.SERIALIZABLE)
    public void newSerializable(Report r) { run(r, false); }

    // Joins m1's transaction, so this isolation is ignored
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public void joinSerializable(Report r) { run(r, false); }
}
