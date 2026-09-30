package br.com.occupational.exams.examination.common;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "examination_technician_snapshot")
public class ExaminationTechnicianSnapshot {

    @Id
    @GeneratedValue
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "examination_id", nullable = false, unique = true)
    private Examination examination;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "coren", nullable = false)
    private String coren;

    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public Examination getExamination() { return examination; }
    public void setExamination(Examination examination) { this.examination = examination; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCoren() { return coren; }
    public void setCoren(String coren) { this.coren = coren; }
}