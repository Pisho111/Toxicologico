package br.com.occupational.exams.comfortsurvey;

import br.com.occupational.exams.auth.UserEntity;
import br.com.occupational.exams.employee.EmployeeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static br.com.occupational.exams.comfortsurvey.ComfortSurveyOptions.*;

@Entity
@Table(name = "hearing_protector_comfort_surveys")
public class HearingProtectorComfortSurveyEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private EmployeeEntity employee;

    @Column(name = "employee_name_snapshot", nullable = false, length = 255)
    private String employeeNameSnapshot;

    @Column(name = "employee_registration_snapshot", nullable = false, length = 128)
    private String employeeRegistrationSnapshot;

    @Column(name = "survey_date", nullable = false)
    private LocalDate surveyDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "protector_model", nullable = false, length = 32)
    private ProtectorModel protectorModel;

    @Enumerated(EnumType.STRING)
    @Column(name = "comfort_answer", nullable = false, length = 32)
    private ComfortAnswer comfortAnswer;

    @Enumerated(EnumType.STRING)
    @Column(name = "fit_answer", nullable = false, length = 32)
    private FitAnswer fitAnswer;

    @Enumerated(EnumType.STRING)
    @Column(name = "all_day_answer", nullable = false, length = 16)
    private AllDayAnswer allDayAnswer;

    @Enumerated(EnumType.STRING)
    @Column(name = "hearing_answer", nullable = false, length = 32)
    private HearingAnswer hearingAnswer;

    @Enumerated(EnumType.STRING)
    @Column(name = "discomfort_answer", nullable = false, length = 32)
    private DiscomfortAnswer discomfortAnswer;

    @Column(name = "discomfort_other", length = 255)
    private String discomfortOther;

    @Column(length = 4000)
    private String comments;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id", nullable = false)
    private UserEntity createdBy;

    @Column(name = "created_by_name_snapshot", nullable = false, length = 255)
    private String createdByNameSnapshot;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by_user_id", nullable = false)
    private UserEntity updatedBy;

    @Column(name = "updated_by_name_snapshot", nullable = false, length = 255)
    private String updatedByNameSnapshot;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected HearingProtectorComfortSurveyEntity() {
    }

    @PrePersist
    void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public EmployeeEntity getEmployee() { return employee; }
    public void setEmployee(EmployeeEntity employee) { this.employee = employee; }
    public String getEmployeeNameSnapshot() { return employeeNameSnapshot; }
    public void setEmployeeNameSnapshot(String value) { employeeNameSnapshot = value; }
    public String getEmployeeRegistrationSnapshot() { return employeeRegistrationSnapshot; }
    public void setEmployeeRegistrationSnapshot(String value) { employeeRegistrationSnapshot = value; }
    public LocalDate getSurveyDate() { return surveyDate; }
    public void setSurveyDate(LocalDate surveyDate) { this.surveyDate = surveyDate; }
    public ProtectorModel getProtectorModel() { return protectorModel; }
    public void setProtectorModel(ProtectorModel value) { protectorModel = value; }
    public ComfortAnswer getComfortAnswer() { return comfortAnswer; }
    public void setComfortAnswer(ComfortAnswer value) { comfortAnswer = value; }
    public FitAnswer getFitAnswer() { return fitAnswer; }
    public void setFitAnswer(FitAnswer value) { fitAnswer = value; }
    public AllDayAnswer getAllDayAnswer() { return allDayAnswer; }
    public void setAllDayAnswer(AllDayAnswer value) { allDayAnswer = value; }
    public HearingAnswer getHearingAnswer() { return hearingAnswer; }
    public void setHearingAnswer(HearingAnswer value) { hearingAnswer = value; }
    public DiscomfortAnswer getDiscomfortAnswer() { return discomfortAnswer; }
    public void setDiscomfortAnswer(DiscomfortAnswer value) { discomfortAnswer = value; }
    public String getDiscomfortOther() { return discomfortOther; }
    public void setDiscomfortOther(String value) { discomfortOther = value; }
    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }
    public UserEntity getCreatedBy() { return createdBy; }
    public void setCreatedBy(UserEntity user) { createdBy = user; }
    public String getCreatedByNameSnapshot() { return createdByNameSnapshot; }
    public void setCreatedByNameSnapshot(String value) { createdByNameSnapshot = value; }
    public UserEntity getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(UserEntity user) { updatedBy = user; }
    public String getUpdatedByNameSnapshot() { return updatedByNameSnapshot; }
    public void setUpdatedByNameSnapshot(String value) { updatedByNameSnapshot = value; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}