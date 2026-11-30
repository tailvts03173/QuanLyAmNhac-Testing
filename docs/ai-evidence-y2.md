# Minh chứng sử dụng AI – Giai đoạn Thiết kế Test Plan & Test Case (Y2 & Y6)

- **Giai đoạn:** Thiết kế Test Case & Test Plan
- **Kỹ thuật AI áp dụng:** Gen AI + kỹ thuật RAG (cung cấp tài liệu Business Rules từ source code thật trong `docs/business-rules.md`)

---

## 1. Prompt đã sử dụng (kèm ngữ cảnh RAG)

**Tài liệu đính kèm làm nguồn RAG:** `docs/business-rules.md` (trích xuất từ các Servlet trong `src/main/java/`)

**Prompt:**
```text
Dựa trên tài liệu Business Rules (`docs/business-rules.md`) và cấu trúc các Servlet của dự án QuanLyAmNhac được cung cấp trong ngữ cảnh (RAG), hãy:
1. Viết một Test Plan ngắn gọn (Mục tiêu, Phạm vi kiểm thử, Kỹ thuật thiết kế áp dụng, Môi trường, Tiêu chí hoàn thành).
2. Thiết kế bộ Test Case chi tiết cho các phương thức trong Controller/Servlet: LoginServlet, RegisterServlet, HomeServlet, SearchServlet, ArtistServlet, FavoriteServlet, AddSongServlet, AdminController, ApprovalServlet.
3. Áp dụng rõ các kỹ thuật thiết kế test case: Phân vùng tương đương (EP), Giá trị biên (BVA), Bảng quyết định (DT), Đoán lỗi (EG).
4. Xuất bảng Test Case gồm các cột: TC ID | Chức năng / Method | Kỹ thuật | Điều kiện tiên quyết | Các bước thực hiện | Dữ liệu đầu vào | Kết quả mong đợi.
Chỉ bám sát logic thực tế trong Business Rules, không tự bịa thêm rule không có trong code.
```

**Ghi chú về phạm vi:** Prompt trên được dùng để tạo bản nháp ban đầu với danh sách chức năng rộng. Sau khi rà soát phạm vi cần nộp cho Y2, người học chốt bộ kiểm thử tập trung vào các nhóm chức năng có Test Case và JUnit tương ứng; `HomeServlet` và `AddSongServlet` không nằm trong phạm vi Test Case cuối cùng. `PlaylistServlet` cũng không được đưa vào bộ Test Case Y2. Các quy tắc liên quan vẫn được giữ trong `docs/business-rules.md` làm ngữ cảnh tham khảo RAG, không có nghĩa các chức năng này bị xóa khỏi ứng dụng.

---

## 2. Phiên bản AI sinh ra (Bản gốc)

*(Tóm tắt output gốc trước khi rà soát lại với source code)*:
- AI sinh Test Plan gồm 5 mục cơ bản (Mục tiêu, Phạm vi, Kỹ thuật, Môi trường, Tiêu chí).
- AI sinh 18 Test Case cho các chức năng chính, nhưng có một số điểm chưa khớp hoặc còn thiếu so với code thực tế:
  1. Ở chức năng Đăng ký, AI giả định có kiểm tra độ dài mật khẩu `>= 6 ký tự` và định dạng email `@gmail.com` bằng regex.
  2. Ở chức năng Đăng nhập, AI ghi thông báo lỗi chung chung `"Invalid username or password"` thay vì chuỗi tiếng Việt chính xác trong code.
  3. AI chưa tách riêng case `id` không phải số (`id=abc`) cho `ArtistServlet` và `songId` không phải số cho `FavoriteServlet`.
  4. AI chưa có Test Case kiểm tra chặn quyền `403 Forbidden` khi `USER` gọi `POST /AdminController`.

---

## 3. Phiên bản bạn chỉnh sửa (Bản cuối cùng trong `docs/test-plan-and-cases.md`)

Sau khi đối chiếu với source code thực tế và chốt phạm vi Y2, mình đã chỉnh sửa và hoàn thiện thành **20 Test Case** trong `docs/test-plan-and-cases.md`:
1. **Loại bỏ rule AI tự suy diễn:** Bỏ giả định check độ dài mật khẩu `>= 6 ký tự` ở `RegisterServlet` vì code thực tế chưa validate độ dài mật khẩu; giữ đúng rule kiểm tra trùng `username` và trùng `email`.
2. **Chuẩn hóa thông báo lỗi khớp 100% với code:**
   - `LoginServlet`: `"Sai tài khoản hoặc mật khẩu!"`
   - `RegisterServlet`: `"Tên đăng nhập đã tồn tại!"` và `"Email đã được sử dụng!"`
3. **Bổ sung các Test Case biên & đoán lỗi thực tế:**
   - `TC_LG_04`: `username` có khoảng trắng 2 đầu được `.trim()`.
   - `TC_RG_03`: Trùng `email` không văng lỗi SQL `500` mà báo `"Email đã được sử dụng!"`.
   - `TC_AR_02`, `TC_AR_03`, `TC_AR_04`: Hỗ trợ `?name=...`, trả `400` khi `id="abc"`, trả `404` khi `id` không tồn tại.
   - `TC_FV_04`: `songId="abc"` redirect an toàn về `/home`.
   - `TC_AD_01`, `TC_AD_02`: Kiểm tra phân quyền `USER` bị redirect `/home` (GET) và `403 Forbidden` (POST) ở `AdminController`.
4. **Thu hẹp phạm vi bộ Test Case Y2 còn 20 case:** Loại khỏi bảng cuối cùng 4 case `TC_HM_01`, `TC_HM_02`, `TC_AS_01`, `TC_AS_02` (tương ứng `HomeServlet` và `AddSongServlet`). `PlaylistServlet` không có Test Case trong bộ cuối cùng nên cũng không liệt kê trong phạm vi kiểm thử Y2. Các business rule tương ứng vẫn được giữ làm tài liệu tham khảo RAG.
