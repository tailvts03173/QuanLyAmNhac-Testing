# Minh chứng sử dụng AI – Debug, GitHub Actions & Review (Y5 và Y6)

## Thông tin công cụ AI

- **Công cụ do người học xác nhận:** Gemini.
- **Model/phiên bản do người học cung cấp:** `Gemini 4 Hydrogen`.
- **Lưu ý về tính xác minh:** Thông tin model được ghi theo xác nhận của người học; project chưa kèm ảnh model selector hoặc bản export cuộc trò chuyện.

---

## 1. Xử lý lỗi & Debug

### Lỗi 1: `ConstraintViolationException` khi đăng ký trùng Email (`RegisterServlet`)

- **Log lỗi được lưu trong hồ sơ:**
  `ERROR: Violation of UNIQUE KEY constraint ... Cannot insert duplicate key in object 'dbo.Users'.`
- **Hỗ trợ AI được ghi nhận:** Phân tích stack trace tại `RegisterServlet.doPost(...)`, phát hiện cần kiểm tra email trùng trước khi tạo user. Hướng xử lý được ghi nhận là gọi kiểm tra email trong DAO trước `dao.create(user)` và hiển thị thông báo nghiệp vụ trên trang đăng ký.
- **Phần người học cần đối chiếu:** Kiểm tra code cuối và Test Case `TC_RG_03` để xác nhận xử lý trùng email.

### Lỗi 2: Maven không tìm thấy dependency `com.poly:Acc`

- **Log lỗi được lưu trong hồ sơ:**
  `Could not find artifact com.poly:Acc:jar:0.0.1-SNAPSHOT`.
- **Hỗ trợ AI được ghi nhận:** Đối chiếu dependency trong `pom.xml` với source và loại bỏ dependency nội bộ không được sử dụng, giúp Maven resolve dependency.

### Lỗi 3: Selenium `ElementClickInterceptedException` và `StaleElementReferenceException`

- **Log lỗi được lưu trong hồ sơ:**
  `element click intercepted` và `stale element reference`.
- **Hỗ trợ AI được ghi nhận:** Rà soát thao tác trên trang quản trị, hộp thoại xác nhận xóa và cách tìm phần tử; các điều chỉnh được mô tả trong `ai-evidence-y4.md` và các Page Object cuối cùng.

### Lỗi 4: Selenium `TimeoutException` trong `testAdminCrudUser()` – minh chứng mới

**Log lỗi ban đầu người học cung cấp:**

```text
[FAIL] testAdminCrudUser
org.openqa.selenium.TimeoutException:
Expected condition failed: waiting for url to contain "/home".
Current url: "http://localhost:8080/QuanLyAmNhac/login"
(tried for 10 second(s) with 500 milliseconds interval)
```

Vị trí được log chỉ ra: `MusicWebSeleniumTest.java:96`.

**Quá trình kiểm tra được ghi nhận:**

1. Kiểm tra SQL Server cho username `admin`; truy vấn trả về một bản ghi có `id = 1`, `username = admin`, `role = ADMIN`.
2. Người học xác nhận đăng nhập thủ công bằng tài khoản ADMIN trên website thành công.
3. Trong `MusicWebSeleniumTest`, code đọc tài khoản qua `System.getProperty("adminUser", "admin")` và `System.getProperty("adminPass", "123")`. Khi không truyền system property, mật khẩu mặc định là `123`, có thể không trùng mật khẩu thực tế đang dùng.
4. Người học chạy lại Maven với system properties `adminUser` và `adminPass` được đặt bằng thông tin ADMIN thực tế (mật khẩu không được ghi vào tài liệu này).

**Kết quả sau khi truyền đúng tham số:**

