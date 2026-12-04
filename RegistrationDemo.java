import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Stress test: 8 threads register patients at once. Every ID must be unique. */
public class RegistrationDemo {
    public static void main(String[] args) throws InterruptedException {
        PatientRepository repo = new PatientRepository();
        Set<Integer> seen = ConcurrentHashMap.newKeySet();
        List<Thread> threads = new ArrayList<>();

        for (int t = 0; t < 8; t++) {
            threads.add(new Thread(() -> {
                for (int j = 0; j < 1000; j++) {
                    Patient p = switch (j % 3) {
                        case 0 -> repo.registerOutpatient("P", "Fever");
                        case 1 -> repo.registerInpatient("P", "Fever", "General", 2);
                        default -> repo.registerEmergency("P", "Fever", 3);
                    };
                    seen.add(p.getId());
                }
            }));
        }
        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();

        System.out.println("Registered:       " + repo.size() + " (should be 8000)");
        System.out.println("Unique IDs:       " + seen.size() + " (should be 8000)");
        System.out.println("Outpatients:      " + repo.countByCategory("Outpatient"));
        System.out.println("Inpatients:       " + repo.countByCategory("Inpatient"));
        System.out.println("Emergency:        " + repo.countByCategory("Emergency"));
    }
}