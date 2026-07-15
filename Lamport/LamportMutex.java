package Lamport;

import java.util.PriorityQueue;
import java.util.Comparator;

public class LamportMutex {

    // Number of processes
    static int N = 3;

    // Lamport clock for each process
    static int[] clock = new int[N];

    // Track messages sent
    static int messageCount = 0;

    // Priority queue ordered by timestamp
    // Stores requests as int[] {timestamp, processId}
    static PriorityQueue<int[]> requestQueue =
        new PriorityQueue<>(Comparator
            .comparingInt((int[] a) -> a[0])
            .thenComparingInt(a -> a[1]));

    // Track which processes have replied to a request
    static boolean[] replied = new boolean[N];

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
        System.out.println("     LAMPORT MUTUAL EXCLUSION DEMO      ");
        System.out.println("=========================================");
        System.out.println();
        System.out.println("Processes: P0, P1, P2");
        System.out.println("Each process has a Lamport clock.");
        System.out.println("Each request is timestamped.");
        System.out.println("Lower timestamp = higher priority.");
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
    // max(own clock, received timestamp) + 1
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

        // Reset everything
        clock = new int[N];
        messageCount = 0;
        requestQueue.clear();

        int process = 0;

        // Step 1: P0 increments clock and sends REQUEST
        System.out.println("STEP 1 - P0 increments clock and sends REQUEST:");
        int ts = incrementClock(process);
        requestQueue.add(new int[]{ts, process});
        printClocks();
        System.out.println("  P0 timestamp = " + ts);
        System.out.println("  P0 sends REQUEST(ts=" + ts
            + ") to P1 and P2");
        messageCount += 2;
        System.out.println("  Messages sent: " + messageCount);
        System.out.println();

        // Step 2: P1 and P2 receive REQUEST and reply
        System.out.println("STEP 2 - P1 and P2 receive REQUEST and reply:");
        System.out.println();

        // P1 receives
        updateClock(1, ts);
        System.out.println("  P1 receives REQUEST from P0");
        System.out.println("  P1 updates clock: max(0," + ts
            + ")+1 = " + clock[1]);
        System.out.println("  P1 is not requesting CS -> sends REPLY to P0");
        messageCount++;

        System.out.println();

        // P2 receives
        updateClock(2, ts);
        System.out.println("  P2 receives REQUEST from P0");
        System.out.println("  P2 updates clock: max(0," + ts
            + ")+1 = " + clock[2]);
        System.out.println("  P2 is not requesting CS -> sends REPLY to P0");
        messageCount++;

        System.out.println();
        printClocks();
        System.out.println("  Messages sent: " + messageCount);
        System.out.println();

        // Step 3: P0 receives all replies
        System.out.println("STEP 3 - P0 receives REPLY from P1 and P2:");
        System.out.println("  P0 checks: own request at head of queue? YES");
        System.out.println("  P0 checks: received reply from everyone? YES");
        System.out.println();
        System.out.println("  +----------------------------------+");
        System.out.println("  | P0 ENTERS Critical Section       |");
        System.out.println("  +----------------------------------+");
        System.out.println();

