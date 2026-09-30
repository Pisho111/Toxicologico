package br.com.occupational.exams.examination.toxicological;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "toxicological_consent")
public class ToxicologicalConsent {

    @Id
    @GeneratedValue
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "examination_id", nullable = false, unique = true)
    private ToxicologicalExam examination;

    @Column(name = "employee_full_name", nullable = false)
    private String employeeFullName;

    @Column(name = "employee_birth_date")
    private LocalDate employeeBirthDate;

    @Column(name = "employee_company", nullable = false)
    private String employeeCompany;

    @Column(name = "employee_registration", nullable = false)
    private String employeeRegistration;

    @Column(name = "employee_contact")
    private String employeeContact;

    @Column(name = "consent_text", nullable = false, columnDefinition = "TEXT")
    private String consentText;

    @Column(name = "employee_signature", columnDefinition = "TEXT")
    private String employeeSignature;

    @Column(name = "signature_date")
    private LocalDate signatureDate;

    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public ToxicologicalExam getExamination() { return examination; }
    public void setExamination(ToxicologicalExam examination) { this.examination = examination; }

    public String getEmployeeFullName() { return employeeFullName; }
    public void setEmployeeFullName(String employeeFullName) { this.employeeFullName = employeeFullName; }

    public LocalDate getEmployeeBirthDate() { return employeeBirthDate; }
    public void setEmployeeBirthDate(LocalDate employeeBirthDate) { this.employeeBirthDate = employeeBirthDate; }

    public String getEmployeeCompany() { return employeeCompany; }
    public void setEmployeeCompany(String employeeCompany) { this.employeeCompany = employeeCompany; }

    public String getEmployeeRegistration() { return employeeRegistration; }
    public void setEmployeeRegistration(String employeeRegistration) { this.employeeRegistration = employeeRegistration; }

    public String getEmployeeContact() { return employeeContact; }
    public void setEmployeeContact(String employeeContact) { this.employeeContact = employeeContact; }

    public String getConsentText() { return consentText; }
    public void setConsentText(String consentText) { this.consentText = consentText; }

    public String getEmployeeSignature() { return employeeSignature; }
    public void setEmployeeSignature(String employeeSignature) { this.employeeSignature = employeeSignature; }

    public LocalDate getSignatureDate() { return signatureDate; }
    public void setSignatureDate(LocalDate signatureDate) { this.signatureDate = signatureDate; }
}