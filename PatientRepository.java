import java.util.Collection;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class PatientRepository {
    private final ConcurrentHashMap<Integer, PatientRecord> records = new ConcurrentHashMap<>();
    private final AtomicInteger idGenerator = new AtomicInteger (1);

    //Allocates a patient number nobody else has been given (safe across threads).
    public int generateId() {
        return idGenerator.getAndIncrement();
    }

    public PatientRecord register(Patient patient){
        PatientRecord record = new PatientRecord(patient);
        if (records.putIfAbsent(patient.getId(), record) != null) {
            throw new IllegalArgumentException("Patient with ID " + patient.getId() + " already exists");
        }
        idGenerator.accumulateAndGet(patient.getId()  + 1 , Math::max); // Ensure the ID generator is at least as high as the new patient's ID
        return record;
    }

    // Convenience methods: the repository assigns the ID, so it is unique by construction
    public Patient registerOutpatient(String name, String condition) {
        Patient p = new Outpatient(generateId(), name, condition);
        register(p);
        return p;
    }

    public Patient registerInpatient(String name, String condition, String ward, int days) {
        Patient p = new Inpatient(generateId(), name, condition, ward, days);
        register(p);
        return p;
    }

    public Patient registerEmergency(String name, String condition, int severity) {
        Patient p = new Emergency(generateId(), name, condition, severity);
        register(p);
        return p;
    }

    public PatientRecord get(int id) {
        return records.get(id);
    }

    public int size() {
        return records.size();
    }

    public Collection<PatientRecord> all() {
        return records.values();
    }

    // How many registered patients are in the given category, e.g. "Inpatient". 
    public long countByCategory(String category) {
        return records.values().stream()
                .filter(r -> r.getPatient().getCategory().equals(category))
                .count();
    }
}