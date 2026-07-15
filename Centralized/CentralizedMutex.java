import java.util.LinkedList;
import java.util.Queue;

public class CentralizedMutex {

    // Number of processes (not counting the coordinator)
    static int N = 5;

    // The coordinator tracks who is in the critical section
    static int currentHolder = -1; // -1 means nobody is inside

    // Queue of processes waiting for permission
    static Queue<Integer> waitingQueue = new LinkedList<>();

    // Track messages sent
    static int messageCount = 0;

    public static void main(String[] args) {

        printTitle();

        System.out.println("=========================================");
        System.out.println("  SCENARIO 1: ONE PROCESS REQUESTS       ");
        System.out.println("=========================================");
        System.out.println();
        singleRequest(1);

        System.out.println();
        System.out.println("=========================================");
        System.out.println("  SCENARIO 2: MULTIPLE PROCESSES REQUEST ");
        System.out.println("=========================================");
        System.out.println();
        multipleRequests();

        printComplexity();
    }

    // ─────────────────────────────────────
    // PRINT TITLE
    // ─────────────────────────────────────
    static void printTitle() {
        System.out.println("=========================================");
        System.out.println("   CENTRALIZED MUTUAL EXCLUSION DEMO    ");
        System.out.println("=========================================");
        System.out.println();
        System.out.println("One coordinator manages all requests.");
        System.out.println("Processes: P1, P2, P3, P4, P5");
        System.out.println("Coordinator: C");
        System.out.println();
    }

    // ─────────────────────────────────────
    // SCENARIO 1: SINGLE REQUEST
    // One process requests, gets in, releases
    // ─────────────────────────────────────
    static void singleRequest(int process) {

        messageCount = 0;
        currentHolder = -1;
        waitingQueue.clear();

        // Step 1: Process sends REQUEST to coordinator
        System.out.println("STEP 1 - P" + process
            + " sends REQUEST to Coordinator C");
        messageCount++;
        System.out.println("  Messages sent so far: " + messageCount);
        System.out.println();

        // Step 2: Coordinator checks if CS is free
        System.out.println("STEP 2 - Coordinator C checks status:");
        if (currentHolder == -1) {
            System.out.println("  Critical Section is FREE.");
            System.out.println("  Coordinator sends GRANT to P" + process);
            currentHolder = process;
            messageCount++;
        } else {
            System.out.println("  Critical Section is BUSY.");
            System.out.println("  P" + process
                + " added to waiting queue.");
            waitingQueue.add(process);
        }
        System.out.println("  Messages sent so far: " + messageCount);
        System.out.println();

        // Step 3: Process enters critical section
        System.out.println("STEP 3 - P" + process
            + " enters Critical Section:");
        System.out.println();
        System.out.println("  +----------------------------------+");
        System.out.println("  | P" + process
            + " is executing Critical Section |");
        System.out.println("  +----------------------------------+");
        System.out.println();

        // Step 4: Process sends RELEASE
        System.out.println("STEP 4 - P" + process
            + " sends RELEASE to Coordinator C");
        currentHolder = -1;
        messageCount++;
        System.out.println("  Messages sent so far: " + messageCount);
        System.out.println();

        // Step 5: Coordinator checks queue
        System.out.println("STEP 5 - Coordinator checks waiting queue:");
        if (waitingQueue.isEmpty()) {
            System.out.println("  Queue is empty. No process is waiting.");
            System.out.println("  Critical Section is now FREE.");
        } else {
            int next = waitingQueue.poll();
            currentHolder = next;
            System.out.println("  Next process in queue: P" + next);
            System.out.println("  Coordinator sends GRANT to P" + next);
            messageCount++;
        }
        System.out.println();
        System.out.println("Total messages used: " + messageCount);
        System.out.println("(REQUEST + GRANT + RELEASE = 3 messages)");
    }

