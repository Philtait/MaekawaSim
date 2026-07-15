package RicartAgrawala;

public class RicartMutex {

    // Number of processes
    static int N = 3;

    // Lamport clock for each process
    static int[] clock = new int[N];

    // Track messages sent
    static int messageCount = 0;

    public static void main(String[] args) {

        printTitle();

        System.out.println("=========================================");
        System.out.println("  SCENARIO 1: ONE PROCESS REQUESTS       ");
        System.out.println("=========================================");
        System.out.println();
        singleRequest();

        System.out.println();
        System.out.println("=========================================");
        System.out.println("  SCENARIO 2: TWO PROCESSES COMPETE      ");
        System.out.println("=========================================");
        System.out.println();
        twoProcessConflict();

        printComplexity();
    }

    // ─────────────────────────────────────
    // PRINT TITLE
    // ─────────────────────────────────────
    static void printTitle() {
        System.out.println("=========================================");
        System.out.println("   RICART-AGRAWALA MUTUAL EXCLUSION     ");
        System.out.println("=========================================");
        System.out.println();
        System.out.println("Processes: P0, P1, P2");
        System.out.println("Key improvement over Lamport:");
        System.out.println("No separate RELEASE message needed.");
        System.out.println("REPLY is sent after CS instead.");
        System.out.println("This reduces messages from 3(N-1) to 2(N-1).");
        System.out.println();
    }

    // ─────────────────────────────────────
    // INCREMENT CLOCK BEFORE EVENT
    // ─────────────────────────────────────
    static int incrementClock(int process) {
        clock[process]++;
        return clock[process];
    }

    // ─────────────────────────────────────
    // UPDATE CLOCK ON RECEIVE
    // ─────────────────────────────────────
    static void updateClock(int process, int received) {
        clock[process] = Math.max(clock[process], received) + 1;
    }

    // ─────────────────────────────────────
    // PRINT CURRENT CLOCK VALUES
    // ─────────────────────────────────────
    static void printClocks() {
        System.out.print("  Current clocks: ");
        for (int i = 0; i < N; i++) {
            System.out.print("P" + i + "=" + clock[i] + " ");
        }
        System.out.println();
    }

    // ─────────────────────────────────────
    // SCENARIO 1: SINGLE REQUEST
    // P0 wants the critical section
    // No competition
    // ─────────────────────────────────────
    static void singleRequest() {

        clock = new int[N];
        messageCount = 0;

        int process = 0;

        // Step 1: P0 sends REQUEST to all
        System.out.println("STEP 1 - P0 sends REQUEST to all:");
        int ts = incrementClock(process);
        printClocks();
        System.out.println("  P0 sends REQUEST(ts=" + ts
            + ") to P1 and P2");
        messageCount += 2;
        System.out.println("  Messages sent: " + messageCount);
        System.out.println();

        // Step 2: P1 and P2 reply immediately
        System.out.println("STEP 2 - P1 and P2 check and reply:");
        System.out.println();

        updateClock(1, ts);
        System.out.println("  P1 receives REQUEST from P0");
        System.out.println("  P1 is not in CS and not requesting");
        System.out.println("  P1 sends REPLY to P0 immediately");
        messageCount++;
        System.out.println();

        updateClock(2, ts);
        System.out.println("  P2 receives REQUEST from P0");
        System.out.println("  P2 is not in CS and not requesting");
        System.out.println("  P2 sends REPLY to P0 immediately");
        messageCount++;
        System.out.println();

        printClocks();
        System.out.println("  Messages sent: " + messageCount);
        System.out.println();

        // Step 3: P0 enters CS
        System.out.println("STEP 3 - P0 receives all REPLY messages:");
        System.out.println("  P0 received REPLY from P1 -> YES");
        System.out.println("  P0 received REPLY from P2 -> YES");
        System.out.println("  All replies received -> P0 can enter");
        System.out.println();
        System.out.println("  +----------------------------------+");
        System.out.println("  | P0 ENTERS Critical Section       |");
        System.out.println("  +----------------------------------+");
        System.out.println();

        // Step 4: P0 exits
        // In Ricart-Agrawala there is NO RELEASE message
        // Instead P0 sends REPLY to any deferred requests
        System.out.println("STEP 4 - P0 exits Critical Section:");
        System.out.println("  No deferred requests exist.");
        System.out.println("  No RELEASE message needed.");
        System.out.println("  This is the key improvement over Lamport.");
        System.out.println();
        System.out.println("  P0 has exited the Critical Section.");
        System.out.println("  Total messages used: " + messageCount);
        System.out.println("  Formula: 2(N-1) = 2(" + N + "-1) = "
            + 2*(N-1));
    }

