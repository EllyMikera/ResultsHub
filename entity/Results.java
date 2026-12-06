package entity;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Results {
    private static final BigDecimal COURSEWORK_WEIGHT = new BigDecimal("0.30");
    private static final BigDecimal EXAM_WEIGHT = new BigDecimal("0.70");
    private static final BigDecimal GRADE_A = new BigDecimal("70");
    private static final BigDecimal GRADE_B = new BigDecimal("60");
    private static final BigDecimal GRADE_C = new BigDecimal("50");
    private static final BigDecimal GRADE_D = new BigDecimal("40");

    private String resultId;
    private String registrationId;
    private BigDecimal courseWork;
    private BigDecimal exam;

    public Results() {
    }

    public Results(String resultId, String registrationId,
                   BigDecimal courseWork, BigDecimal exam) {
        this.resultId = resultId;
        this.registrationId = registrationId;
        this.courseWork = courseWork;
        this.exam = exam;
    }

    public String getResultId() {
        return resultId;
    }

    public void setResultId(String resultId) {
        this.resultId = resultId;
    }

    public String getRegistrationId() {
        return registrationId;
    }

    public void setRegistrationId(String registrationId) {
        this.registrationId = registrationId;
    }

    public BigDecimal getCourseWork() {
        return courseWork;
    }

    public void setCourseWork(BigDecimal courseWork) {
        this.courseWork = courseWork;
    }

    public BigDecimal getExam() {
        return exam;
    }

    public void setExam(BigDecimal exam) {
        this.exam = exam;
    }

    /**
     * Returns the weighted total, or {@code null} until both marks are present.
     */
    public BigDecimal getWeightedTotal() {
        if (courseWork == null || exam == null) {
            return null;
        }
        return courseWork.multiply(COURSEWORK_WEIGHT)
                .add(exam.multiply(EXAM_WEIGHT))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Returns the final grade, or {@code null} until both marks are present.
     */
    public String getGrade() {
        BigDecimal total = getWeightedTotal();
        if (total == null) {
            return null;
        }
        if (total.compareTo(GRADE_A) >= 0) {
            return "A";
        }
        if (total.compareTo(GRADE_B) >= 0) {
            return "B";
        }
        if (total.compareTo(GRADE_C) >= 0) {
            return "C";
        }
        if (total.compareTo(GRADE_D) >= 0) {
            return "D";
        }
        return "F";
    }

    public boolean hasCompleteMarks() {
        return courseWork != null && exam != null;
    }
}