/*
 * CSA09 Programming in Java: Assignment 1, Q4
 * Design Classes, Objects and Constructors
 * Name: S.R. Ishwarya    Register Number: 1924260238    Java version: 17
 *
 * CLASSES (fields are private and final, except Bill.paid)
 * Person      : id, name
 * Patient     : extends Person; age
 * Doctor      : extends Person; specialisation, fee
 * Appointment : token, patient, doctor
 * Bill        : appointment, paid
 *
 * RELATIONSHIPS
 * Patient IS-A Person, Doctor IS-A Person (inheritance)
 * Appointment HAS-A Patient and HAS-A Doctor (association)
 * Bill HAS-A Appointment (association)
 *
 * CONSTRUCTORS
 * Overloading : Patient and Doctor each have two constructors
 * this(...)   : one constructor calls another in the same class
 * this.field  : separates a field from a parameter with the same name
 * super(...)  : passes id and name to the Person constructor
 *
 * INVALID STATES are prevented because every constructor checks its values and
 * throws IllegalArgumentException, so a wrong object is never created.
 * Private fields stop other classes from changing values directly.
 *
 * RUN: javac Q4.java   then   java Q4
 */
import java.math.BigDecimal;

class Person {
    private final String id;
    private final String name;

    Person(String id, String name) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("blank ID");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("blank name");
        this.id = id;
        this.name = name;
    }

    String getId() { return id; }
    String getName() { return name; }
}

class Patient extends Person {
    private final int age;

    Patient(String id, String name, int age) {
        super(id, name);
        if (age < 0 || age > 120) throw new IllegalArgumentException("invalid age " + age);
        this.age = age;
    }

    // Newborn: age not given, so it is 0
    Patient(String id, String name) {
        this(id, name, 0);
    }

    int getAge() { return age; }
}

class Doctor extends Person {
    private final String specialisation;
    private final BigDecimal fee;

    Doctor(String id, String name, String specialisation, BigDecimal fee) {
        super(id, name);
        if (specialisation == null || specialisation.isBlank())
            throw new IllegalArgumentException("blank specialisation");
        if (fee == null || fee.signum() < 0) throw new IllegalArgumentException("negative fee");
        this.specialisation = specialisation;
        this.fee = fee;
    }

    // Default: general doctor with a fee of 300
    Doctor(String id, String name) {
        this(id, name, "General", new BigDecimal("300"));
    }

    String getSpecialisation() { return specialisation; }
    BigDecimal getFee() { return fee; }
}

class Appointment {
    private final int token;
    private final Patient patient;
    private final Doctor doctor;

    Appointment(int token, Patient patient, Doctor doctor) {
        if (token <= 0) throw new IllegalArgumentException("invalid token");
        if (patient == null || doctor == null)
            throw new IllegalArgumentException("patient and doctor are required");
        this.token = token;
        this.patient = patient;
        this.doctor = doctor;
    }

    int getToken() { return token; }
    Patient getPatient() { return patient; }
    Doctor getDoctor() { return doctor; }
}

class Bill {
    private final Appointment appointment;
    private boolean paid;

    Bill(Appointment appointment) {
        if (appointment == null) throw new IllegalArgumentException("appointment is required");
        this.appointment = appointment;
    }

    BigDecimal getAmount() { return appointment.getDoctor().getFee(); }

    void pay() {
        if (paid) throw new IllegalStateException("bill already paid");
        paid = true;
    }

    void print() {
        System.out.println("Token " + appointment.getToken() + ": "
                + appointment.getPatient().getName() + " with "
                + appointment.getDoctor().getName() + ", Rs. " + getAmount()
                + (paid ? " (paid)" : " (pending)"));
    }
}

public class Q4 {
    public static void main(String[] args) {
        // Object creation
        Patient p1 = new Patient("P01", "Arun", 30);
        Patient p2 = new Patient("P02", "Baby Anu");
        Doctor d1 = new Doctor("D01", "Dr. Kumar");
        Doctor d2 = new Doctor("D02", "Dr. Meena", "Cardiology", new BigDecimal("500"));

        Bill b1 = new Bill(new Appointment(1, p1, d2));
        Bill b2 = new Bill(new Appointment(2, p2, d1));
        b1.pay();
        b1.print();
        b2.print();

        // Invalid objects are rejected
        try {
            new Patient("P03", "Mani", 150);
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
        try {
            new Doctor("D03", "Dr. Ravi", "Skin", new BigDecimal("-100"));
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
        try {
            b1.pay();
        } catch (IllegalStateException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
    }
}
