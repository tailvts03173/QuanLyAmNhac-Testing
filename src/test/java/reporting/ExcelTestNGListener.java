package reporting;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * TestNG/Selenium: khớp theo tên method (cột C của sheet Y4_Selenium).
 * Đăng ký trong testng.xml bằng thẻ <listeners>.
 */
public class ExcelTestNGListener implements ITestListener {

    private final Map<String, ExcelResultWriter.Result> results = new ConcurrentHashMap<>();

    @Override
    public void onTestSuccess(ITestResult r) {
        results.put(r.getMethod().getMethodName() + "()", new ExcelResultWriter.Result("PASS", ""));
    }

    @Override
    public void onTestFailure(ITestResult r) {
        Throwable t = r.getThrowable();
        String msg = t == null ? "" : String.valueOf(t.getMessage()).lines().findFirst().orElse(t.getClass().getSimpleName());
        results.put(r.getMethod().getMethodName() + "()", new ExcelResultWriter.Result("FAIL", msg));
    }

    @Override
    public void onTestSkipped(ITestResult r) {
        Throwable t = r.getThrowable();
        String msg = t == null ? "Bị bỏ qua (test phụ thuộc đã fail?)" : String.valueOf(t.getMessage()).lines().findFirst().orElse("");
        results.put(r.getMethod().getMethodName() + "()", new ExcelResultWriter.Result("SKIPPED", msg));
    }

    @Override
    public void onFinish(ITestContext context) {
        ExcelResultWriter.update("Y4_Selenium", 2, 8, results);
    }
}
