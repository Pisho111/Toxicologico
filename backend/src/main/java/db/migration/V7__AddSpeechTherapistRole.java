package db.migration;

import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.sql.ResultSet;
import java.sql.Statement;

public class V7__AddSpeechTherapistRole extends BaseJavaMigration {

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
                     WHERE LOWER(tc.table_name) = 'app_users'
                       AND tc.constraint_type = 'CHECK'
                       AND LOWER(cc.check_clause) LIKE '%role%'
                     """)) {
            if (result.next()) {
                constraintName = result.getString(1);
            }
        }

        if (constraintName == null) {
            throw new IllegalStateException("Não foi encontrada a constraint de role de app_users.");
        }

        try (Statement statement = context.getConnection().createStatement()) {
            statement.execute("ALTER TABLE app_users DROP CONSTRAINT \"" + constraintName.replace("\"", "\"\"") + "\"");
            statement.execute("ALTER TABLE app_users ADD CONSTRAINT app_users_role_check " +
                    "CHECK (role IN ('ADMIN', 'MEDICO', 'ENFERMEIRO', 'FONOAUDIOLOGA'))");
        }
    }
}