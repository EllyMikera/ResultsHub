package entity;

import java.time.LocalDateTime;
import java.util.Objects;

public class Complaint {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_RESOLVED = "RESOLVED";
    public static final String STATUS_IN_REVIEW = "IN_REVIEW";

    private String complaintId;
    private String registrationId;
    private String complaintDescription;
    private String response;
    private String status;
    private LocalDateTime dateSubmitted;

    public Complaint() {
    }

    public Complaint(
        String complaintId,
        String registrationId,
        String complaintDescription,
        String response,
        String status,
        LocalDateTime dateSubmitted
    ) {
        this.complaintId = complaintId;
        this.registrationId = registrationId;
        this.complaintDescription = complaintDescription;
        this.response = response;
        this.status = status;
        this.dateSubmitted = dateSubmitted;
    }

    public String getComplaintId() {
        return complaintId;
    }

    public void setComplaintId(String complaintId) {
        this.complaintId = complaintId;
    }

    public String getRegistrationId() {
        return registrationId;
    }

    public void setRegistrationId(String registrationId) {
        this.registrationId = registrationId;
    }

    public String getComplaintDescription() {
        return complaintDescription;
    }

    public void setComplaintDescription(String complaintDescription) {
        this.complaintDescription = complaintDescription;
    }

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getDateSubmitted() {
        return dateSubmitted;
    }

    public void setDateSubmitted(LocalDateTime dateSubmitted) {
        this.dateSubmitted = dateSubmitted;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Complaint)) return false;
        Complaint complaint = (Complaint) o;
        return Objects.equals(complaintId, complaint.complaintId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(complaintId);
    }

    @Override
    public String toString() {
        return "Complaint{" +
            "complaintId='" + complaintId + '\'' +
            ", registrationId='" + registrationId + '\'' +
            ", complaintDescription='" + complaintDescription + '\'' +
            ", response='" + response + '\'' +
            ", status='" + status + '\'' +
            ", dateSubmitted=" + dateSubmitted +
            '}';
    }
}
