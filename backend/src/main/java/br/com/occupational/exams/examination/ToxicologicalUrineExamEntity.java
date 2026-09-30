package br.com.occupational.exams.examination;

import br.com.occupational.exams.examination.common.UrineResult;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "toxicological_urine_exams")
public class ToxicologicalUrineExamEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "exam_id", nullable = false, unique = true)
    private ExamEntity exam;

    @Column(name = "collection_date", nullable = false)
    private LocalDate collectionDate;

    @Column(name = "collection_time", nullable = false)
    private LocalTime collectionTime;

    @Column(name = "urine_temperature_celsius", nullable = false)
    private Double temperatureCelsius;

    @Column(name = "medications")
    private String medications;

    @Enumerated(EnumType.STRING)
    @Column(name = "urine_result", nullable = false)
    private UrineResult urineResult;

    @Column(name = "positive_for")
    private String positiveFor;

    @Column(name = "observation")
    private String observation;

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

    public LocalDate getCollectionDate() {
        return collectionDate;
    }

    public void setCollectionDate(LocalDate collectionDate) {
        this.collectionDate = collectionDate;
    }

    public LocalTime getCollectionTime() {
        return collectionTime;
    }

    public void setCollectionTime(LocalTime collectionTime) {
        this.collectionTime = collectionTime;
    }

    public Double getTemperatureCelsius() {
        return temperatureCelsius;
    }

    public void setTemperatureCelsius(Double temperatureCelsius) {
        this.temperatureCelsius = temperatureCelsius;
    }

    public String getMedications() {
        return medications;
    }

    public void setMedications(String medications) {
        this.medications = medications;
    }

    public UrineResult getUrineResult() {
        return urineResult;
    }

    public void setUrineResult(UrineResult urineResult) {
        this.urineResult = urineResult;
    }

    public String getPositiveFor() {
        return positiveFor;
    }

    public void setPositiveFor(String positiveFor) {
        this.positiveFor = positiveFor;
    }

    public String getObservation() {
        return observation;
    }

    public void setObservation(String observation) {
        this.observation = observation;
    }

    public String getExaminerSignatureName() {
        return examinerSignatureName;
    }

    public void setExaminerSignatureName(String examinerSignatureName) {
        this.examinerSignatureName = examinerSignatureName;
    }
}
