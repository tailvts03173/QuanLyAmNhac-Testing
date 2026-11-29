# Minh chứng sử dụng AI – Giai đoạn Viết Page Object & Test Script (Y4 & Y6)

- **Giai đoạn:** Viết Page Object & Test Script (Selenium + TestNG)
- **Công cụ AI:** Gen AI / Cursor AI
- **Minh chứng:** Prompt + Code AI sinh ra vs Code cuối cùng

---

## 1. Prompt đã sử dụng

```text
Dựa trên các file JSP thực tế của dự án QuanLyAmNhac (`user/register.jsp`, `user/login.jsp`, `admin/users.jsp`), hãy viết các lớp theo mô hình Page Object Model (POM) và kịch bản TestNG + Selenium WebDriver 4 để kiểm thử tự động:
1. Đăng ký tài khoản mới (`RegisterPage`).
2. Đăng nhập thành công & thất bại (`LoginPage`).
3. CRUD User trên trang quản trị `/users` (`UserCrudPage`: Create, Read, Update, Delete).
Gắn group `smoke` cho các test chính để hỗ trợ chạy theo group trong TestNG / GitHub Actions.
```

---

## 2. So sánh Code AI sinh ra vs Code cuối cùng

| Thành phần | Code AI sinh ra ban đầu | Code cuối cùng đã chỉnh sửa | Lý do chỉnh sửa |
| :--- | :--- | :--- | :--- |
| `UserCrudPage.deleteUser()` | Chỉ click nút `button[type='submit']` trong form xóa rồi kiểm tra bảng ngay. | Bổ sung `wait.until(ExpectedConditions.alertIsPresent())` và `driver.switchTo().alert().accept()`. | Trong `admin/users.jsp` dòng 757 có `onclick="return confirm('Delete user ...?')"`, nếu không accept alert sẽ bị `UnhandledAlertException`. |
| `LoginPage.getErrorMessage()` | Tìm theo `By.id("error")`. | Đổi thành `By.cssSelector(".error")` kèm `WebDriverWait`. | Trong `user/login.jsp` dòng 244 dùng `<div class="error">`, không phải `id`. |
| `MusicWebSeleniumTest.setup()` | Khởi tạo `new ChromeDriver()` cố định không có headless option. | Đọc `-DbaseUrl`, `-DadminUser`, `-DadminPass`, `-Dheadless`. | Giúp chạy trực quan trên máy cá nhân (Eclipse) và chạy được headless trên CI/CD (Y5). |