```text
[PASS] testRegisterSuccess
[PASS] testLoginSuccess
[PASS] testLoginFailWrongPassword
[PASS] testAdminCrudUser

Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

- **Thời điểm log thành công:** `2026-12-05 19:19:47 +07:00`.
- **Thời gian test:** 15.56 giây.
- **Kết luận dựa trên lần chạy:** Việc truyền đúng `adminUser` và `adminPass` giúp bài kiểm thử CRUD đăng nhập bằng tài khoản ADMIN và hoàn tất; không lưu mật khẩu hoặc thông tin bí mật vào minh chứng.

**Ghi chú về prompt:** Hồ sơ project không lưu nguyên văn một prompt riêng cho lần debug này. Phần trên ghi lại log, các bước kiểm tra và kết quả thực tế được thể hiện trong cuộc trao đổi; không trình bày một câu prompt tái dựng như thể đó là bản gốc.

---

## 2. Viết GitHub Actions – YAML và giải thích

**File cấu hình:** `.github/workflows/ci.yml`.

Workflow hiện có các trigger `push`, `pull_request` và `workflow_dispatch`; hỗ trợ lựa chọn `smoke_only` khi chạy thủ công.

### Các thành phần chính trong workflow hiện tại

- `actions/checkout@v7`: checkout source code.
- `actions/setup-java@v6`: cài JDK 21 và bật cache Maven.
- `mvn -B test -Dgroups=smoke`: chạy nhóm smoke theo cấu hình test của project.
- `mvn -B test`: chạy bước test đầy đủ khi không chọn chỉ chạy smoke.
- `Verify Extent Report`: kiểm tra file `target/extent-reports/ExtentReport-JUnit.html` đã được tạo.
- `actions/upload-artifact@v7`: upload các thư mục báo cáo Surefire, ExtentReports và `test-output/` (nếu có) lên GitHub Actions Artifacts, kể cả khi job thất bại (`if: always()`).

### Kết quả GitHub Actions được người học cung cấp

- Workflow: `Improve CI pipeline with ExtentReports`.
- Run: `#4`.
- Commit: `b2d888b` trên branch `main`.
- Trạng thái: `Success`.
- Thời gian: `32s`.
- Artifact: `test-reports`, dung lượng hiển thị `29.5 KB`.

### Run #5 – cập nhật tài liệu AI Evidence

- Workflow: `Complete Y6 AI evidence documentation`.
- Run: `#5` (Run ID: `47519853595`).
- Commit: `141d9d2` trên branch `main`.
- Sự kiện: `push`.
- Thời điểm hiển thị trên GitHub: `05/12/2026, 19:28 (GMT+7)`.
- Trạng thái: `Success`.
- Thời gian hiển thị trên GitHub: `23s`.
- Link chạy: https://github.com/tailvts03173/QuanLyAmNhac-Testing/actions/runs/47519853595.
- Minh chứng ảnh: `docs/evidence/github-actions/Run-05-Success.png`.

Ảnh Run #5 do người học cung cấp xác nhận trạng thái Success, tên workflow, commit, branch và thời gian chạy. Ảnh này không mở chi tiết phần Artifacts. Vì vậy, dung lượng artifact `test-reports` 29.5 KB được ghi nhận riêng theo ảnh chi tiết Run #4 (`Run-04-Artifact.png`), không gán nhầm thành dung lượng đã xác minh của Run #5.

**Phạm vi cần nói chính xác khi bảo vệ:** Workflow hiện tại không kích hoạt Maven profile `ui` và không tự khởi động Tomcat/SQL Server để chạy Selenium. Vì vậy, Run #4 là bằng chứng cho pipeline test/report hiện được cấu hình; không dùng dấu xanh đó để khẳng định Selenium TestNG đã chạy trên GitHub Actions. Bộ Selenium Y4 đã được người học chạy riêng trên máy local và có kết quả 4/4 PASS như mục Debug/Y4.

### Minh chứng nên lưu kèm

- Bản `.github/workflows/ci.yml` từ commit `b2d888b`.
- Ảnh Run #4 thể hiện `Success` và Artifact `test-reports`.
- File HTML trong artifact để mở và trình bày khi bảo vệ.

---

## 3. Tối ưu & Review – đề xuất và quyết định

Bảng dưới đây là các đề xuất và quyết định đã được ghi nhận trong hồ sơ project:

| STT | Đề xuất cải tiến được ghi nhận | Quyết định | Lý do/ghi chú |
|---|---|---|---|
| 1 | Xóa dependency trùng lặp và dependency nội bộ không sử dụng trong `pom.xml`. | Chấp nhận và đã áp dụng. | Giúp Maven resolve dependency và build project. |
| 2 | Chuẩn hóa kiểm tra session trước khi đọc thuộc tính user. | Chấp nhận và đã áp dụng ở các vị trí được ghi nhận. | Hạn chế `NullPointerException` khi chưa đăng nhập. |
| 3 | Đưa DAO vào field có thể inject ở `ApprovalServlet` thay vì khởi tạo cục bộ trong method. | Chấp nhận và đã áp dụng. | Cho phép mock DAO khi viết Unit Test. |
| 4 | Mã hóa mật khẩu bằng BCrypt và đưa thông tin DB ra biến môi trường. | Ghi nhận, chưa áp dụng trong phạm vi bản hiện tại. | Cần lập kế hoạch chuyển đổi tương thích dữ liệu cũ; không được hiểu là đã bảo mật xong thông tin cấu hình. |
| 5 | Tạo báo cáo Extent HTML cho JUnit và upload báo cáo trong CI. | Đã bổ sung trong commit `b2d888b`; Run #4 thành công và có artifact. | Giúp lưu lại kết quả test để tải xuống, xem và trình bày. |
| 6 | Không bật Selenium UI profile trên runner CI khi chưa chuẩn bị môi trường ứng dụng và database. | Chưa bật trong workflow hiện tại. | Selenium cần ứng dụng web và database hoạt động; Y4 đã được xác minh riêng trên máy local. |

**Ghi chú về prompt Review:** Repository hiện lưu bảng đề xuất và quyết định, nhưng không lưu nguyên văn prompt review hoặc toàn bộ phản hồi Gemini. Không bổ sung một prompt suy đoán vào mục “prompt đã sử dụng”. Nếu có ảnh/export cuộc trò chuyện review, hãy lưu thêm làm phụ lục.

---

## 4. Tổng hợp mức độ hoàn thiện minh chứng Y6

| Giai đoạn theo đề | Minh chứng hiện có | Phần còn nên lưu để hồ sơ chặt chẽ hơn |
|---|---|---|
| Thiết kế Test Case & Test Plan (Gen AI + RAG) | Prompt được ghi trong `ai-evidence-y2.md`, Business Rules, Test Plan và 20 Test Case cuối. | Ảnh/export Gemini thể hiện prompt, model và toàn văn output gốc. |
| Viết Page Object & Test Script | Prompt, các khác biệt AI/final được mô tả, source code POM và kết quả Selenium 4/4 PASS. | Bản code gốc Gemini sinh ra hoặc ảnh/export chat để so sánh trực tiếp với code cuối. |
| Xử lý lỗi & Debug | Log lỗi, kết quả phân tích, thay đổi được ghi nhận và lần chạy Selenium cuối 4/4 PASS. | Ảnh Console/log đầy đủ được lưu cùng hồ sơ nộp. |
| Viết GitHub Actions | File YAML thực tế, giải thích, ảnh Run #4 Success và Artifact. | Giữ ảnh trang run và bản HTML tải từ artifact. |
| Tối ưu & Review | Bảng đề xuất, quyết định chấp nhận/chưa áp dụng và lý do. | Ảnh/export prompt và phản hồi Review gốc nếu còn lưu. |

**Kết luận trung thực:** Project đã có nội dung minh chứng cho cả 5 giai đoạn Y6. Tuy nhiên, các đoạn code AI gốc, toàn văn output gốc và một số prompt lịch sử chưa được lưu đầy đủ trong repository. Để chứng minh chặt chẽ yêu cầu “prompt + AI output + bản chỉnh sửa”, người học nên bổ sung ảnh chụp hoặc bản export Gemini thực tế; không dùng nội dung tái dựng để thay thế bằng chứng gốc.


## 5. Vị trí minh chứng Run #4/Run #5 trong gói nộp

- `docs/evidence/github-actions/Run-05-Success.png`: ảnh trang All workflows, ghi nhận Run #5 `Complete Y6 AI evidence documentation`, commit `141d9d2`, Success, 23 giây. Link trực tiếp: https://github.com/tailvts03173/QuanLyAmNhac-Testing/actions/runs/47519853595.
- `docs/evidence/github-actions/Run-04-Artifact.png`: ảnh trang Summary Run #4, ghi nhận artifact `test-reports` 29.5 KB. Không dùng ảnh Run #4 để khẳng định dung lượng artifact của Run #5.

## 6. Lưu ý bảo mật cấu hình trong gói nộp

Gói ZIP sạch đã loại bỏ Git history và thay credential hard-code trong cấu hình database/email bằng biến môi trường. Thiết lập cần thiết được mô tả trong `README.md`. Đây là thay đổi bảo mật trong bản ZIP đóng gói; người học cần áp dụng/kiểm tra tương tự trên bản làm việc và repository trước khi tiếp tục push.
