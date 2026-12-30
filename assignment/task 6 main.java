/*
 * CSA09 Programming in Java: Assignment 1, Q6
 * Build an Inheritance Hierarchy
 * Name: S.R. Ishwarya    Register Number: 1924260238    Java version: 17
 *
 * UML CLASS DIAGRAM
 *
 *                 +----------------------------+
 *                 |          Patient           |
 *                 +----------------------------+
 *                 | - id : String              |
 *                 | - name : String            |
 *                 | - age : int                |
 *                 +----------------------------+
 *                 | + priority() : int         |
 *                 | + details() : String       |
 *                 +----------------------------+
 *                               ^
 *                               |  (extends)
 *        +----------------------+----------------------+
 *        |                      |                      |
 * +----------------+  +--------------------+  +------------------+
 * | WalkInPatient  |  | AppointmentPatient |  | EmergencyPatient |
 * +----------------+  +--------------------+  +------------------+
 * |                |  | - slot : String    |  | - reason : String|
 * +----------------+  +--------------------+  +------------------+
 * | + priority()   |  | + priority()       |  | + priority()     |
 * |                |  | + details()        |  | + details()      |
 * +----------------+  +--------------------+  +------------------+
 *
 * CONSTRUCTOR ORDER: super(...) is the first statement, so the Patient
 * constructor runs first and then the child constructor.
 * super.details() reuses the parent method and adds the child's own field.
 *
 * INHERITANCE OR COMPOSITION?
 * Inheritance suits this prototype: each category IS-A Patient, shares id, name
 * and age, and has its own field or priority.
 * Its weakness: an object cannot change its class. If a walk-in patient becomes
 * an emergency, a new object is needed. It can also lead to many subclasses
 * when categories combine.
 * Composition (Patient HAS-A PriorityRule) is better for a growing system,
 * because the rule can be changed or added without new patient classes.
 *
 * RUN: javac Q6.java   then   java Q6
 */
class Patient {
    private final String id;
    private final String name;
    private final int age;

    Patient(String id, String name, int age) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("blank ID");
        if (age < 0 || age > 120) throw new IllegalArgumentException("invalid age");
        this.id = id;
        this.name = name;
        this.age = age;
        System.out.println("  Patient constructor: " + name);
    }

    int priority() { return age >= 60 ? 2 : 4; }
    String details() { return id + " " + name + ", age " + age; }
}

class WalkInPatient extends Patient {
    WalkInPatient(String id, String name, int age) {
        super(id, name, age);
        System.out.println("  WalkInPatient constructor");
    }

    @Override
    int priority() { return super.priority(); }   // senior 2, others 4
}

class AppointmentPatient extends Patient {
    private final String slot;

    AppointmentPatient(String id, String name, int age, String slot) {
        super(id, name, age);
        this.slot = slot;
        System.out.println("  AppointmentPatient constructor");
    }

    @Override
    int priority() { return Math.min(super.priority(), 3); }   // senior 2, others 3

    @Override
    String details() { return super.details() + ", slot " + slot; }
}

class EmergencyPatient extends Patient {
    private final String reason;

    EmergencyPatient(String id, String name, int age, String reason) {
        super(id, name, age);
        this.reason = reason;
        System.out.println("  EmergencyPatient constructor");
    }

    @Override
    int priority() { return 1; }

    @Override
    String details() { return super.details() + ", reason: " + reason; }
}

public class Q6 {
    public static void main(String[] args) {
        System.out.println("--- Constructor order ---");
        Patient[] patients = {
            new WalkInPatient("P01", "Arun", 30),
            new AppointmentPatient("P02", "Divya", 25, "10:00"),
            new EmergencyPatient("P03", "Ravi", 45, "chest pain"),
            new WalkInPatient("P04", "Lakshmi", 67)
        };

        System.out.println("\n--- Patient details and priority ---");
        for (Patient p : patients) {
            System.out.println(p.details() + " -> priority " + p.priority());
        }
    }
}
