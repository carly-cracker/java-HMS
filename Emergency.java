public class Emergency extends Patient{
    private final int severity;

    public Emergency (int id, String name, String condition, int severity) {
        super(id, name, condition);
        if (severity < 1 || severity > 5) throw new IllegalArgumentException("Severity must be between 1 and 5");
        this.severity = severity;
    }

    public int getSeverity(){return severity;}

    @Override public String getCategory() {return "Emergency";}
    @Override public String getAdmissionInfo() {
        return "Admitted to emergency department with severity level " + severity + "/5";
    }
}