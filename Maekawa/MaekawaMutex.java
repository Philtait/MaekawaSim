package Maekawa;

public class MaekawaMutex {

    // Number of processes
    static int N = 7;

    // Quorum sets for each process
    static int[][] quorums = {
        {0, 1, 2},  // P0 asks P0, P1, P2
        {0, 3, 4},  // P1 asks P0, P3, P4
        {0, 5, 6},  // P2 asks P0, P5, P6
        {1, 3, 5},  // P3 asks P1, P3, P5
        {1, 4, 6},  // P4 asks P1, P4, P6
        {2, 3, 6},  // P5 asks P2, P3, P6
        {2, 4, 5}   // P6 asks P2, P4, P5
    };

    // Track who each process has voted for
    // -1 means no vote cast yet
    static int[] votedFor = new int[N];

    // Track messages sent
    static int messageCount = 0;

    public static void main(String[] args) {

        printTitle();
        printQuorums();
        checkIntersection();

        System.out.println();
        System.out.println("=========================================");
        System.out.println("  SCENARIO 1: NORMAL OPERATION           ");
        System.out.println("  P0 wants the Critical Section          ");
        System.out.println("=========================================");
        System.out.println();
        normalOperation();

        System.out.println();
        System.out.println("=========================================");
        System.out.println("  SCENARIO 2: CONFLICT                   ");
        System.out.println("  P0 (ts=1) and P3 (ts=2) both want CS  ");
        System.out.println("=========================================");
        System.out.println();
        conflictScenario();

        printComplexity();
    }

    // ─────────────────────────────────────
    // RESET VOTES
    // ─────────────────────────────────────
    static void resetVotes() {
        for (int i = 0; i < N; i++) {
            votedFor[i] = -1;
        }
        messageCount = 0;
    }

    // ─────────────────────────────────────
    // PRINT TITLE
    // ─────────────────────────────────────
    static void printTitle() {
        System.out.println("=========================================");
        System.out.println("    MAEKAWA MUTUAL EXCLUSION DEMO       ");
        System.out.println("=========================================");
        System.out.println();
        System.out.println("Processes: P0 to P6 (7 total)");
        System.out.println("Each process only asks its quorum");
        System.out.println("not all 7 processes.");
        System.out.println("Quorum size = sqrt(7) = 3");
        System.out.println();
    }

    // ─────────────────────────────────────
    // PRINT QUORUM SETS
    // ─────────────────────────────────────
    static void printQuorums() {
        System.out.println("--- QUORUM SETS ---");
        System.out.println();
        for (int i = 0; i < N; i++) {
            System.out.print("  P" + i + " quorum: { ");
            for (int j = 0; j < quorums[i].length; j++) {
                System.out.print("P" + quorums[i][j]);
                if (j < quorums[i].length - 1) {
                    System.out.print(", ");
                }
            }
            System.out.println(" }");
        }
        System.out.println();
    }

    // ─────────────────────────────────────
    // CHECK PROPERTY M1
    // All quorums must share at least
    // one common process
    // ─────────────────────────────────────
    static void checkIntersection() {
        System.out.println("--- CHECKING PROPERTY M1 ---");
        System.out.println("Every pair of quorums must share");
        System.out.println("at least one common process.");
        System.out.println();

        boolean passed = true;

        for (int i = 0; i < N; i++) {
            for (int j = i + 1; j < N; j++) {
                boolean found = false;
                for (int a : quorums[i]) {
                    for (int b : quorums[j]) {
                        if (a == b) {
                            found = true;
                        }
                    }
                }
                if (!found) {
                    System.out.println("  FAIL: P" + i
                        + " and P" + j
                        + " quorums do not intersect.");
                    passed = false;
                }
            }
        }

        if (passed) {
            System.out.println("  PASSED: All quorums intersect.");
            System.out.println("  Mutual exclusion is guaranteed.");
        }

        System.out.println();
    }

