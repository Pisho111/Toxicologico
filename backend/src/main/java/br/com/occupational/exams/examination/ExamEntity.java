package br.com.occupational.exams.examination;

import br.com.occupational.exams.examination.common.ExamStatus;
import br.com.occupational.exams.examination.common.ExamType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "exams")
public class ExamEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "exam_type", nullable = false)
    private ExamType examType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ExamStatus status = ExamStatus.DRAFT;

    @Column(name = "employee_id", nullable = false)
    private String employeeId;

    @Column(name = "employee_name", nullable = false)
    private String employeeName;

    @Column(name = "employee_registration")
    private String employeeRegistration;

    @Column(name = "employee_cpf")
    private String employeeCpf;

    @Column(name = "employee_birth_date")
    private LocalDate employeeBirthDate;

    @Column(name = "company_id")
    private String companyId;

    @Column(name = "company_name")
    private String companyName;

    @Column(name = "employee_area")
    private String area;

    @Column(name = "employee_contact")
    private String contact;

    @Column(name = "technician_id", nullable = false)
    private String technicianId;

    @Column(name = "technician_name", nullable = false)
    private String technicianName;

    @Column(name = "technician_coren", nullable = false)
    private String technicianCoren;

    @Column(nullable = false)
    private String reason;

    @Column(name = "performed_at")
    private LocalDateTime performedAt;

    @Column(name = "final_result")
    private String finalResult;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToOne(mappedBy = "exam", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private ToxicologicalUrineExamEntity toxicologicalUrineExam;

    @OneToOne(mappedBy = "exam", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private BreathalyzerExamEntity breathalyzerExam;

    @OneToOne(mappedBy = "exam", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private RespiratorFitTestEntity respiratorFitTest;

    @PrePersist
    void prePersist() {
        var now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public ExamType getExamType() {
        return examType;
    }

    public void setExamType(ExamType examType) {
        this.examType = examType;
    }

    public ExamStatus getStatus() {
        return status;
    }

    public void setStatus(ExamStatus status) {
        this.status = status;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public String getEmployeeRegistration() {
        return employeeRegistration;
    }

    public void setEmployeeRegistration(String employeeRegistration) {
        this.employeeRegistration = employeeRegistration;
    }

    public String getEmployeeCpf() {
        return employeeCpf;
    }

    public void setEmployeeCpf(String employeeCpf) {
        this.employeeCpf = employeeCpf;
    }

    public LocalDate getEmployeeBirthDate() {
        return employeeBirthDate;
    }

    public void setEmployeeBirthDate(LocalDate employeeBirthDate) {
        this.employeeBirthDate = employeeBirthDate;
    }

    public String getCompanyId() {
        return companyId;
    }

    public void setCompanyId(String companyId) {
        this.companyId = companyId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getTechnicianId() {
        return technicianId;
    }

    public void setTechnicianId(String technicianId) {
        this.technicianId = technicianId;
    }

    public String getTechnicianName() {
        return technicianName;
    }

    public void setTechnicianName(String technicianName) {
        this.technicianName = technicianName;
    }

    public String getTechnicianCoren() {
        return technicianCoren;
    }

    public void setTechnicianCoren(String technicianCoren) {
        this.technicianCoren = technicianCoren;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getPerformedAt() {
        return performedAt;
    }

    public void setPerformedAt(LocalDateTime performedAt) {
        this.performedAt = performedAt;
    }

    public String getFinalResult() {
        return finalResult;
    }

    public void setFinalResult(String finalResult) {
        this.finalResult = finalResult;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public ToxicologicalUrineExamEntity getToxicologicalUrineExam() {
        return toxicologicalUrineExam;
    }

    public void setToxicologicalUrineExam(ToxicologicalUrineExamEntity toxicologicalUrineExam) {
        this.toxicologicalUrineExam = toxicologicalUrineExam;
        if (toxicologicalUrineExam != null) {
            toxicologicalUrineExam.setExam(this);
        }
    }

    public RespiratorFitTestEntity getRespiratorFitTest() {
        return respiratorFitTest;
    }

    public void setRespiratorFitTest(RespiratorFitTestEntity respiratorFitTest) {
        this.respiratorFitTest = respiratorFitTest;
    }

    public BreathalyzerExamEntity getBreathalyzerExam() {
        return breathalyzerExam;
    }

    public void setBreathalyzerExam(BreathalyzerExamEntity breathalyzerExam) {
        this.breathalyzerExam = breathalyzerExam;
        if (breathalyzerExam != null) {
            breathalyzerExam.setExam(this);
        }
    }
}
