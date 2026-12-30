/*
 * CSA09 Programming in Java: Assignment 1, Q8
 * Introduce Abstraction and Interfaces
 * Name: S.R. Ishwarya    Register Number: 1924260238    Java version: 17
 *
 * ABSTRACT CLASS: Patient
 * Every patient has a name, but there is no "plain" patient without a category.
 * So Patient holds the shared field and leaves priority() to the child classes.
 *
 * INTERFACES (abilities that a class can choose)
 * Payable    : anything that has an amount to pay
 * Notifiable : anything that can receive a message
 *
 * MULTIPLE INTERFACES: a class extends only one class but can implement many.
 * RegularPatient implements Payable and Notifiable. EmergencyPatient is only
 * Payable here (sample rule: no SMS is sent while the patient is being treated).
 *
 * DEFAULT METHOD: Payable.receipt() gives the same receipt format to all
 * payable classes, so they need not repeat it.
 * STATIC METHOD : Notifiable.isValidPhone() is a helper that needs no object.
 *
 * RUN: javac Q8.java   then   java Q8
 */
interface Payable {
    double amount();

    default String receipt() { return "Amount payable: Rs. " + amount(); }
}

interface Notifiable {
    void notifyUser(String message);

    static boolean isValidPhone(String phone) {
        return phone != null && phone.matches("[0-9]{10}");
    }
}

abstract class Patient {
    private final String name;

    Patient(String name) { this.name = name; }

    String getName() { return name; }

    abstract int priority();
}

class RegularPatient extends Patient implements Payable, Notifiable {
    private final String phone;

    RegularPatient(String name, String phone) {
        super(name);
        if (!Notifiable.isValidPhone(phone)) throw new IllegalArgumentException("invalid phone");
        this.phone = phone;
    }

    @Override
    int priority() { return 4; }

    @Override
    public double amount() { return 300; }

    @Override
    public void notifyUser(String message) {
        System.out.println("SMS to " + phone + ": " + message);
    }
}

class EmergencyPatient extends Patient implements Payable {
    EmergencyPatient(String name) { super(name); }

    @Override
    int priority() { return 1; }

    @Override
    public double amount() { return 500; }
}

public class Q8 {
    public static void main(String[] args) {
        Patient[] patients = {
            new RegularPatient("Arun", "9000000001"),
            new EmergencyPatient("Ravi")
        };

        for (Patient p : patients) {
            System.out.println(p.getName() + ", priority " + p.priority());
            if (p instanceof Payable) {
                System.out.println("  " + ((Payable) p).receipt());
            }
            if (p instanceof Notifiable) {
                ((Notifiable) p).notifyUser("Your token is ready");
            }
        }

        try {
            new RegularPatient("Mani", "123");
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
    }
}
