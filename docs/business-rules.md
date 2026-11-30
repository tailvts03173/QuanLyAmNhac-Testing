# Business Rules – Dự án QuanLyAmNhac (MusicWeb)

Tài liệu đặc tả quy tắc nghiệp vụ trích xuất trực tiếp từ source code các Servlet/Controller và Entity/DAO của dự án `QuanLyAmNhac` (dùng làm ngữ cảnh RAG cho thiết kế Test Plan & Test Case).

**Lưu ý về phạm vi Y2:** Tài liệu này mô tả quy tắc nghiệp vụ rộng hơn bộ Test Case Y2 cuối cùng. Các quy tắc `BR-03` (HomeServlet), `BR-07` (PlaylistServlet) và `BR-08` (AddSongServlet) được giữ làm ngữ cảnh tham khảo RAG; chúng không thuộc phạm vi của 20 Test Case Y2 trong `docs/test-plan-and-cases.md`. Điều này không đồng nghĩa các chức năng tương ứng bị loại khỏi source code ứng dụng.

---

## 1. Quản lý Tài khoản & Xác thực (`auth/`)

### BR-01: Đăng nhập (`LoginServlet` – `/login`)
- **GET `/login`**: Forward tới `/user/login.jsp`.
- **POST `/login`**:
  - Nhận `username`, `password`. `username` được `.trim()`.
  - Nếu `username` null hoặc rỗng → không truy vấn DB, xem như đăng nhập thất bại.
  - Truy vấn `UserDAO.findByUsername(username)`.
  - Hợp lệ khi `user != null` và `password != null` và `password.equals(user.getPassword())`.
  - **Thành công**: Lưu `user` vào `HttpSession` (`session.setAttribute("user", user)`), redirect tới `/home`.
  - **Thất bại**: Gán `req.setAttribute("error", "Sai tài khoản hoặc mật khẩu!")`, forward về `/user/login.jsp`.

### BR-02: Đăng ký (`RegisterServlet` – `/register`)
- **GET `/register`**: Forward tới `/user/register.jsp`.
- **POST `/register`**:
  - Nhận `username`, `password`, `fullname`, `email` (đọc UTF-8; `username`, `fullname`, `email` được `.trim()`).
  - Kiểm tra trùng `username` bằng `UserDAO.exists(username)`:
    - Nếu đã tồn tại → gán `message = "Tên đăng nhập đã tồn tại!"`, forward về `/user/register.jsp`.
  - Kiểm tra trùng `email` bằng `UserDAO.findByEmail(email)`:
    - Nếu đã tồn tại → gán `message = "Email đã được sử dụng!"`, forward về `/user/register.jsp`.
  - Nếu hợp lệ: tạo `User` mới với `role = "USER"`, gọi `UserDAO.create(user)`, redirect tới `/login`.

---

## 2. Trang chủ, Tìm kiếm & Nghệ sĩ (`music/`)

### BR-03: Trang chủ (`HomeServlet` – `/home`)
- **GET `/home`**:
  - Kiểm tra đăng nhập: nếu `session == null` hoặc `session.getAttribute("user") == null` → redirect `/login`.
  - Nếu `action = "delete"` và có `id`: gọi `SongDao.delete(id)` và redirect `/home`.
  - Mặc định: tải danh sách nghệ sĩ (`ArtistDao.findAll()`) và danh sách bài hát đang hoạt động (`SongDao.findActiveSongs()`), forward tới `/views/home.jsp`.

### BR-04: Tìm kiếm bài hát (`SearchServlet` – `/search`)
- **GET `/search`**:
  - Nhận tham số `keyword`.
  - Nếu `keyword == null` hoặc `keyword.trim().isEmpty()` → gọi `SongDao.findAll()`.
  - Ngược lại → gọi `SongDao.search(keyword)` (tìm không phân biệt hoa thường theo `title`, `artist`, `genre` trên các bài hát có `active = true` và `approved = true`).
  - Gán `keyword`, `songs` vào request, forward tới `/views/home.jsp`.

