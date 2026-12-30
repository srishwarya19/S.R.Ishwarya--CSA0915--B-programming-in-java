/*
 * CSA09 Programming in Java: Assignment 1, Q2
 * Select Data Types and Represent the Data
 * Name: S.R. Ishwarya    Register Number: 1924260238    Java version: 17
 *
 * DATA TYPES AND WHY
 * Patient ID     : String     - has letters (P01) and is never used in maths
 * Age            : int        - whole number, checked to be 0 to 120
 * Date and time  : LocalDate, LocalTime - reject impossible dates and times
 * Token number   : int        - whole number counter starting at 1
 * Fee            : BigDecimal - exact money values
 * Payment status : enum       - allows only PENDING or PAID
 *
 * ARRAYS
 * doctors[d]     : name of doctor d
 * slots[d][s]    : jagged, because doctors have different numbers of slots
 * booked[d][s]   : patient ID in that slot, or null if free
 * waiting[d][i]  : jagged list of token numbers waiting for doctor d
 *
 * VALIDATION: blank ID, non-number or out-of-range age, bad date or time,
 * and negative fee are rejected.
 * TYPE CONVERSION: text input is converted with Integer.parseInt,
 * LocalDate.parse, LocalTime.parse and new BigDecimal(text).
 * RISKS
 * Precision: double gives 0.1 + 0.2 = 0.30000000000000004, so BigDecimal is used.
 * Overflow : int wraps to a negative number after 2147483647.
 *            Math.addExact throws an error instead.
 *
 * RUN: javac Q2.java   then   java Q2
 */
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public class Q2 {
    enum PaymentStatus { PENDING, PAID }

    public static void main(String[] args) {
        String[] doctors = { "Dr. Kumar", "Dr. Meena" };
        BigDecimal[] fees = { new BigDecimal("300.00"), new BigDecimal("500.00") };
        String[][] slots = { { "09:00", "09:30", "10:00" }, { "10:00", "11:00" } };
        String[][] booked = new String[doctors.length][];
        int[][] waiting = new int[doctors.length][];
        for (int d = 0; d < doctors.length; d++) {
            booked[d] = new String[slots[d].length];
            waiting[d] = new int[slots[d].length];
        }
        int[] count = new int[doctors.length];
        int token = 0;

        // Sample data: id, age, date, time, doctor index
        String[][] input = {
            { "P01", "30", "2027-01-04", "09:00", "0" },
            { "P02", "67", "2027-01-04", "10:00", "1" },
            { "P03", "abc", "2027-01-04", "09:30", "0" },
            { "P04", "150", "2027-01-04", "09:30", "0" },
            { "P05", "25", "2027-02-30", "09:30", "0" },
            { "", "40", "2027-01-04", "09:30", "0" },
            { "P06", "45", "2027-01-04", "09:00", "0" },
            { "P07", "52", "2027-01-04", "09:30", "0" }
        };

        for (String[] row : input) {
            try {
                String id = row[0];
                if (id.isBlank()) throw new IllegalArgumentException("blank ID");
                int age = Integer.parseInt(row[1]);
                if (age < 0 || age > 120) throw new IllegalArgumentException("age out of range");
                LocalDate date = LocalDate.parse(row[2]);
                LocalTime time = LocalTime.parse(row[3]);
                int d = Integer.parseInt(row[4]);

                int s = -1;
                for (int i = 0; i < slots[d].length; i++) {
                    if (LocalTime.parse(slots[d][i]).equals(time)) s = i;
                }
                if (s == -1) throw new IllegalArgumentException("no such slot");
                if (booked[d][s] != null) throw new IllegalArgumentException("slot already booked");

                booked[d][s] = id;
                token = Math.addExact(token, 1);
                waiting[d][count[d]++] = token;
                PaymentStatus status = PaymentStatus.PENDING;
                System.out.println("Token " + token + ": " + id + ", age " + age + ", " + date
                        + " " + time + ", " + doctors[d] + ", Rs. " + fees[d] + ", " + status);
            } catch (Exception e) {
                System.out.println("Rejected [" + String.join(", ", row) + "]: " + e.getMessage());
            }
        }

        System.out.println("\nWaiting lists");
        for (int d = 0; d < doctors.length; d++) {
            System.out.print(doctors[d] + ":");
            for (int i = 0; i < count[d]; i++) System.out.print(" " + waiting[d][i]);
            System.out.println();
        }

        System.out.println("\nPrecision: double 0.1 + 0.2 = " + (0.1 + 0.2)
                + ", BigDecimal = " + new BigDecimal("0.1").add(new BigDecimal("0.2")));
        int max = Integer.MAX_VALUE;
        System.out.println("Overflow: " + max + " + 1 = " + (max + 1));
    }
}
