package br.com.occupational.exams.examination;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "breathalyzer_exams")
public class BreathalyzerExamEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "exam_id", nullable = false, unique = true)
    private ExamEntity exam;

    @Column(name = "performed_at", nullable = false)
    private LocalDateTime performedAt;

    @Column(name = "device_number", nullable = false)
    private String deviceNumber;

    @Column(name = "detected_value_mg_l", nullable = false)
    private BigDecimal detectedValue;

    @Column(name = "test_number", nullable = false)
    private String testNumber;

    @Column(name = "occurrences")
    private String occurrences;

    @Column(name = "examiner_signature_name")
    private String examinerSignatureName;

    public Long getId() {
        return id;
    }

    public ExamEntity getExam() {
        return exam;
    }

    public void setExam(ExamEntity exam) {
        this.exam = exam;
    }

    public LocalDateTime getPerformedAt() {
        return performedAt;
    }

    public void setPerformedAt(LocalDateTime performedAt) {
        this.performedAt = performedAt;
    }

    public String getDeviceNumber() {
        return deviceNumber;
    }

    public void setDeviceNumber(String deviceNumber) {
        this.deviceNumber = deviceNumber;
    }

    public BigDecimal getDetectedValue() {
        return detectedValue;
    }

    public void setDetectedValue(BigDecimal detectedValue) {
        this.detectedValue = detectedValue;
    }

    public String getTestNumber() {
        return testNumber;
    }

    public void setTestNumber(String testNumber) {
        this.testNumber = testNumber;
    }

    public String getOccurrences() {
        return occurrences;
    }

    public void setOccurrences(String occurrences) {
        this.occurrences = occurrences;
    }

    public String getExaminerSignatureName() {
        return examinerSignatureName;
    }

    public void setExaminerSignatureName(String examinerSignatureName) {
        this.examinerSignatureName = examinerSignatureName;
    }
}
