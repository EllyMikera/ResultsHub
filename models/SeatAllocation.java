package models;

/**
 * Minimal model placeholder (not owned by Member 4). Replace/extend as needed by model owner.
 * Spec: SeatAllocation(seatAllocationId, studentNo, allocationId, seatNumber),
 * unique on (allocationId, seatNumber).
 */
public class SeatAllocation {
    private int seatAllocationId;
    private String studentNo;
    private int allocationId;
    private String seatNumber; // e.g. A1, A2, B1

    public SeatAllocation(int seatAllocationId, String studentNo, int allocationId, String seatNumber) {
        this.seatAllocationId = seatAllocationId;
        this.studentNo = studentNo;
        this.allocationId = allocationId;
        this.seatNumber = seatNumber;
    }

    public int getSeatAllocationId() { return seatAllocationId; }
    public String getStudentNo() { return studentNo; }
    public int getAllocationId() { return allocationId; }
    public String getSeatNumber() { return seatNumber; }

    public void setSeatAllocationId(int seatAllocationId) { this.seatAllocationId = seatAllocationId; }
    public void setStudentNo(String studentNo) { this.studentNo = studentNo; }
    public void setAllocationId(int allocationId) { this.allocationId = allocationId; }
    public void setSeatNumber(String seatNumber) { this.seatNumber = seatNumber; }
}
