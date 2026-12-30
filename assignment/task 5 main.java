/*
 * CSA09 Programming in Java: Assignment 1, Q5
 * Apply static Members and Object Life Cycle
 * Name: S.R. Ishwarya    Register Number: 1924260238    Java version: 17
 *
 * STATIC (belongs to the class, one shared copy)
 * lastToken, registeredCount, nextToken(), getRegisteredCount()
 *
 * INSTANCE (belongs to each object)
 * patient name and token; each branch's own token and patient count
 *
 * LIMITATION WITH TWO BRANCHES
 * Static values are shared by all objects in one running program. If two
 * branches run in it, their tokens mix (Branch A gets 1, Branch B gets 2) and
 * the count is only a combined total. If two threads register at the same
 * time, ++ is not safe and tokens may repeat. If the branches run as separate
 * programs, each has its own static copy, so token numbers repeat across them.
 * FIX: keep the counters as instance fields of a Branch object and identify a
 * token by branch code and number, for example A-1. Use synchronized methods
 * for threads. Separate programs would need a shared database.
 *
 * REFERENCES AND LIFETIME
 * "new" creates an object on the heap and the variable holds a reference to it.
 * Two variables can refer to the same object. The object lives while it is
 * reachable. When no reference can reach it, it is eligible for garbage
 * collection. The JVM decides when to collect it; System.gc() is only a request.
 *
 * RUN: javac Q5.java   then   java Q5
 */
class Patient {
    private static int lastToken = 0;
    private static int registeredCount = 0;

    private final String name;
    private final int token;

    Patient(String name) {
        this.name = name;
        this.token = nextToken();
        registeredCount++;
    }

    private static int nextToken() { return ++lastToken; }
    static int getRegisteredCount() { return registeredCount; }

    String getName() { return name; }
    int getToken() { return token; }
}

class Branch {
    private final String code;
    private int lastToken = 0;   // one counter for each branch

    Branch(String code) { this.code = code; }

    synchronized String register() { return code + "-" + (++lastToken); }
}

public class Q5 {
    public static void main(String[] args) {
        System.out.println("--- Static counter shared by both branches ---");
        Patient a = new Patient("Arun");     // at branch A
        Patient b = new Patient("Divya");    // at branch B
        System.out.println(a.getName() + " token " + a.getToken());
        System.out.println(b.getName() + " token " + b.getToken());
        System.out.println("Registered (both branches): " + Patient.getRegisteredCount());

        System.out.println("\n--- Separate counter for each branch ---");
        Branch first = new Branch("A");
        Branch second = new Branch("B");
        System.out.println(first.register());
        System.out.println(second.register());
        System.out.println(first.register());

        System.out.println("\n--- References and garbage collection ---");
        Patient same = a;                    // two references, one object
        a = null;
        System.out.println("Still reachable: " + same.getName());
        same = null;                         // Arun's object is now eligible for GC
        System.out.println("Static count is unchanged: " + Patient.getRegisteredCount());
    }
}
