/** Visits, is treated and goes home the same day. */
public class Outpatient extends Patient {

    public Outpatient(int id, String name, String condition) {
        super(id, name, condition);
    }

    @Override public String getCategory() { return "Outpatient"; }
    @Override public String getAdmissionInfo() { return "Day visit (no admission)"; }
}