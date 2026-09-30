package br.com.occupational.exams.examination.breathalyzer;

import br.com.occupational.exams.examination.common.Examination;
import br.com.occupational.exams.examination.common.ExaminationType;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "breathalyzer_exam")
@DiscriminatorValue("BREATHALYZER")
public class BreathalyzerExam extends Examination {

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "examination_id", nullable = false)
    @MapsId
    private BreathalyzerExamData data;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "examination_id", nullable = false)
    private BreathalyzerConsent consent;

    public BreathalyzerExam() {
        setType(ExaminationType.BREATHALYZER);
    }

    public BreathalyzerExamData getData() { return data; }
    public void setData(BreathalyzerExamData data) { this.data = data; }

    public BreathalyzerConsent getConsent() { return consent; }
    public void setConsent(BreathalyzerConsent consent) { this.consent = consent; }
}