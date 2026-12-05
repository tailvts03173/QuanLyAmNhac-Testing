# Minh chứng sử dụng AI – Viết Page Object & Test Script (Y4 và Y6)

## Thông tin công cụ AI

- **Công cụ do người học xác nhận:** Gemini.
- **Model/phiên bản do người học cung cấp:** `Gemini 4 Hydrogen`.
- **Lưu ý về tính xác minh:** Đây là thông tin do người học cung cấp; project chưa kèm ảnh bộ chọn model hoặc bản export cuộc trò chuyện để xác minh độc lập.
- **Framework:** Selenium WebDriver 4 và TestNG.
- **Mô hình thiết kế:** Page Object Model (POM).

---

## 1. Prompt được lưu trong hồ sơ project

```text
Dựa trên các file JSP thực tế của dự án QuanLyAmNhac (`user/register.jsp`, `user/login.jsp`, `admin/users.jsp`), hãy viết các lớp theo mô hình Page Object Model (POM) và kịch bản TestNG + Selenium WebDriver 4 để kiểm thử tự động:
1. Đăng ký tài khoản mới (`RegisterPage`).
2. Đăng nhập thành công & thất bại (`LoginPage`).
3. CRUD User trên trang quản trị `/users` (`UserCrudPage`: Create, Read, Update, Delete).
Gắn group `smoke` cho các test chính để hỗ trợ chạy theo group trong TestNG / GitHub Actions.
```

## 2. Đối chiếu bản AI được mô tả trong hồ sơ với code cuối

Bảng dưới đây giữ lại các khác biệt đã được ghi nhận trong hồ sơ project. Cột “AI sinh ra ban đầu” là **mô tả các điểm khác biệt**, không phải bản chụp toàn bộ source code AI trả về.

| Thành phần | Bản AI ban đầu được ghi nhận | Code cuối trong project | Lý do chỉnh sửa |
|---|---|---|---|
| `UserCrudPage.deleteUser()` | Click nút submit của form xóa rồi kiểm tra bảng ngay. | Chờ `alertIsPresent()` và chấp nhận JavaScript confirm bằng `driver.switchTo().alert().accept()`. | Giao diện `admin/users.jsp` có hộp thoại xác nhận xóa; Selenium cần xử lý hộp thoại trước khi tiếp tục. |
| `LoginPage.getErrorMessage()` | Tìm phần tử theo `By.id("error")`. | Dùng `By.cssSelector(".error")` và `WebDriverWait`. | JSP sử dụng class `error`, không phải id `error`. |
| `MusicWebSeleniumTest.setup()` | Khởi tạo `new ChromeDriver()` cố định. | Đọc các system property `baseUrl`, `adminUser`, `adminPass`, `headless`. | Cho phép cấu hình URL/tài khoản và chọn chạy có giao diện hoặc headless. |

**Giới hạn minh chứng:** Hồ sơ hiện có prompt và bảng mô tả khác biệt, nhưng chưa lưu toàn bộ code nguyên bản do Gemini sinh ra trước khi chỉnh sửa. Nếu giảng viên yêu cầu đối chiếu “AI code vs final code” ở mức source, cần bổ sung ảnh/export phản hồi gốc hoặc lưu bản AI ban đầu. Không dựng lại code AI giả định rồi gắn nhãn là output lịch sử.

## 3. Code và test script cuối cùng trong project

Các file cuối cùng cần đối chiếu:

- `src/test/java/pages/RegisterPage.java`
- `src/test/java/pages/LoginPage.java`
- `src/test/java/pages/UserCrudPage.java`
- `src/test/java/ui/MusicWebSeleniumTest.java`
- `testng.xml`

`MusicWebSeleniumTest` hiện có 4 phương thức kiểm thử:

| Test method | Nội dung |
|---|---|
| `testRegisterSuccess()` | Đăng ký tài khoản mới hợp lệ. |
| `testLoginSuccess()` | Đăng nhập thành công bằng tài khoản vừa đăng ký. |
| `testLoginFailWrongPassword()` | Kiểm tra thông báo khi nhập sai mật khẩu. |
| `testAdminCrudUser()` | Đăng nhập ADMIN, thực hiện Create, Read, Update và Delete User. |

## 4. Kết quả chạy Selenium thực tế được ghi nhận

Theo log Maven/TestNG người học cung cấp trong cuộc trao đổi:

- **Thời điểm log:** `2026-12-05 19:19:47 +07:00`.
- **Môi trường:** Windows 11, Java 21.0.10, Selenium 4.27.0, Chrome 158.0.8127.108.
- **Kết quả:** `Tests run: 4, Failures: 0, Errors: 0, Skipped: 0`.
- **Thời gian test:** 15.56 giây.
- **Maven:** `BUILD SUCCESS`.

Các test được log ghi nhận PASS:

```text
[PASS] testRegisterSuccess
[PASS] testLoginSuccess
[PASS] testLoginFailWrongPassword
[PASS] testAdminCrudUser

Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

**Lưu ý:** Log cũng có cảnh báo SLF4J không tìm thấy `StaticLoggerBinder` và Selenium không tìm thấy CDP implementation khớp Chrome 158. Trong lần chạy được ghi nhận, các cảnh báo này không làm test thất bại.

## 5. Tài liệu kết quả nên lưu kèm khi nộp

- Ảnh Console có đủ 4 dòng `[PASS]` và `BUILD SUCCESS`.
- File kết quả TestNG/Surefire trong `target/surefire-reports/` (ví dụ `testng-results.xml`, nếu được tạo bởi lần chạy hiện tại).
- Ảnh Chrome thực hiện các thao tác đăng ký, đăng nhập và CRUD.
- Ảnh hoặc bản export chat Gemini thể hiện prompt, model và output code ban đầu để hoàn thiện bằng chứng so sánh AI code với code cuối.

