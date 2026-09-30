package br.com.occupational.exams.examination.breathalyzer;

import br.com.occupational.exams.examination.common.ExaminationResult;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "breathalyzer_exam")
public class BreathalyzerExamData {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "examination_id")
    private BreathalyzerExam examination;

    @Column(name = "examiner_name", nullable = false)
    private String examinerName;

    @Column(name = "examiner_coren", nullable = false)
    private String examinerCoren;

    @Column(name = "test_date", nullable = false)
    private LocalDate testDate;

    @Column(name = "test_time", nullable = false)
    private LocalTime testTime;

    @Column(name = "device_number", nullable = false)
    private String deviceNumber;

    @Column(name = "detected_value", nullable = false, precision = 6, scale = 3)
    private BigDecimal detectedValue;

    @Column(name = "test_number", nullable = false)
    private Integer testNumber;

    @Column(name = "occurrences", columnDefinition = "TEXT")
    private String occurrences;

    @Enumerated(EnumType.STRING)
    @Column(name = "final_result", nullable = false)
    private ExaminationResult finalResult;

    @Column(name = "examiner_signature", columnDefinition = "TEXT")
    private String examinerSignature;

    @Column(name = "signature_date")
    private LocalDate signatureDate;

    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public BreathalyzerExam getExamination() { return examination; }
    public void setExamination(BreathalyzerExam examination) { this.examination = examination; }

    public String getExaminerName() { return examinerName; }
    public void setExaminerName(String examinerName) { this.examinerName = examinerName; }

    public String getExaminerCoren() { return examinerCoren; }
    public void setExaminerCoren(String examinerCoren) { this.examinerCoren = examinerCoren; }

    public LocalDate getTestDate() { return testDate; }
    public void setTestDate(LocalDate testDate) { this.testDate = testDate; }

    public LocalTime getTestTime() { return testTime; }
    public void setTestTime(LocalTime testTime) { this.testTime = testTime; }

    public String getDeviceNumber() { return deviceNumber; }
    public void setDeviceNumber(String deviceNumber) { this.deviceNumber = deviceNumber; }

    public BigDecimal getDetectedValue() { return detectedValue; }
    public void setDetectedValue(BigDecimal detectedValue) { this.detectedValue = detectedValue; }

    public Integer getTestNumber() { return testNumber; }
    public void setTestNumber(Integer testNumber) { this.testNumber = testNumber; }

    public String getOccurrences() { return occurrences; }
    public void setOccurrences(String occurrences) { this.occurrences = occurrences; }

    public ExaminationResult getFinalResult() { return finalResult; }
    public void setFinalResult(ExaminationResult finalResult) { this.finalResult = finalResult; }

    public String getExaminerSignature() { return examinerSignature; }
    public void setExaminerSignature(String examinerSignature) { this.examinerSignature = examinerSignature; }

    public LocalDate getSignatureDate() { return signatureDate; }
    public void setSignatureDate(LocalDate signatureDate) { this.signatureDate = signatureDate; }
}