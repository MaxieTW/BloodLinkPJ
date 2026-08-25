package bloodlink.model;

/**
 * Abstract base for anyone in the system tied to an identity.
 * Donor and Patient both extend this — the inheritance hierarchy required
 * by the project brief. Each subclass MUST implement getSummary(), which is
 * where runtime polymorphism shows up (a List<Person> printed via toString()
 * will show different output per actual object type).
 */
public abstract class Person {

    private final String id;
    private String name;
    private String contactNumber;

    protected Person(String id, String name, String contactNumber) {
        this.id = id;
        this.name = name;
        this.contactNumber = contactNumber;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    /** Each subclass describes itself differently — this is the polymorphic hook. */
    public abstract String getSummary();

    @Override
    public String toString() {
        return getSummary();
    }
}
