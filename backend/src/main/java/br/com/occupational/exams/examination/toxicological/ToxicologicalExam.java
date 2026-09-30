package br.com.occupational.exams.examination.toxicological;

import br.com.occupational.exams.examination.common.Examination;
import br.com.occupational.exams.examination.common.ExaminationType;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "toxicological_exam")
@DiscriminatorValue("TOXICOLOGICAL_URINE")
public class ToxicologicalExam extends Examination {

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "examination_id", nullable = false)
    @MapsId
    private ToxicologicalExamData data;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "examination_id", nullable = false)
    private ToxicologicalConsent consent;

    public ToxicologicalExam() {
        setType(ExaminationType.TOXICOLOGICAL_URINE);
    }

    public ToxicologicalExamData getData() { return data; }
    public void setData(ToxicologicalExamData data) { this.data = data; }

    public ToxicologicalConsent getConsent() { return consent; }
    public void setConsent(ToxicologicalConsent consent) { this.consent = consent; }
}