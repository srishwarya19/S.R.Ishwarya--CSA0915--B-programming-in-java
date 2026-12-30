/*
 * CSA09 Programming in Java: Assignment 1 (CO1), Q1
 * Community Health-Centre Appointment and Queue Management System
 * Name: S.R. Ishwarya    Register Number: 1924260238    Java version: 17
 *
 * INPUTS : patient ID, name, age, emergency status, specialisation, time slot
 * OUTPUTS: token number, rejections, serving order, bill, daily summary
 *
 * CLASSES: Patient (details, priority), Doctor (fee, booked slots),
 * Appointment (one visit), TokenGenerator (unique tokens),
 * QueueManager (serving order), Bill (amount), HealthCentre (coordination)
 *
 * ENTITIES: Patient, Doctor, Appointment, Bill
 * ATTRIBUTES (examples): token number, age, fee
 * OPERATIONS (examples): register, bookSlot, getAmount
 *
 * ASSUMPTIONS
 * - Tokens start at 1 and are not reused in a day; rejected records get none.
 * - A second booking for the same doctor and slot is rejected.
 * - An emergency goes to the front of the waiting queue.
 * - Priority: emergency, senior (60+), appointment, walk-in.
 * - No senior discount. One run is one day at one branch.
 *
 * RUN: javac Main.java   then   java Main
 */
import java.util.HashSet;
import java.util.PriorityQueue;
import java.util.Set;

/** Entity: a person visiting the health centre. Holds personal details only. */
class Patient {
    private final String id;
    private final String name;
    private final int age;
    private final boolean emergency;
    private final boolean hasAppointment;

    public Patient(String id, String name, int age, boolean emergency, boolean hasAppointment) {
        if (id == null || id.trim().isEmpty()) throw new IllegalArgumentException("Patient ID is blank");
        if (age < 0 || age > 120) throw new IllegalArgumentException("Invalid age: " + age);
        this.id = id;
        this.name = name;
        this.age = age;
        this.emergency = emergency;
        this.hasAppointment = hasAppointment;
    }

    public String getId() { return id; }
    public String getName() { return name; }

    /** Smaller number means served earlier. */
    public int getPriority() {
        if (emergency) return 1;
        if (age >= 60) return 2;
        if (hasAppointment) return 3;
        return 4;
    }
}

/** Entity: a doctor with a specialisation, fee and booked time slots. */
class Doctor {
    private final String name;
    private final String specialisation;
    private final double fee;
    private final Set<String> bookedSlots = new HashSet<>();

    public Doctor(String name, String specialisation, double fee) {
        if (fee < 0) throw new IllegalArgumentException("Fee cannot be negative");
        this.name = name;
        this.specialisation = specialisation;
        this.fee = fee;
    }

    /** Returns false if the slot is already taken (appointment conflict). */
    public boolean bookSlot(String slot) { return bookedSlots.add(slot); }

    public String getName() { return name; }
    public String getSpecialisation() { return specialisation; }
    public double getFee() { return fee; }
}

/** Entity: links one patient to one doctor with a token and an optional time slot. */
class Appointment {
    private final int token;
    private final Patient patient;
    private final Doctor doctor;
    private final String slot;

    public Appointment(int token, Patient patient, Doctor doctor, String slot) {
        this.token = token;
        this.patient = patient;
        this.doctor = doctor;
        this.slot = slot;
    }

    public int getToken() { return token; }
    public Patient getPatient() { return patient; }
    public Doctor getDoctor() { return doctor; }
    public String getSlot() { return slot; }
}

/** Gives each visit a unique token number for the day. */
class TokenGenerator {
    private int last = 0;

    public int next() { return ++last; }
}

/** Orders waiting patients by priority, then by token number. */
class QueueManager {
    private final PriorityQueue<Appointment> queue = new PriorityQueue<>((a, b) -> {
        int result = Integer.compare(a.getPatient().getPriority(), b.getPatient().getPriority());
        return result != 0 ? result : Integer.compare(a.getToken(), b.getToken());
    });

    public void add(Appointment appointment) { queue.add(appointment); }

    public Appointment next() { return queue.poll(); }
}

/** Calculates the amount payable for one visit. */
class Bill {
    private final Appointment appointment;

    public Bill(Appointment appointment) { this.appointment = appointment; }

    public double getAmount() { return appointment.getDoctor().getFee(); }
}

/** Coordinates registration, booking, the queue, billing and the daily summary. */
class HealthCentre {
    private final Set<String> patientIds = new HashSet<>();
    private final TokenGenerator tokens = new TokenGenerator();
    private final QueueManager queue = new QueueManager();
    private int served = 0;
    private double collection = 0;

    public void register(Patient patient, Doctor doctor, String slot) {
        if (patientIds.contains(patient.getId())) {
            System.out.println("Rejected " + patient.getName() + ": duplicate ID " + patient.getId());
            return;
        }
        if (!slot.equals("-") && !doctor.bookSlot(slot)) {
            System.out.println("Rejected " + patient.getName() + ": " + doctor.getName()
                    + " is already booked at " + slot);
            return;
        }
        patientIds.add(patient.getId());
        Appointment appointment = new Appointment(tokens.next(), patient, doctor, slot);
        queue.add(appointment);
        System.out.println("Token " + appointment.getToken() + " -> " + patient.getName()
                + " (" + doctor.getSpecialisation() + ")");
    }

    public void serveAll() {
        Appointment a;
        while ((a = queue.next()) != null) {
            double amount = new Bill(a).getAmount();
            served++;
            collection += amount;
            System.out.printf("Serving token %d: %s, priority %d, bill Rs. %.2f%n",
                    a.getToken(), a.getPatient().getName(), a.getPatient().getPriority(), amount);
        }
    }

    public void printSummary() {
        System.out.println("Patients served : " + served);
        System.out.printf("Total collection: Rs. %.2f%n", collection);
    }
}

public class Main {
    public static void main(String[] args) {
        Doctor general = new Doctor("Dr. Kumar", "General", 300);
        Doctor heart = new Doctor("Dr. Meena", "Cardiology", 500);
        HealthCentre centre = new HealthCentre();

        System.out.println("--- Registration ---");
        String[] lines = {
            "P01,Arun,30,false,General,-",
            "P02,Lakshmi,67,false,General,-",
            "P03,Divya,25,false,Cardiology,10:00",
            "P04,Ravi,45,true,Cardiology,-",
            "P05,Sneha,35,false,Cardiology,10:00",
            "P01,Kiran,22,false,General,-",
            "P06,Mani,150,false,General,-",
        };
        for (String line : lines) {
            String[] f = line.split(",");
            try {
                Patient p = new Patient(f[0], f[1], Integer.parseInt(f[2]),
                        Boolean.parseBoolean(f[3]), !f[5].equals("-"));
                centre.register(p, f[4].equals("Cardiology") ? heart : general, f[5]);
            } catch (IllegalArgumentException e) {
                System.out.println("Rejected " + f[1] + ": " + e.getMessage());
            }
        }

        System.out.println("\n--- Consultation Queue ---");
        centre.serveAll();

        System.out.println("\n--- Daily Summary ---");
        centre.printSummary();
    }
}