    // ─────────────────────────────────────
    // SCENARIO 2: MULTIPLE REQUESTS
    // Three processes request at the same time
    // ─────────────────────────────────────
    static void multipleRequests() {

        messageCount = 0;
        currentHolder = -1;
        waitingQueue.clear();

        System.out.println("P1, P2 and P3 all request at the same time.");
        System.out.println();

        // Step 1: All three send REQUEST
        System.out.println("STEP 1 - All three send REQUEST to Coordinator:");
        System.out.println("  P1 sends REQUEST to C");
        messageCount++;
        System.out.println("  P2 sends REQUEST to C");
        messageCount++;
        System.out.println("  P3 sends REQUEST to C");
        messageCount++;
        System.out.println("  Messages sent so far: " + messageCount);
        System.out.println();

        // Step 2: Coordinator processes requests one by one
        System.out.println("STEP 2 - Coordinator processes requests:");
        System.out.println();

        // P1 arrives first
        System.out.println("  P1 request arrives first:");
        System.out.println("  CS is FREE -> Coordinator sends GRANT to P1");
        currentHolder = 1;
        messageCount++;
        System.out.println("  Messages sent so far: " + messageCount);
        System.out.println();

        // P2 arrives second
        System.out.println("  P2 request arrives second:");
        System.out.println("  CS is BUSY (P1 is inside)");
        System.out.println("  P2 added to waiting queue.");
        waitingQueue.add(2);
        System.out.println();

        // P3 arrives third
        System.out.println("  P3 request arrives third:");
        System.out.println("  CS is BUSY (P1 is inside)");
        System.out.println("  P3 added to waiting queue.");
        waitingQueue.add(3);
        System.out.println();

        // Step 3: P1 is in the CS
        System.out.println("STEP 3 - Current state:");
        System.out.println();
        System.out.println("  +----------------------------------+");
        System.out.println("  | P1 is executing Critical Section |");
        System.out.println("  +----------------------------------+");
        System.out.println("  Waiting queue: P2 -> P3");
        System.out.println();

        // Step 4: P1 releases
        System.out.println("STEP 4 - P1 sends RELEASE to Coordinator:");
        currentHolder = -1;
        messageCount++;
        System.out.println("  Messages sent so far: " + messageCount);
        System.out.println();

        // Step 5: Coordinator grants to P2
        System.out.println("STEP 5 - Coordinator grants to next in queue:");
        int next = waitingQueue.poll();
        currentHolder = next;
        System.out.println("  Coordinator sends GRANT to P" + next);
        messageCount++;
        System.out.println();
        System.out.println("  +----------------------------------+");
        System.out.println("  | P" + next
            + " is executing Critical Section |");
        System.out.println("  +----------------------------------+");
        System.out.println("  Waiting queue: P3");
        System.out.println();

        // Step 6: P2 releases
        System.out.println("STEP 6 - P" + next
            + " sends RELEASE to Coordinator:");
        currentHolder = -1;
        messageCount++;
        System.out.println();

        // Step 7: Coordinator grants to P3
        System.out.println("STEP 7 - Coordinator grants to next in queue:");
        int last = waitingQueue.poll();
        currentHolder = last;
        System.out.println("  Coordinator sends GRANT to P" + last);
        messageCount++;
        System.out.println();
        System.out.println("  +----------------------------------+");
        System.out.println("  | P" + last
            + " is executing Critical Section |");
        System.out.println("  +----------------------------------+");
        System.out.println("  Waiting queue: EMPTY");
        System.out.println();

        // Step 8: P3 releases
        System.out.println("STEP 8 - P" + last
            + " sends RELEASE to Coordinator:");
        currentHolder = -1;
        messageCount++;
        System.out.println();
        System.out.println("  All processes have finished.");
        System.out.println("  Critical Section is now FREE.");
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
        System.out.println("  1 x REQUEST  (process to coordinator)");
        System.out.println("  1 x GRANT    (coordinator to process)");
        System.out.println("  1 x RELEASE  (process to coordinator)");
        System.out.println("  ─────────────────────────────────────");
        System.out.println("  Total = 3 messages per CS entry");
        System.out.println();
        System.out.println("  Advantage: Very few messages.");
        System.out.println("  Disadvantage: Coordinator is a single");
        System.out.println("  point of failure. If it crashes the");
        System.out.println("  entire system stops.");
    }
}