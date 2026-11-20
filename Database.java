import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * All MySQL access lives here. The concurrency classes stay unchanged apart from
 * one-line calls into this class, always made OUTSIDE any lock so a slow query
 * never holds up other threads.
 */
public class Database {
    // Credentials come from environment variables so the password never lands in Git.
    private static final String URL      = env("DB_URL", "jdbc:mysql://localhost:3306/hospital_db");
    private static final String USER     = env("DB_USER", "root");
    private static final String PASSWORD = env("DB_PASSWORD", "");

    private static String env(String key, String fallback) {
        String v = System.getenv(key);
        return (v == null || v.isEmpty()) ? fallback : v;
    }

    // One short-lived connection per call: simple and thread-safe (connections are never shared).
    private static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /** Call once at startup: checks the connection and wipes old data so every run is clean. */
    public static boolean init() {
        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.executeUpdate("DELETE FROM dispense_log");
            s.executeUpdate("DELETE FROM doctor_notes");
            s.executeUpdate("DELETE FROM lab_results");
            s.executeUpdate("DELETE FROM vitals");
            s.executeUpdate("DELETE FROM medicine_stock");
            s.executeUpdate("DELETE FROM patients");
            System.out.println("MySQL connected: " + URL);
            return true;
        } catch (SQLException e) {
            System.out.println("MySQL NOT available (" + e.getMessage() + ") - running in memory only");
            return false;
        }
    }

    public static void savePatient(Patient p) {
        run("INSERT INTO patients (id, name, `condition`) VALUES (?, ?, ?)",
            p.getId(), p.getName(), p.getCondition());
    }

    public static void saveVitals(int patientId, int temperature, int heartRate) {
        run("INSERT INTO vitals (patient_id, temperature, heart_rate) VALUES (?, ?, ?)",
            patientId, temperature, heartRate);
    }

    public static void saveLabResult(int patientId, String testName, String outcome) {
        run("INSERT INTO lab_results (patient_id, test_name, outcome) VALUES (?, ?, ?)",
            patientId, testName, outcome);
    }

    public static void saveNote(int patientId, String doctor, String note) {
        run("INSERT INTO doctor_notes (patient_id, doctor, note) VALUES (?, ?, ?)",
            patientId, doctor, note);
    }

    public static void logDispense(int patientId, String medicine, int quantity, String pharmacist) {
        run("INSERT INTO dispense_log (patient_id, medicine, quantity, pharmacist) VALUES (?, ?, ?, ?)",
            patientId, medicine, quantity, pharmacist);
    }

    /** Writes the stock level (insert or update). Call at start and again at the end. */
    public static void saveStock(String medicine, int quantity) {
        run("INSERT INTO medicine_stock (medicine, quantity) VALUES (?, ?) "
          + "ON DUPLICATE KEY UPDATE quantity = VALUES(quantity)", medicine, quantity);
    }

    // Shared helper: runs one parameterised statement. Errors are printed, never thrown,
    // so a database hiccup cannot kill a nurse/doctor/pharmacist thread.
    private static void run(String sql, Object... params) {
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("DB error: " + e.getMessage());
        }
    }
}