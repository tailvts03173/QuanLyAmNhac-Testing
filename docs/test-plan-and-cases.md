# Test Plan & Bộ Test Case Chi Tiết – Dự án QuanLyAmNhac

## Phần 1: Test Plan Ngắn Gọn

### 1.1. Mục tiêu kiểm thử
Đảm bảo các chức năng cốt lõi của hệ thống web quản lý âm nhạc **QuanLyAmNhac** (xác thực người dùng, trang chủ, tìm kiếm, nghệ sĩ, yêu thích, thêm bài hát và quản trị Admin) hoạt động đúng theo quy tắc nghiệp vụ (`docs/business-rules.md`), không phát sinh lỗi 500 hoặc sai lệch phân quyền.

### 1.2. Phạm vi kiểm thử (In-Scope)
- **Xác thực:** `LoginServlet` (`/login`), `RegisterServlet` (`/register`)
- **Người dùng & Âm nhạc:** `HomeServlet` (`/home`), `SearchServlet` (`/search`), `ArtistServlet` (`/artist`), `FavoriteServlet` (`/favorite`), `PlaylistServlet` (`/playlist`), `AddSongServlet` (`/add-song`)
- **Quản trị Admin:** `AdminController` (`/AdminController`), `ApprovalServlet` (`/approval`), `UserServlet` (`/users`)

### 1.3. Kỹ thuật thiết kế Test Case áp dụng
1. **Phân vùng tương đương (Equivalence Partitioning - EP):** Chia dữ liệu đầu vào thành các nhóm hợp lệ / không hợp lệ.
2. **Phân tích giá trị biên (Boundary Value Analysis - BVA):** Kiểm tra chuỗi rỗng `""`, khoảng trắng `"   "`, `null`, ID = `0` / số âm / không tồn tại.
3. **Bảng quyết định (Decision Table - DT):** Kết hợp các điều kiện (trạng thái đăng nhập × vai trò `USER`/`ADMIN` × trạng thái dữ liệu trong DB).
4. **Đoán lỗi (Error Guessing - EG):** Dự đoán các lỗi thường gặp như trùng email khi đăng ký, `id` chứa chữ cái (`abc`), thiếu file upload.

### 1.4. Môi trường kiểm thử
- **Ngôn ngữ & Framework:** Java (JDK 21/25), Jakarta Servlet/JSP, Hibernate ORM 6.4.4.Final
- **Server & Database:** Apache Tomcat 11.0.21 (port 8080), Microsoft SQL Server (`MusicWeb`)
- **Công cụ kiểm thử tự động (Y3–Y4):** JUnit 5, Mockito (Unit Test Controller) & Selenium WebDriver (UI Automation Test)

### 1.5. Tiêu chí hoàn thành (Exit Criteria)
- 100% Test Case mức ưu tiên High (Đăng nhập, Đăng ký, Phân quyền, CRUD/Yêu thích) đạt **Pass**.
- Không còn lỗi nghiêm trọng (HTTP 500 / NullPointerException / rò rỉ quyền Admin).

---

## Phần 2: Bộ Test Case Chi Tiết (Controller / Servlet)

