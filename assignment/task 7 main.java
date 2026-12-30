/*
 * CSA09 Programming in Java: Assignment 1, Q7
 * Override Behaviour and Use Polymorphism
 * Name: S.R. Ishwarya    Register Number: 1924260238    Java version: 17
 *
 * OVERRIDING  : a child class replaces a parent method with the same signature
 *               (calculateFee). The object's type decides at run time.
 * OVERLOADING : same method name with different parameters (calculateFee() and
 *               calculateFee(discountPercent)). The compiler decides.
 *
 * TRACE of patients[1].calculateFee(500)
 * 1. The compiler sees the reference type Patient and checks that
 *    calculateFee(double) exists there.
 * 2. At run time, patients[1] refers to a SeniorPatient object.
 * 3. The JVM looks for calculateFee(double) in SeniorPatient and finds it.
 * 4. SeniorPatient's version runs: 500 * 0.8 = 400.
 *
 * @Override : the compiler reports an error if the method does not really override.
 * final     : getId() cannot be overridden, so a patient's identity is safe.
 * equals()  : two Patient objects are equal if they have the same ID.
 * hashCode(): equal objects must give the same hash code, otherwise HashSet
 *             may store duplicate patients.
 * Note: the 20% senior discount is only sample data to show overriding.
 * double keeps this demonstration short; use BigDecimal for real billing.
 *
 * RUN: javac Q7.java   then   java Q7
 */
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

class Patient {
    private final String id;
    private final String name;

    Patient(String id, String name) {
        this.id = id;
        this.name = name;
    }

    final String getId() { return id; }
    String getName() { return name; }

    double calculateFee(double baseFee) { return baseFee; }

    // Overloaded method
    double calculateFee(double baseFee, double discountPercent) {
        return calculateFee(baseFee) * (100 - discountPercent) / 100;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Patient)) return false;
        return id.equals(((Patient) other).id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }
}

class SeniorPatient extends Patient {
    SeniorPatient(String id, String name) { super(id, name); }

    @Override
    double calculateFee(double baseFee) { return baseFee * 0.8; }
}

class EmergencyPatient extends Patient {
    EmergencyPatient(String id, String name) { super(id, name); }

    @Override
    double calculateFee(double baseFee) { return baseFee + 200; }
}

public class Q7 {
    public static void main(String[] args) {
        Patient[] patients = {
            new Patient("P01", "Arun"),
            new SeniorPatient("P02", "Lakshmi"),
            new EmergencyPatient("P03", "Ravi")
        };

        System.out.println("--- Runtime polymorphism ---");
        for (Patient p : patients) {
            System.out.println(p.getName() + ": Rs. " + p.calculateFee(500));
        }

        System.out.println("\n--- Compile-time overloading ---");
        System.out.println("Arun with 10% discount: Rs. " + patients[0].calculateFee(500, 10));

        System.out.println("\n--- equals and hashCode ---");
        Patient copy = new Patient("P01", "Arun");
        System.out.println("equals: " + patients[0].equals(copy));
        System.out.println("==    : " + (patients[0] == copy));
        Set<Patient> set = new HashSet<>();
        set.add(patients[0]);
        set.add(copy);
        System.out.println("Set size: " + set.size());
    }
}
