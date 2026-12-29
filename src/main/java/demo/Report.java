package demo;

/** What m1 and m2 looked like while running. */
public class Report {
    public record State(boolean active, String owner, String isolation) {
        @Override public String toString() {
            return active ? "tx of " + owner.substring(owner.lastIndexOf('.') + 1) + " " + isolation : "NO TX";
        }
    }
    public State m1;
    public State m2;           // stays null if m2's body never ran
    public long rowsSeenByM2;  // 1 = m2 can see m1's row

    public boolean sameTransaction() {
        return m2 != null && m1.active() && m2.active() && m1.owner().equals(m2.owner());
    }
}
