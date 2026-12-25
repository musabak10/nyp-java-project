package obs_project;

// AI: Claude Code (Opus 5.6) — reviewed by <name>, 23.12.2026 — equals, hashCode and toString were removed
public class Classroom {
    private final String roomId;
    private int capacity;
    private String building;

    public Classroom(String roomId, int capacity, String building) {
        this.roomId = roomId;
        this.capacity = capacity;
        this.building = building;
    }

    public String getRoomId() {
        return roomId;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public String getBuilding() {
        return building;
    }

    public void setBuilding(String building) {
        this.building = building;
    }
}
