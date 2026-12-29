package demo;

import jakarta.persistence.EntityManager;
import java.sql.Connection;
import org.hibernate.Session;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Component
public class Probe {
    private final EntityManager em;

    public Probe(EntityManager em) { this.em = em; }

    /** Reads the REAL isolation of the JDBC connection, not just the annotation. */
    public Report.State state() {
        if (!TransactionSynchronizationManager.isActualTransactionActive()) {
            return new Report.State(false, null, null);
        }
        int level = em.unwrap(Session.class).doReturningWork(Connection::getTransactionIsolation);
        String name = switch (level) {
            case Connection.TRANSACTION_READ_UNCOMMITTED -> "READ_UNCOMMITTED";
            case Connection.TRANSACTION_READ_COMMITTED -> "READ_COMMITTED";
            case Connection.TRANSACTION_REPEATABLE_READ -> "REPEATABLE_READ";
            case Connection.TRANSACTION_SERIALIZABLE -> "SERIALIZABLE";
            default -> "level " + level;
        };
        return new Report.State(true, TransactionSynchronizationManager.getCurrentTransactionName(), name);
    }
}
