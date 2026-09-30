package br.com.occupational.exams.examination.respiratorfittest;

import br.com.occupational.exams.examination.common.Examination;
import br.com.occupational.exams.examination.common.ExaminationType;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "respirator_fit_test")
@DiscriminatorValue("RESPIRATOR_FIT_TEST")
public class RespiratorFitTest extends Examination {

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "examination_id", nullable = false)
    @MapsId
    private RespiratorFitTestData data;

    public RespiratorFitTest() {
        setType(ExaminationType.RESPIRATOR_FIT_TEST);
    }

    public RespiratorFitTestData getData() { return data; }
    public void setData(RespiratorFitTestData data) { this.data = data; }
}