| TC ID | Chức năng / Method | Kỹ thuật | Điều kiện tiên quyết | Các bước thực hiện | Dữ liệu đầu vào | Kết quả mong đợi |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **TC_LG_01** | `LoginServlet.doPost` | EP | Tài khoản đã tồn tại trong bảng `Users` | 1. Gửi POST `/login` với `username`, `password` hợp lệ | `username="user1"`, `password="123456"` | Lưu `user` vào `session`, redirect tới `/home` |
| **TC_LG_02** | `LoginServlet.doPost` | EP | Tài khoản tồn tại | 1. Gửi POST `/login` với mật khẩu sai | `username="user1"`, `password="sai"` | Gán `error="Sai tài khoản hoặc mật khẩu!"`, forward về `/user/login.jsp` |
| **TC_LG_03** | `LoginServlet.doPost` | BVA | Không | 1. Gửi POST `/login` với `username` rỗng hoặc toàn khoảng trắng | `username="   "`, `password="123"` | Không crash, gán `error="Sai tài khoản hoặc mật khẩu!"`, forward về `/user/login.jsp` |
| **TC_LG_04** | `LoginServlet.doPost` | EG | Tài khoản tồn tại | 1. Gửi POST `/login` với `username` có khoảng trắng 2 đầu | `username=" user1 "`, `password="123456"` | `username` được trim, đăng nhập thành công, redirect `/home` |
| **TC_RG_01** | `RegisterServlet.doPost` | EP | `username` và `email` chưa có trong DB | 1. Gửi POST `/register` với đủ 4 trường hợp lệ | `username="newuser"`, `password="123"`, `fullname="Nguyen A"`, `email="new@gmail.com"` | Tạo `User` với `role="USER"`, lưu DB, redirect `/login` |
| **TC_RG_02** | `RegisterServlet.doPost` | EP | `username="user1"` đã tồn tại | 1. Gửi POST `/register` với `username` bị trùng | `username="user1"`, `email="khac@gmail.com"` | Không lưu DB, gán `message="Tên đăng nhập đã tồn tại!"`, forward `/user/register.jsp` |
| **TC_RG_03** | `RegisterServlet.doPost` | EG | `email="a@gmail.com"` đã tồn tại | 1. Gửi POST `/register` với `username` mới nhưng `email` trùng | `username="user_moi"`, `email="a@gmail.com"` | Không văng lỗi SQL 500, gán `message="Email đã được sử dụng!"`, forward `/user/register.jsp` |
| **TC_HM_01** | `HomeServlet.doGet` | DT | Chưa đăng nhập (`session == null` hoặc không có `user`) | 1. Gửi GET `/home` | Không có session `user` | Redirect tới `/login` |
| **TC_HM_02** | `HomeServlet.doGet` | DT | Đã đăng nhập | 1. Gửi GET `/home` (không có `action`) | Session có `user` | Tải `artists`, `songs` (active), forward `/views/home.jsp` |
| **TC_SR_01** | `SearchServlet.doGet` | EP | Có bài hát active & approved trong DB | 1. Gửi GET `/search?keyword=tinh` | `keyword="tinh"` | Gọi `SongDao.search("tinh")`, trả về danh sách khớp, forward `/views/home.jsp` |
| **TC_SR_02** | `SearchServlet.doGet` | BVA | Có bài hát trong DB | 1. Gửi GET `/search` với `keyword` rỗng hoặc `null` | `keyword=""` | Gọi `SongDao.findAll()`, trả về toàn bộ danh sách, forward `/views/home.jsp` |
| **TC_AR_01** | `ArtistServlet.doGet` | EP | Artist ID=1 tồn tại | 1. Gửi GET `/artist?id=1` | `id="1"` | Tải `artist`, `songs` (top 3), forward `/WEB-INF/views/artist.jsp` |
| **TC_AR_02** | `ArtistServlet.doGet` | EP | Có bài hát của nghệ sĩ `"Sơn Tùng M-TP"` | 1. Gửi GET `/artist?name=Sơn Tùng M-TP` | `name="Sơn Tùng M-TP"` | Trả về thông tin nghệ sĩ và top bài hát, forward `/WEB-INF/views/artist.jsp` |
| **TC_AR_03** | `ArtistServlet.doGet` | EG | Không | 1. Gửi GET `/artist?id=abc` | `id="abc"` | Trả về HTTP `400` (`Invalid artist id`) |
| **TC_AR_04** | `ArtistServlet.doGet` | BVA | Không có Artist ID=9999 | 1. Gửi GET `/artist?id=9999` | `id="9999"` | Trả về HTTP `404` (`Artist not found`) |
| **TC_FV_01** | `FavoriteServlet.doGet` | DT | Chưa đăng nhập | 1. Gửi GET `/favorite?songId=1` | Không có session `user` | Redirect tới `/login` |
| **TC_FV_02** | `FavoriteServlet.doGet` | DT | Đã đăng nhập, bài hát ID=1 chưa được thích | 1. Gửi GET `/favorite?songId=1` | Session `user`, `songId="1"` | Gọi `favoriteDAO.add(user, song)`, redirect `/home` |
| **TC_FV_03** | `FavoriteServlet.doGet` | DT | Đã đăng nhập, bài hát ID=1 đã được thích | 1. Gửi GET `/favorite?songId=1` | Session `user`, `songId="1"` | Gọi `favoriteDAO.remove(user, song)`, redirect `/home` |
| **TC_FV_04** | `FavoriteServlet.doGet` | EG | Đã đăng nhập | 1. Gửi GET `/favorite?songId=abc` | `songId="abc"` | Không văng exception 500, redirect an toàn về `/home` |
| **TC_AS_01** | `AddSongServlet.doPost` | EP | Đã đăng nhập | 1. Gửi POST `/add-song` với đủ `title`, `artist`, `genre` và `audioFile` | `title="Nhac Moi"`, `artist="Ca Si"`, `genre="Pop"`, `audioFile` hợp lệ | Lưu bài hát với `active=false`, `approved=false`, `views=0`, redirect `/home?message=pending` |
| **TC_AS_02** | `AddSongServlet.doPost` | BVA | Đã đăng nhập | 1. Gửi POST `/add-song` với `title=""` | `title=""`, `artist="Ca Si"`, `genre="Pop"` | Không lưu DB, redirect `/home?error=empty` |
| **TC_AD_01** | `AdminController.doGet` | DT | Đăng nhập bằng tài khoản `role="USER"` | 1. Gửi GET `/AdminController` | Session `user` (`role="USER"`) | Chặn truy cập, redirect về `/home` |
| **TC_AD_02** | `AdminController.doPost` | DT | Đăng nhập bằng tài khoản `role="USER"` | 1. Gửi POST `/AdminController` | Session `user` (`role="USER"`) | Trả về HTTP `403 Forbidden` |
| **TC_AP_01** | `ApprovalServlet.doPost` | EP | Đã đăng nhập `ADMIN`, có bài hát chờ duyệt ID=5 | 1. Gửi POST `/approval` với `action="approve_5"` | `action="approve_5"` | Gọi `SongDao.approveSong(5L)`, redirect `/AdminController` |

---

## Phần 3: Kết quả thực thi (Y3 & Y4)

- **Unit Test (JUnit 5 + Mockito – Y3):** 20/20 test cases **PASS** (bao gồm `LoginServletTest`, `RegisterServletTest`, `FavoriteServletTest`, `SearchServletTest`, `ArtistServletTest`, `AdminControllerTest`, `ApprovalServletTest`).
- **UI Automation Test (Selenium WebDriver + TestNG – Y4):** 4/4 test cases **PASS** (`testRegisterSuccess`, `testLoginSuccess`, `testLoginFailWrongPassword`, `testAdminCrudUser`).