    // ─────────────────────────────────────
    // SCENARIO 1: NORMAL OPERATION
    // P0 requests with no competition
    // ─────────────────────────────────────
    static void normalOperation() {
        resetVotes();

        int process = 0;

        // Step 1: P0 sends REQUEST to quorum
        System.out.println("STEP 1 - P0 sends REQUEST to its quorum:");
        System.out.print("  Quorum = { ");
        for (int j = 0; j < quorums[process].length; j++) {
            System.out.print("P" + quorums[process][j]);
            if (j < quorums[process].length - 1) {
                System.out.print(", ");
            }
        }
        System.out.println(" }");
        messageCount += quorums[process].length;
        System.out.println("  Messages sent: " + messageCount);
        System.out.println();

        // Step 2: Quorum members reply
        System.out.println("STEP 2 - Quorum members reply:");
        System.out.println();
        int votes = 0;

        for (int member : quorums[process]) {
            System.out.println("  P" + member
                + " receives REQUEST from P0");
            if (votedFor[member] == -1) {
                votedFor[member] = process;
                votes++;
                messageCount++;
                System.out.println("  P" + member
                    + " has not voted -> sends REPLY to P0");
            }
            System.out.println();
        }

        System.out.println("  Messages sent: " + messageCount);
        System.out.println();

        // Step 3: P0 checks votes
        System.out.println("STEP 3 - P0 counts its votes:");
        System.out.println("  Votes needed  : "
            + quorums[process].length);
        System.out.println("  Votes received: " + votes);
        System.out.println();

        if (votes == quorums[process].length) {
            System.out.println("  +----------------------------------+");
            System.out.println("  | P0 ENTERS Critical Section       |");
            System.out.println("  +----------------------------------+");
        }

        System.out.println();

        // Step 4: P0 releases
        System.out.println("STEP 4 - P0 exits and sends RELEASE:");
        for (int member : quorums[process]) {
            votedFor[member] = -1;
            messageCount++;
            System.out.println("  P" + member
                + " receives RELEASE -> clears vote");
        }

        System.out.println();
        System.out.println("  P0 has exited the Critical Section.");
        System.out.println("  All quorum members free to vote again.");
        System.out.println("  Total messages used: " + messageCount);
    }

