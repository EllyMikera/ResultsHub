package models;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Minimal model placeholder (not owned by Member 4). Replace/extend as needed by model owner.
 * Spec: RoomAllocation(allocationId, roomId, courseUnit, date, startTime, endTime,
 * assessmentType Test|Examination). Several rooms for one assessment = several rows.
 */
public class RoomAllocation {

    public enum AssessmentType {
        Test, Examination
    }

    private int allocationId;
    private String roomId;
    private String courseUnit; // course code
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private AssessmentType assessmentType;

    public RoomAllocation(int allocationId, String roomId, String courseUnit,
                          LocalDate date, LocalTime startTime, LocalTime endTime,
                          AssessmentType assessmentType) {
        this.allocationId = allocationId;
        this.roomId = roomId;
        this.courseUnit = courseUnit;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.assessmentType = assessmentType;
    }

    public int getAllocationId() { return allocationId; }
    public String getRoomId() { return roomId; }
    public String getCourseUnit() { return courseUnit; }
    public LocalDate getDate() { return date; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public AssessmentType getAssessmentType() { return assessmentType; }

    public void setAllocationId(int allocationId) { this.allocationId = allocationId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }
    public void setCourseUnit(String courseUnit) { this.courseUnit = courseUnit; }
    public void setDate(LocalDate date) { this.date = date; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
    public void setAssessmentType(AssessmentType assessmentType) { this.assessmentType = assessmentType; }
}
