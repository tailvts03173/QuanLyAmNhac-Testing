# Minh chứng sử dụng AI – Giai đoạn Debug, GitHub Actions & Review (Y5 & Y6)

---

## 1. Xử lý lỗi & Debug (Log lỗi + Cách AI hỗ trợ)

### Lỗi 1: `ConstraintViolationException` khi đăng ký trùng Email (`RegisterServlet`)
- **Log lỗi:**
  `ERROR: Violation of UNIQUE KEY constraint 'UQ__Users__AB6E616486C23F2F'. Cannot insert duplicate key in object 'dbo.Users'.`
- **Cách AI hỗ trợ:** Phân tích stack trace tại `RegisterServlet.doPost(RegisterServlet.java:55)` và phát hiện servlet chỉ kiểm tra trùng `username` (`dao.exists(username)`) mà bỏ sót kiểm tra trùng `email`. AI đề xuất dùng `dao.findByEmail(email.trim())` kiểm tra trước khi gọi `dao.create(user)` và thêm vùng hiển thị `${message}` vào `user/register.jsp`.

### Lỗi 2: `Could not find artifact com.poly:Acc:jar:0.0.1-SNAPSHOT` khi chạy Maven
- **Log lỗi:**
  `Could not resolve dependencies for project com.poly:QuanLyAmNhac:war:0.0.1-SNAPSHOT: Could not find artifact com.poly:Acc:jar:0.0.1-SNAPSHOT`
- **Cách AI hỗ trợ:** Quét toàn bộ thư mục `src/` xác nhận không có file nào import `com.poly:Acc`, sau đó gỡ dependency thừa khỏi `pom.xml` để Maven và GitHub Actions build thành công.

### Lỗi 3: Selenium `ElementClickInterceptedException` & `StaleElementReferenceException`
- **Log lỗi:**
  `element click intercepted: Element is not clickable at point (1218, 1746)` và `stale element reference` ở `.error`.
- **Cách AI hỗ trợ:** Phát hiện `admin/users.jsp` thiếu `<input type="hidden" name="action">` khi lưu user, đồng thời dùng `scroll-behavior: smooth` gây lệch tọa độ click của Selenium. AI cập nhật `UserCrudPage` dùng `scrollIntoView({behavior: 'instant'})` + JS click, và thêm `.ignoring(StaleElementReferenceException.class)` ở `LoginPage`.

---

## 2. Viết GitHub Actions (File YAML + Giải thích)

**File cấu hình:** `.github/workflows/ci.yml`

### Giải thích chi tiết từng phần:
- **`on: push / pull_request / workflow_dispatch`:** Tự động kích hoạt pipeline mỗi khi push code hoặc tạo Pull Request vào nhánh `main`/`master`; đồng thời hỗ trợ chạy thủ công từ tab Actions với tùy chọn `smoke_only`.
- **`actions/checkout@v7`:** Tải source code từ repository về máy ảo GitHub (`ubuntu-latest`).
- **`actions/setup-java@v6` (`java-version: '21'`, `cache: 'maven'`):** Cài JDK 21 và bật cache thư viện Maven giúp các lần chạy sau nhanh hơn.
- **`mvn -B test -Dgroups=smoke`:** Chạy riêng các test case quan trọng được gắn `@Tag("smoke")` (nhóm smoke).
- **`mvn -B test`:** Chạy toàn bộ bộ Unit Test (20 test cases JUnit 5 + Mockito) khi không bật `smoke_only`.
- **ExtentReports + JUnit Platform Listener:** `reporting.ExtentReportListener` ghi nhận trạng thái từng JUnit 5 test và tạo báo cáo HTML tại `target/extent-reports/ExtentReport-JUnit.html`.
- **`actions/upload-artifact@v7` (`if: always()`):** Tải các báo cáo Surefire, ExtentReports và thư mục TestNG (`test-output/`, nếu được tạo) lên mục **Artifacts** của GitHub Actions, kể cả khi test thất bại.
- **`Verify Extent Report`:** Kiểm tra file Extent HTML đã được tạo sau khi bộ test chạy thành công.

---

## 3. Tối ưu & Review (Danh sách đề xuất + Quyết định của bạn)

| STT | Đề xuất cải tiến từ AI | Quyết định của bạn | Lý do |
| :--- | :--- | :--- | :--- |
| 1 | Xóa dependency trùng lặp (`mssql-jdbc`, `jakarta.mail`) và thư viện thừa `com.poly:Acc` trong `pom.xml` | **Chấp nhận & đã áp dụng** | Giúp `pom.xml` sạch sẽ và chạy được Maven CLI / GitHub Actions. |
| 2 | Chuẩn hóa kiểm tra `session == null \|\| session.getAttribute("user") == null` ở tất cả Servlet | **Chấp nhận & đã áp dụng** | Tránh `NullPointerException` ở `PlaylistServlet`, `ProfileServlet`, `FavoriteServlet`. |
| 3 | Tách `ApprovalServlet.doPost` dùng chung field `dao` thay vì `new SongDao()` cục bộ | **Chấp nhận & đã áp dụng** | Giúp Mockito inject mock để viết Unit Test được cho `doPost`. |
| 4 | Mã hóa mật khẩu bằng BCrypt và đưa thông tin DB (`sa`/password) ra biến môi trường | **Ghi nhận, chưa áp dụng** | Để giữ tương thích dữ liệu cũ trong DB `MusicWeb` khi bảo vệ Assignment; sẽ áp dụng khi nâng cấp production. |
