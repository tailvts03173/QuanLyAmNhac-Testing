package reporting;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.TestPlan;

/**
 * JUnit 5: lấy mã TC_xx_nn từ @DisplayName và ghi kết quả vào sheet Y2_Test_Cases.
 * Được đăng ký trong META-INF/services/org.junit.platform.launcher.TestExecutionListener.
 */
public final class ExcelJUnitListener implements TestExecutionListener {

    private static final Pattern TC_ID = Pattern.compile("TC_[A-Z]{2}_\\d{2}");
    private final Map<String, ExcelResultWriter.Result> results = new ConcurrentHashMap<>();

    @Override
    public void executionFinished(TestIdentifier id, TestExecutionResult result) {
        if (!id.isTest()) {
            return;
        }
        Matcher m = TC_ID.matcher(id.getDisplayName());
        if (!m.find()) {
            return;
        }
        String status = switch (result.getStatus()) {
            case SUCCESSFUL -> "PASS";
            case FAILED -> "FAIL";
            case ABORTED -> "SKIPPED";
        };
        String message = result.getThrowable()
                .map(t -> String.valueOf(t.getMessage()).lines().findFirst().orElse(t.getClass().getSimpleName()))
                .orElse("");
        results.put(m.group(), new ExcelResultWriter.Result(status, message));
    }

    @Override
    public void testPlanExecutionFinished(TestPlan testPlan) {
        ExcelResultWriter.update("Y2_Test_Cases", 0, 9, results);
    }
}