    // ─────────────────────────────────────
    // SCENARIO 2: TWO PROCESSES COMPETE
    // P0 (ts=1) and P1 (ts=2) both want CS
    // ─────────────────────────────────────
    static void twoProcessConflict() {

        clock = new int[N];
        messageCount = 0;

        System.out.println("P0 and P1 both want the Critical Section.");
        System.out.println("P0 timestamp = 1 (higher priority)");
        System.out.println("P1 timestamp = 2 (lower priority)");
        System.out.println();

        // Step 1: Both send REQUEST
        System.out.println("STEP 1 - Both send REQUEST to all others:");
        System.out.println();

        int tsP0 = incrementClock(0);
        System.out.println("  P0 clock = " + tsP0
            + " -> sends REQUEST(ts=1) to P1 and P2");
        messageCount += 2;

        int tsP1 = incrementClock(1);
        System.out.println("  P1 clock = " + tsP1
            + " -> sends REQUEST(ts=2) to P0 and P2");
        messageCount += 2;

        System.out.println();
        printClocks();
        System.out.println("  Messages sent: " + messageCount);
        System.out.println();

        // Step 2: Each process receives the other's request
        System.out.println("STEP 2 - Processes receive REQUEST messages:");
        System.out.println();

        // P0 receives P1 request
        updateClock(0, tsP1);
        System.out.println("  P0 receives REQUEST(ts=2) from P1");
        System.out.println("  P0 is also requesting with ts=1");
        System.out.println("  P0 ts=1 < P1 ts=2 -> P0 has priority");
        System.out.println("  P0 DEFERS reply to P1");
        System.out.println("  (will send REPLY after CS is done)");
        System.out.println();

        // P1 receives P0 request
        updateClock(1, tsP0);
        System.out.println("  P1 receives REQUEST(ts=1) from P0");
        System.out.println("  P1 is also requesting with ts=2");
        System.out.println("  P0 ts=1 < P1 ts=2 -> P0 has priority");
        System.out.println("  P1 sends REPLY to P0 immediately");
        messageCount++;
        System.out.println();

        // P2 receives both requests
        updateClock(2, tsP0);
        System.out.println("  P2 receives REQUEST(ts=1) from P0");
        System.out.println("  P2 is not requesting -> sends REPLY to P0");
        messageCount++;
        System.out.println();

        updateClock(2, tsP1);
        System.out.println("  P2 receives REQUEST(ts=2) from P1");
        System.out.println("  P2 is not requesting -> sends REPLY to P1");
        messageCount++;
        System.out.println();

        printClocks();
        System.out.println("  Messages sent: " + messageCount);
        System.out.println();

        // Step 3: P0 enters first
        System.out.println("STEP 3 - Who enters first?");
        System.out.println("  P0 received REPLY from P1 and P2 -> ENTERS");
        System.out.println("  P1 received REPLY from P2 only -> WAITING");
        System.out.println("  P1 still needs REPLY from P0");
        System.out.println();
        System.out.println("  +----------------------------------+");
        System.out.println("  | P0 ENTERS Critical Section       |");
        System.out.println("  | P1 is WAITING for P0 REPLY       |");
        System.out.println("  +----------------------------------+");
        System.out.println();

        // Step 4: P0 exits and sends deferred REPLY to P1
        System.out.println("STEP 4 - P0 exits Critical Section:");
        System.out.println("  P0 has a deferred request from P1");
        System.out.println("  P0 sends REPLY to P1 now");
        System.out.println("  This replaces the RELEASE message in Lamport");
        messageCount++;
        System.out.println("  Messages sent: " + messageCount);
        System.out.println();

        // Step 5: P1 enters
        System.out.println("STEP 5 - P1 receives deferred REPLY from P0:");
        System.out.println("  P1 now has REPLY from P0 and P2");
        System.out.println("  All replies received -> P1 can enter");
        System.out.println();
        System.out.println("  +----------------------------------+");
        System.out.println("  | P1 NOW ENTERS Critical Section   |");
        System.out.println("  +----------------------------------+");
        System.out.println();

        // Step 6: P1 exits
        System.out.println("STEP 6 - P1 exits Critical Section:");
        System.out.println("  No deferred requests exist.");
        System.out.println("  P1 exits cleanly.");
        System.out.println();
        System.out.println("  Both processes finished.");
        System.out.println("  P0 and P1 never in CS at same time.");
        System.out.println("  Mutual exclusion maintained.");
        System.out.println();
        System.out.println("  Total messages used: " + messageCount);
        System.out.println("  Formula: 2(N-1) = 2(" + N + "-1) = "
            + 2*(N-1) + " per CS entry");
    }

    // ─────────────────────────────────────
    // MESSAGE COMPLEXITY
    // ─────────────────────────────────────
    static void printComplexity() {
        System.out.println();
        System.out.println("=========================================");
        System.out.println("  MESSAGE COMPLEXITY                     ");
        System.out.println("=========================================");
        System.out.println();
        System.out.println("  Per critical section entry:");
        System.out.println("  (N-1) x REQUEST -> sent to all others");
        System.out.println("  (N-1) x REPLY   -> received from all");
        System.out.println("  ─────────────────────────────────────");
        System.out.println("  Total = 2(N-1) messages");
        System.out.println("  With N=3: 2(3-1) = " + 2*(N-1)
            + " messages");
        System.out.println();
        System.out.println("  vs Lamport: 3(N-1) = " + 3*(N-1)
            + " messages");
        System.out.println("  Saving = " + (3*(N-1) - 2*(N-1))
            + " messages per CS entry");
        System.out.println();
        System.out.println("  Advantage: Fewer messages than Lamport.");
        System.out.println("  No explicit RELEASE message needed.");
        System.out.println("  Disadvantage: Still requires contact");
        System.out.println("  with ALL other processes.");
        System.out.println("  Does not scale well with large N.");
    }
}
