/*
 * CSA09 Programming in Java: Assignment 1, Q3
 * Develop the Decision and Iteration Logic
 * Name: S.R. Ishwarya    Register Number: 1924260238    Java version: 17
 *
 * PSEUDOCODE (a): Allocate the next available slot
 * ALGORITHM AllocateSlot(booked, patientID)
 * BEGIN
 *     IF patientID is blank THEN
 *         RETURN -1
 *     END IF
 *     FOR i <- 0 TO length(booked) - 1 DO
 *         IF booked[i] is not empty THEN
 *             CONTINUE
 *         END IF
 *         booked[i] <- patientID
 *         RETURN i
 *     END FOR
 *     RETURN -1                      // no slot available
 * END
 *
 * PSEUDOCODE (b): Select the next patient
 * ALGORITHM SelectNext(priority, count)
 * BEGIN
 *     IF count = 0 THEN
 *         RETURN -1                  // queue is empty
 *     END IF
 *     best <- 0
 *     FOR i <- 1 TO count - 1 DO
 *         IF priority[best] = 1 THEN
 *             BREAK                  // nothing can beat an emergency
 *         END IF
 *         IF priority[i] < priority[best] THEN
 *             best <- i
 *         END IF
 *     END FOR
 *     RETURN best
 * END
 *
 * PRIORITY RULES: 1 emergency, 2 senior citizen (60+), 3 appointment,
 * 4 walk-in. Equal priority: the earlier arrival is served first.
 * BOUNDARY CASES: blank ID, no slots, all slots full, empty queue, one patient.
 * NO SLOT: return -1; the patient is told to wait as a walk-in or choose another day.
 * TERMINATION: each loop counter increases by 1 up to a fixed limit, and the
 * serving loop removes one patient each time, so all loops end.
 *
 * STATEMENTS
 * if-else  : checks conditions such as a blank ID or an empty queue
 * switch   : turns a priority number into its name
 * continue : skips a booked slot and checks the next one
 * break    : stops searching once an emergency is found
 * return   : leaves the method with the result
 *
 * RUN: javac Q3.java   then   java Q3
 */
public class Q3 {

    static int allocateSlot(String[] booked, String id) {
        if (id == null || id.isBlank()) return -1;
        for (int i = 0; i < booked.length; i++) {
            if (booked[i] != null) continue;
            booked[i] = id;
            return i;
        }
        return -1;
    }

    static int selectNext(int[] priority, int count) {
        if (count == 0) return -1;
        int best = 0;
        for (int i = 1; i < count; i++) {
            if (priority[best] == 1) break;
            if (priority[i] < priority[best]) best = i;
        }
        return best;
    }

    static String priorityName(int p) {
        switch (p) {
            case 1: return "Emergency";
            case 2: return "Senior citizen";
            case 3: return "Appointment";
            default: return "Walk-in";
        }
    }

    public static void main(String[] args) {
        System.out.println("--- Slot allocation ---");
        String[] slots = { "09:00", "09:30", "10:00" };
        String[] booked = new String[slots.length];
        for (String id : new String[] { "P01", "P02", "", "P03", "P04" }) {
            int s = allocateSlot(booked, id);
            if (s == -1) {
                System.out.println("[" + id + "] no slot allocated");
            } else {
                System.out.println("[" + id + "] allocated " + slots[s]);
            }
        }

        System.out.println("\n--- Queue order ---");
        String[] ids = { "P01", "P02", "P03", "P04", "P05" };
        int[] priority = { 4, 2, 3, 1, 2 };
        int count = ids.length;
        while (count > 0) {
            int b = selectNext(priority, count);
            System.out.println(ids[b] + " - " + priorityName(priority[b]));
            for (int i = b; i < count - 1; i++) {   // shift to keep arrival order
                ids[i] = ids[i + 1];
                priority[i] = priority[i + 1];
            }
            count--;
        }
        System.out.println("Next from empty queue: " + selectNext(priority, count));
    }
}
