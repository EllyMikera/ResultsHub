package models;

/**
 * Minimal DTO placeholder for seat allocation display (not owned by Member 4).
 * Used by SeatAllocationPanel to show student no, name, room, seat.
 */
public class SeatAllocationView {
    private final String studentNo;
    private final String studentName;
    private final String roomId;
    private final String roomName;
    private final String seatNumber;

    public SeatAllocationView(String studentNo, String studentName, String roomId, String roomName, String seatNumber) {
        this.studentNo = studentNo;
        this.studentName = studentName;
        this.roomId = roomId;
        this.roomName = roomName;
        this.seatNumber = seatNumber;
    }

    public String getStudentNo() { return studentNo; }
    public String getStudentName() { return studentName; }
    public String getRoomId() { return roomId; }
    public String getRoomName() { return roomName; }
    public String getSeatNumber() { return seatNumber; }
}