    // ─────────────────────────────────────
    // SCENARIO 2: CONFLICT
    // P0 (ts=1) and P3 (ts=2) both want CS
    // ─────────────────────────────────────
    static void conflictScenario() {
        resetVotes();

        int p0 = 0;
        int p3 = 3;
        int tsP0 = 1;
        int tsP3 = 2;

        // Step 1: Both send REQUEST
        System.out.println("STEP 1 - Both send REQUEST to their quorums:");
        System.out.println();
        System.out.println("  P0 sends REQUEST(ts=1) to { P0, P1, P2 }");
        messageCount += quorums[p0].length;
        System.out.println("  P3 sends REQUEST(ts=2) to { P1, P3, P5 }");
        messageCount += quorums[p3].length;
        System.out.println("  Messages sent: " + messageCount);
        System.out.println();

        // Step 2: Find shared member
        System.out.println("STEP 2 - Finding the conflict:");
        System.out.println();
        int sharedMember = -1;

        for (int a : quorums[p0]) {
            for (int b : quorums[p3]) {
                if (a == b) {
                    sharedMember = a;
                }
            }
        }

        System.out.println("  P0 quorum = { P0, P1, P2 }");
        System.out.println("  P3 quorum = { P1, P3, P5 }");
        System.out.println("  Shared member = P" + sharedMember);
        System.out.println("  P" + sharedMember
            + " receives REQUEST from BOTH P0 and P3.");
        System.out.println("  P" + sharedMember
            + " can only vote for ONE.");
        System.out.println();

        // Step 3: Resolve using timestamps
        System.out.println("STEP 3 - Resolving conflict using timestamps:");
        System.out.println();
        System.out.println("  P0 timestamp = " + tsP0);
        System.out.println("  P3 timestamp = " + tsP3);
        System.out.println("  Lower timestamp wins.");
        System.out.println();

        int winner = (tsP0 < tsP3) ? p0 : p3;
        int loser  = (winner == p0) ? p3 : p0;

        System.out.println("  P" + sharedMember
            + " votes for P" + winner
            + " (timestamp " + tsP0 + " is lower)");
        votedFor[sharedMember] = winner;
        messageCount++;

        System.out.println("  P" + sharedMember
            + " sends FAILED to P" + loser);
        System.out.println("  P" + loser
            + " receives FAILED -> must wait");
        messageCount++;
        System.out.println("  Messages sent: " + messageCount);
        System.out.println();

        // Step 4: Winner collects remaining votes
        System.out.println("STEP 4 - P" + winner
            + " collects remaining votes:");
        System.out.println();
        int votes = 1;

        for (int member : quorums[winner]) {
            if (member != sharedMember) {
                votedFor[member] = winner;
                votes++;
                messageCount++;
                System.out.println("  P" + member
                    + " sends REPLY to P" + winner);
            }
        }

        System.out.println();
        System.out.println("  P" + winner
            + " has " + votes + " votes from quorum of "
            + quorums[winner].length);
        System.out.println();
        System.out.println("  +----------------------------------+");
        System.out.println("  | P" + winner
            + " ENTERS Critical Section       |");
        System.out.println("  | P" + loser
            + " is WAITING (got FAILED)        |");
        System.out.println("  +----------------------------------+");
        System.out.println();

        // Step 5: Winner releases
        System.out.println("STEP 5 - P" + winner
            + " exits and sends RELEASE:");
        System.out.println();
        for (int member : quorums[winner]) {
            votedFor[member] = -1;
            messageCount++;
            System.out.println("  P" + member
                + " receives RELEASE -> clears vote");
        }

        System.out.println();

        // Step 6: Loser retries
        System.out.println("STEP 6 - P" + loser
            + " retries:");
        System.out.println();
        int loserVotes = 0;

        for (int member : quorums[loser]) {
            votedFor[member] = loser;
            loserVotes++;
            messageCount++;
            System.out.println("  P" + member
                + " sends REPLY to P" + loser);
        }

        System.out.println();
        System.out.println("  P" + loser
            + " has " + loserVotes
            + " votes -> can enter");
        System.out.println();
        System.out.println("  +----------------------------------+");
        System.out.println("  | P" + loser
            + " NOW ENTERS Critical Section   |");
        System.out.println("  +----------------------------------+");
        System.out.println();
        System.out.println("  P" + winner + " and P" + loser
            + " never in CS at same time.");
        System.out.println("  Mutual exclusion maintained.");
        System.out.println("  Total messages used: " + messageCount);
    }

    // ─────────────────────────────────────
    // MESSAGE COMPLEXITY
    // ─────────────────────────────────────
    static void printComplexity() {
        System.out.println();
        System.out.println("=========================================");
        System.out.println("  MESSAGE COMPLEXITY COMPARISON          ");
        System.out.println("=========================================");
        System.out.println();

        int lamport  = 3 * (N - 1);
        int ricart   = 2 * (N - 1);
        int maekawa  = (int)(3 * Math.sqrt(N));

        System.out.println("  With N = " + N + " processes:");
        System.out.println();
        System.out.println("  Centralized     :  3 messages");
        System.out.println("  Lamport         : "
            + lamport + " messages  [3(N-1)]");
        System.out.println("  Ricart-Agrawala : "
            + ricart  + " messages  [2(N-1)]");
        System.out.println("  Maekawa         : "
            + maekawa + " messages  [3*sqrt(N)]");
        System.out.println();
        System.out.println("  Maekawa saves "
            + (ricart - maekawa)
            + " messages vs Ricart-Agrawala.");
        System.out.println("  The saving grows as N increases.");
        System.out.println();
        System.out.println("  Advantage: Most message efficient.");
        System.out.println("  Only talks to sqrt(N) processes.");
        System.out.println("  Disadvantage: Deadlock possible.");
        System.out.println("  Extra messages needed to fix it.");
    }
}
