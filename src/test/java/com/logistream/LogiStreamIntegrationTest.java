package com.logistream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assumptions;
import com.logistream.database.Database;
class LogiStreamIntegrationTest {
    @Test void demoModeWorkflows() throws Exception {
        Assumptions.assumeFalse(Database.isAvailable(), "Demo workflow test is skipped when MySQL is online; use the manual DB integration checklist.");
        LogiStreamWorkflowTest.main(new String[0]);
    }
}
