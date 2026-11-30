package reporting;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.TestPlan;
import org.junit.platform.engine.TestExecutionResult;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

/**
 * Creates an Extent Spark HTML report for JUnit 5 tests executed by Maven Surefire.
 * The report is written to target/extent-reports/ExtentReport-JUnit.html.
 */
public final class ExtentReportListener implements TestExecutionListener {

    private static final Map<String, ExtentTest> TESTS = new ConcurrentHashMap<>();
    private static final Object REPORT_LOCK = new Object();

    private volatile ExtentReports extentReports;

    @Override
    public void testPlanExecutionStarted(TestPlan testPlan) {
        try {
            Path reportDirectory = Paths.get("target", "extent-reports");
            Files.createDirectories(reportDirectory);

            Path reportFile = reportDirectory.resolve("ExtentReport-JUnit.html");
            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportFile.toString());

            ExtentReports reports = new ExtentReports();
            reports.attachReporter(sparkReporter);
            reports.setSystemInfo("Project", "QuanLyAmNhac");
            reports.setSystemInfo("Test Framework", "JUnit 5");
            reports.setSystemInfo("Java", System.getProperty("java.version"));
            this.extentReports = reports;
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot create ExtentReports output directory", exception);
        }
    }

    @Override
    public void executionStarted(TestIdentifier testIdentifier) {
        if (!testIdentifier.isTest() || extentReports == null) {
            return;
        }

        synchronized (REPORT_LOCK) {
            ExtentTest extentTest = extentReports.createTest(testIdentifier.getDisplayName());
            testIdentifier.getSource().ifPresent(source ->
                    extentTest.assignCategory(source.getClass().getSimpleName()));
            TESTS.put(testIdentifier.getUniqueId(), extentTest);
        }
    }

    @Override
    public void executionFinished(TestIdentifier testIdentifier, TestExecutionResult result) {
        if (!testIdentifier.isTest()) {
            return;
        }

        ExtentTest extentTest = TESTS.remove(testIdentifier.getUniqueId());
        if (extentTest == null) {
            return;
        }

        switch (result.getStatus()) {
            case SUCCESSFUL -> extentTest.pass("Test passed");
            case ABORTED -> extentTest.skip(result.getThrowable()
                    .map(Throwable::getMessage)
                    .orElse("Test was aborted"));
            case FAILED -> extentTest.fail(result.getThrowable()
                    .orElseGet(() -> new AssertionError("Test failed without an exception detail")));
        }
    }

    @Override
    public void testPlanExecutionFinished(TestPlan testPlan) {
        if (extentReports != null) {
            synchronized (REPORT_LOCK) {
                extentReports.flush();
            }
        }
    }
}
