package models;

/**
 * Minimal model placeholder (not owned by Member 4). Replace/extend as needed by model owner.
 * Spec: Room(roomId String, roomName, capacity int).
 */
public class Room {
    private String roomId;
    private String roomName;
    private int capacity;

    public Room(String roomId, String roomName, int capacity) {
        this.roomId = roomId;
        this.roomName = roomName;
        this.capacity = capacity;
    }

    public String getRoomId() { return roomId; }
    public String getRoomName() { return roomName; }
    public int getCapacity() { return capacity; }

    public void setRoomId(String roomId) { this.roomId = roomId; }
    public void setRoomName(String roomName) { this.roomName = roomName; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
}
