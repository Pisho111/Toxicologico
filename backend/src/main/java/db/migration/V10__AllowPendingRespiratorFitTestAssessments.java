package db.migration;

import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.sql.Statement;

public class V10__AllowPendingRespiratorFitTestAssessments extends BaseJavaMigration {

    private static final String[] PENDING_COLUMNS = {
            "respirator_evaluated_without_valve",
            "exercise1_normal_breathing",
            "exercise2_deep_breathing",
            "exercise3_head_side_to_side",
            "exercise4_head_up_down",
            "exercise5_read_text",
            "exercise6_walk_in_place",
            "exercise7_normal_breathing_again",
            "physical_effort_over_17kg",
            "medical_facial_deformities",
            "medical_pulmonary_diseases",
            "medical_cardiovascular_diseases",
            "medical_neurological_diseases",
            "medical_psychiatric_conditions",
            "medical_other_conditions",
            "spirometry_performed",
            "medical_evaluation_result"
    };

    @Override
    public void migrate(Context context) throws Exception {
        boolean h2 = context.getConnection().getMetaData().getDatabaseProductName().equalsIgnoreCase("H2");
        try (Statement statement = context.getConnection().createStatement()) {
            for (String column : PENDING_COLUMNS) {
                String sql = h2
                        ? "ALTER TABLE respirator_fit_test_exams ALTER COLUMN " + column + " SET NULL"
                        : "ALTER TABLE respirator_fit_test_exams ALTER COLUMN " + column + " DROP NOT NULL";
                statement.execute(sql);
            }
        }
    }
}
