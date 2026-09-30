package br.com.occupational.exams.examination.toxicological;

import br.com.occupational.exams.examination.common.ExaminationResult;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "toxicological_exam")
public class ToxicologicalExamData {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "examination_id")
    private ToxicologicalExam examination;

    @Column(name = "collector_name", nullable = false)
    private String collectorName;

    @Column(name = "collector_coren", nullable = false)
    private String collectorCoren;

    @Column(name = "collection_date", nullable = false)
    private LocalDate collectionDate;

    @Column(name = "collection_time", nullable = false)
    private java.time.LocalTime collectionTime;

    @Column(name = "urine_temperature", precision = 4, scale = 1)
    private BigDecimal urineTemperature;

    @Column(name = "medications", columnDefinition = "TEXT")
    private String medications;

    @Enumerated(EnumType.STRING)
    @Column(name = "test_result", nullable = false)
    private ToxicologicalTestResult testResult;

    @Column(name = "positive_substances", columnDefinition = "TEXT")
    private String positiveSubstances;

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

    public ToxicologicalExam getExamination() { return examination; }
    public void setExamination(ToxicologicalExam examination) { this.examination = examination; }

    public String getCollectorName() { return collectorName; }
    public void setCollectorName(String collectorName) { this.collectorName = collectorName; }

    public String getCollectorCoren() { return collectorCoren; }
    public void setCollectorCoren(String collectorCoren) { this.collectorCoren = collectorCoren; }

    public LocalDate getCollectionDate() { return collectionDate; }
    public void setCollectionDate(LocalDate collectionDate) { this.collectionDate = collectionDate; }

    public java.time.LocalTime getCollectionTime() { return collectionTime; }
    public void setCollectionTime(java.time.LocalTime collectionTime) { this.collectionTime = collectionTime; }

    public BigDecimal getUrineTemperature() { return urineTemperature; }
    public void setUrineTemperature(BigDecimal urineTemperature) { this.urineTemperature = urineTemperature; }

    public String getMedications() { return medications; }
    public void setMedications(String medications) { this.medications = medications; }

    public ToxicologicalTestResult getTestResult() { return testResult; }
    public void setTestResult(ToxicologicalTestResult testResult) { this.testResult = testResult; }

    public String getPositiveSubstances() { return positiveSubstances; }
    public void setPositiveSubstances(String positiveSubstances) { this.positiveSubstances = positiveSubstances; }

    public ExaminationResult getFinalResult() { return finalResult; }
    public void setFinalResult(ExaminationResult finalResult) { this.finalResult = finalResult; }

    public String getExaminerSignature() { return examinerSignature; }
    public void setExaminerSignature(String examinerSignature) { this.examinerSignature = examinerSignature; }

    public LocalDate getSignatureDate() { return signatureDate; }
    public void setSignatureDate(LocalDate signatureDate) { this.signatureDate = signatureDate; }
}