public abstract class Patient {
    //creating data with private final so that other classes cannot have write access to the patients 'encapsulation'
    private final int id;
    private final String name;
    private final String condition;

    protected Patient(int id, String name, String condition) {
        if (id <= 0) { throw new IllegalArgumentException("Patient ID must be positive"); }
        if (name == null || name.isBlank()) { throw new IllegalArgumentException("Patient name cannot be null or blank"); }
        this.id = id;
        this.name = name;
        this.condition = condition;
       }

    //using getters to allow other classes to read the data but not write to it
    public int getId(){return id;}
    public String getName(){return name;}
    public String getCondition(){return condition;}

    // Each category must say what it is and how it is admitted
    public abstract String getCategory();
    public abstract String getAdmissionInfo();


    @Override 
    public String toString() {
        return "patient# " + id + " " + name + " (" + condition + ") [" + getCategory() + "]";
    }
}
