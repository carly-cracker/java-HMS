public class Inpatient extends Patient{
    private final String ward;
    private final int daysAdmitted; //will fix to subtract from the day he was admitted to the day he was discharged

    public Inpatient(int id, String name, String condition, String ward, int daysAdmitted) {
        super(id, name, condition);
        if (daysAdmitted < 1) throw new IllegalArgumentException("Inpatient must stay at least 1 day");
        this.ward = ward;
        this.daysAdmitted = daysAdmitted;
    }

    public String getWard() { return ward; }
    public int getDaysAdmitted() { return daysAdmitted; }

    @Override public String getCategory() { return "Inpatient"; }
    @Override public String getAdmissionInfo() {
         return "Admitted to ward " + ward + " ward for" + daysAdmitted + " days";
    }
}