        // Step 4: P0 releases
        System.out.println("STEP 4 - P0 exits and sends RELEASE to P1 and P2:");
        requestQueue.poll();
        incrementClock(process);
        messageCount += 2;
        System.out.println("  P1 receives RELEASE -> removes P0 from queue");
        System.out.println("  P2 receives RELEASE -> removes P0 from queue");
        System.out.println("  Messages sent: " + messageCount);
        System.out.println();
        System.out.println("  P0 has exited the Critical Section.");
        System.out.println("  Total messages used: " + messageCount);
        System.out.println("  Formula: 3(N-1) = 3(" + N + "-1) = "
            + 3*(N-1));
    }

    // ─────────────────────────────────────
    // SCENARIO 2: TWO PROCESSES COMPETE
    // P0 (ts=1) and P1 (ts=2) both want CS
    // ─────────────────────────────────────
    static void twoProcessConflict() {

        // Reset everything
        clock = new int[N];
        messageCount = 0;
        requestQueue.clear();

        System.out.println("P0 and P1 both want the Critical Section.");
        System.out.println("P0 sends request first -> gets timestamp 1.");
        System.out.println("P1 sends request second -> gets timestamp 2.");
        System.out.println();

        // Step 1: Both send requests
        System.out.println("STEP 1 - Both increment clocks and send REQUEST:");
        System.out.println();

        // P0 sends request
        int tsP0 = incrementClock(0);
        requestQueue.add(new int[]{tsP0, 0});
        System.out.println("  P0 clock = " + tsP0
            + " -> sends REQUEST(ts=1) to P1 and P2");
        messageCount += 2;

        // P1 sends request
        int tsP1 = incrementClock(1);
        requestQueue.add(new int[]{tsP1, 1});
        System.out.println("  P1 clock = " + tsP1
            + " -> sends REQUEST(ts=2) to P0 and P2");
        messageCount += 2;

        System.out.println();
        printClocks();
        System.out.println("  Messages sent: " + messageCount);
        System.out.println();

        // Step 2: Each process receives the other's request
        System.out.println("STEP 2 - Processes receive each other's REQUEST:");
        System.out.println();

        // P0 receives P1's request
        updateClock(0, tsP1);
        System.out.println("  P0 receives REQUEST(ts=2) from P1");
        System.out.println("  P0 updates clock: max(" + tsP0
            + ",2)+1 = " + clock[0]);
        System.out.println("  P0 compares timestamps:");
        System.out.println("  P0 ts=1 < P1 ts=2 -> P0 has priority");
        System.out.println("  P0 DEFERS reply to P1 (will reply after CS)");
        System.out.println();

        // P1 receives P0's request
        updateClock(1, tsP0);
        System.out.println("  P1 receives REQUEST(ts=1) from P0");
        System.out.println("  P1 updates clock: max(" + tsP1
            + ",1)+1 = " + clock[1]);
        System.out.println("  P1 compares timestamps:");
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

        // Step 3: Check who enters first
        System.out.println("STEP 3 - Who enters first?");
        int[] head = requestQueue.peek();
        System.out.println("  Head of queue: P" + head[1]
            + " with timestamp " + head[0]);
        System.out.println("  P0 has received REPLY from P1 and P2 -> ENTERS");
        System.out.println("  P1 is waiting for REPLY from P0");
        System.out.println();
        System.out.println("  +----------------------------------+");
        System.out.println("  | P0 ENTERS Critical Section       |");
        System.out.println("  | P1 is WAITING                    |");
        System.out.println("  +----------------------------------+");
        System.out.println();

        // Step 4: P0 releases
        System.out.println("STEP 4 - P0 exits and sends RELEASE:");
        requestQueue.poll();
        System.out.println("  P0 sends RELEASE to P1 and P2");
        messageCount += 2;
        System.out.println("  P1 receives RELEASE -> removes P0 from queue");
        System.out.println("  P1 also receives deferred REPLY from P0");
        messageCount++;
        System.out.println("  P1 now has REPLY from P0 and P2 -> can enter");
        System.out.println();
        System.out.println("  +----------------------------------+");
        System.out.println("  | P1 NOW ENTERS Critical Section   |");
        System.out.println("  +----------------------------------+");
        System.out.println();

        // Step 5: P1 releases
        System.out.println("STEP 5 - P1 exits and sends RELEASE:");
        requestQueue.poll();
        System.out.println("  P1 sends RELEASE to P0 and P2");
        messageCount += 2;
        System.out.println();
        System.out.println("  Both processes finished.");
        System.out.println("  P0 and P1 never in CS at same time.");
        System.out.println("  Mutual exclusion maintained.");
        System.out.println();
        System.out.println("  Total messages used: " + messageCount);
        System.out.println("  Formula: 3(N-1) = 3(" + N + "-1) = "
            + 3*(N-1) + " per CS entry");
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
        System.out.println("  (N-1) x REQUEST  -> sent to all others");
        System.out.println("  (N-1) x REPLY    -> received from all");
        System.out.println("  (N-1) x RELEASE  -> sent to all others");
        System.out.println("  ─────────────────────────────────────");
        System.out.println("  Total = 3(N-1) messages");
        System.out.println("  With N=3: 3(3-1) = " + 3*(N-1)
            + " messages");
        System.out.println();
        System.out.println("  Advantage: No single point of failure.");
        System.out.println("  Disadvantage: Every process must talk");
        System.out.println("  to every other process. Very expensive");
        System.out.println("  as N grows large.");
    }
}
