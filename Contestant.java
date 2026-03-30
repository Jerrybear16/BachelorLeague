public class Contestant {
    private String name;
    private int id;
    private boolean active;
    private boolean rose;

    public Contestant(String name, int id, boolean active) {
        this.name = name;
        this.id = id;
        this.active = active;
        rose = false;
    }

    public int getID() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void eliminate() {
        active = false;
    }

    public void activate() {
        active = true;
    }

    public String activeString() {
        return active ? "1" : "0";
    }

    public boolean isActive() {
        return active;
    }

    public void setRose(boolean hasRose) {
        rose = hasRose;
    }

    public boolean getRose() {
        return rose;
    }

    public String toString() {
        return name + (active ? " (active)" : " (inactive)");
    }
}
