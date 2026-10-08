package db.migration;

import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.sql.ResultSet;
import java.sql.Statement;

public class V9__ExpandComfortSurveyAuditEvents extends BaseJavaMigration {

    @Override
    public void migrate(Context context) throws Exception {
        String constraintName = null;
        try (Statement statement = context.getConnection().createStatement();
             ResultSet result = statement.executeQuery("""
                     SELECT tc.constraint_name
                     FROM information_schema.table_constraints tc
                     JOIN information_schema.check_constraints cc
                       ON tc.constraint_catalog = cc.constraint_catalog
                      AND tc.constraint_schema = cc.constraint_schema
                      AND tc.constraint_name = cc.constraint_name
                     WHERE LOWER(tc.table_name) = 'auth_audit_events'
                       AND tc.constraint_type = 'CHECK'
                       AND LOWER(cc.check_clause) LIKE '%event_type%'
                     """)) {
            if (result.next()) {
                constraintName = result.getString(1);
            }
        }

        if (constraintName == null) {
            throw new IllegalStateException("Não foi encontrada a constraint de tipo da auditoria.");
        }

        try (Statement statement = context.getConnection().createStatement()) {
            statement.execute("ALTER TABLE auth_audit_events DROP CONSTRAINT \"" +
                    constraintName.replace("\"", "\"\"") + "\"");
            statement.execute("ALTER TABLE auth_audit_events ADD CONSTRAINT auth_audit_event_type_check " +
                    "CHECK (event_type IN ('LOGIN_SUCCESS', 'LOGIN_FAILURE', 'PASSWORD_CHANGED', " +
                    "'PASSWORD_RESET_BY_ADMIN', 'USER_CREATED', 'USER_UPDATED', 'USER_DEACTIVATED', " +
                    "'ROLE_CHANGED', 'COMFORT_SURVEY_CREATED', 'COMFORT_SURVEY_UPDATED', " +
                    "'COMFORT_SURVEY_VIEWED', 'COMFORT_SURVEY_PDF_GENERATED'))");
        }
    }
}