### BR-05: Xem chi tiết Nghệ sĩ (`ArtistServlet` – `/artist`)
- **GET `/artist`**:
  - Hỗ trợ tra cứu theo `id` (`?id=...`) hoặc `name` (`?name=...`):
    - Nếu có `id`: parse `Long` → `ArtistDao.findById(id)`. Nếu `id` không phải số → trả về HTTP `400`.
    - Nếu có `name`: tìm `ArtistDao.findByName(name)`; nếu chưa có trong bảng `Artists`, tạo đối tượng `Artist` tạm với `name` đó.
    - Nếu không tìm thấy hoặc thiếu cả `id` và `name` → trả về HTTP `404`.
  - Lấy top 3 bài hát nổi bật (`active = true`, `approved = true`, sắp xếp theo `views` giảm dần) qua `SongDao.findTop3ByArtist(artistName)`.
  - Forward tới `/WEB-INF/views/artist.jsp`.

---

## 3. Yêu thích, Playlist & Thêm bài hát (`music/`)

### BR-06: Yêu thích / Bỏ yêu thích (`FavoriteServlet` – `/favorite`)
- **GET `/favorite`**:
  - Chưa đăng nhập (`session == null` hoặc `user == null`) → redirect `/login`.
  - Thiếu `songId` hoặc `songId` không phải số hoặc `SongDao.findById(songId) == null` → redirect `/home`.
  - Nếu đã thích (`FavoriteDAO.exists(user, song)`) → xóa (`FavoriteDAO.remove(user, song)`).
  - Nếu chưa thích → thêm (`FavoriteDAO.add(user, song)`).
  - Sau khi xử lý → redirect `/home`.

### BR-07: Xem Playlist cá nhân (`PlaylistServlet` – `/playlist`)
- **GET `/playlist`**:
  - Chưa đăng nhập (`session == null` hoặc `user == null`) → redirect `/login`.
  - Lấy danh sách yêu thích của user (`FavoriteDAO.findByUser(user)`), forward tới `/views/playlist.jsp`.

### BR-08: Thêm bài hát mới (`AddSongServlet` – `/add-song`)
- **POST `/add-song`** (Multipart upload):
  - Chưa đăng nhập → redirect `/login`.
  - Validate `title`, `artist`, `genre`: nếu null hoặc rỗng → redirect `/home?error=empty`.
  - Validate file nhạc `audioFile`: nếu null, rỗng hoặc không có tên file → redirect `/home?error=noaudio`.
  - Ảnh bìa `imageFile` (tùy chọn): nếu có thì lưu vào `/images`.
  - Bài hát mới tạo mặc định ở trạng thái chờ duyệt: `active = false`, `approved = false`, `views = 0`, gắn `user` hiện tại.
  - Lưu DB qua `SongDao.create(song)` và redirect `/home?message=pending`.

---

## 4. Phân quyền & Quản trị (`admin/`)

### BR-09: Trang quản trị Admin (`AdminController` – `/AdminController`)
- **GET `/AdminController`**:
  - Chỉ cho phép `user != null && "ADMIN".equals(user.getRole())`. Nếu không phải `ADMIN` → redirect `/home`.
  - Tải dữ liệu quản trị và forward tới `/admin/admin.jsp`.
- **POST `/AdminController`**:
  - Nếu không phải `ADMIN` → trả về HTTP `403 Forbidden`.

### BR-10: Duyệt / Từ chối bài hát (`ApprovalServlet` – `/approval`)
- **GET `/approval`**: Lấy danh sách bài hát chờ duyệt (`SongDao.findPendingSongs()`), forward tới `/admin/reports/song_approval.jsp`.
- **POST `/approval`**:
  - `action = "approveSelected"` / `"rejectSelected"`: duyệt hoặc từ chối hàng loạt theo `songIds`.
  - `action` bắt đầu bằng `"approve_"` / `"reject_"`: duyệt hoặc từ chối 1 bài hát theo ID.
  - Sau khi xử lý → redirect `/AdminController`.

### BR-11: Quản lý người dùng (`UserServlet` – `/users`)
- **GET `/users` & POST `/users`**:
  - Chưa đăng nhập (`session == null`) → redirect `/login`.
  - Không phải `ADMIN` (`!"ADMIN".equals(currentUser.getRole())`) → redirect `/home`.
  - Hỗ trợ xem chi tiết (`action=detail`), tạo mới (`action=new`), chỉnh sửa (`action=edit`), hoặc danh sách toàn bộ user (`/admin/users.jsp`).
