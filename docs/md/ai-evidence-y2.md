# Minh chứng sử dụng AI – Thiết kế Test Plan & Test Case (Y2 và Y6)

## Thông tin công cụ AI

- **Công cụ do người học xác nhận:** Gemini.
- **Model/phiên bản do người học cung cấp:** `Gemini 4 Hydrogen`.
- **Lưu ý về tính xác minh:** Tên model/phiên bản ở trên được ghi theo xác nhận của người học; hồ sơ project hiện chưa kèm ảnh màn hình bộ chọn model hoặc bản xuất cuộc trò chuyện để đối chiếu độc lập.
- **Kỹ thuật:** Gen AI kết hợp RAG. Tài liệu `docs/business-rules.md` được dùng làm ngữ cảnh nghiệp vụ; tài liệu này tổng hợp quy tắc từ source code của dự án.

---

## 1. Prompt được lưu trong hồ sơ project (kèm ngữ cảnh RAG)

**Nguồn RAG được ghi nhận:** `docs/business-rules.md` và cấu trúc các Servlet trong `src/main/java/`.

```text
Dựa trên tài liệu Business Rules (`docs/business-rules.md`) và cấu trúc các Servlet của dự án QuanLyAmNhac được cung cấp trong ngữ cảnh (RAG), hãy:
1. Viết một Test Plan ngắn gọn (Mục tiêu, Phạm vi kiểm thử, Kỹ thuật thiết kế áp dụng, Môi trường, Tiêu chí hoàn thành).
2. Thiết kế bộ Test Case chi tiết cho các phương thức trong Controller/Servlet: LoginServlet, RegisterServlet, HomeServlet, SearchServlet, ArtistServlet, FavoriteServlet, AddSongServlet, AdminController, ApprovalServlet.
3. Áp dụng rõ các kỹ thuật thiết kế test case: Phân vùng tương đương (EP), Giá trị biên (BVA), Bảng quyết định (DT), Đoán lỗi (EG).
4. Xuất bảng Test Case gồm các cột: TC ID | Chức năng / Method | Kỹ thuật | Điều kiện tiên quyết | Các bước thực hiện | Dữ liệu đầu vào | Kết quả mong đợi.
Chỉ bám sát logic thực tế trong Business Rules, không tự bịa thêm rule không có trong code.
```

**Phạm vi của prompt:** Đây là prompt của bản nháp ban đầu với danh sách chức năng rộng. Sau khi đối chiếu source code và thống nhất phạm vi nộp, bộ Test Case cuối cùng được thu hẹp còn 20 case. `HomeServlet`, `AddSongServlet` và `PlaylistServlet` không thuộc bảng Test Case cuối cùng của Y2; business rule liên quan vẫn có thể được giữ trong tài liệu RAG để tham khảo.

## 2. Phiên bản AI sinh ra – thông tin còn lưu trong hồ sơ

Hồ sơ project hiện lưu **bản tóm tắt output AI**, không lưu toàn văn phản hồi gốc của Gemini. Theo phần tóm tắt đã lưu:

- AI tạo Test Plan với 5 mục: Mục tiêu, Phạm vi, Kỹ thuật, Môi trường và Tiêu chí hoàn thành.
- Bản nháp ban đầu được ghi nhận có 18 Test Case.
- Các điểm cần người học kiểm chứng/chỉnh sửa:
  1. AI giả định có kiểm tra mật khẩu `>= 6` ký tự và email theo mẫu `@gmail.com`, trong khi các rule đó không được xác nhận bởi source code được rà soát.
  2. AI dùng thông báo tiếng Anh chung chung `Invalid username or password` thay vì thông báo thực tế trong ứng dụng.
  3. AI chưa tách riêng trường hợp `id` không phải số cho `ArtistServlet` và `songId` không phải số cho `FavoriteServlet`.
  4. AI chưa đưa case kiểm tra quyền `403 Forbidden` khi USER gọi `POST /AdminController`.

**Giới hạn minh chứng:** Đây là tóm tắt được ghi trong tài liệu project, không phải bản chép toàn văn output AI. Không bổ sung nội dung được cho là output gốc nếu chưa có bản chat/export gốc.

## 3. Phiên bản người học đã rà soát và chỉnh sửa

Bản cuối cùng được lưu tại `docs/test-plan-and-cases.md`, gồm **20 Test Case**. Các thay đổi được ghi nhận:

1. **Loại rule AI suy diễn:** Không giữ giả định kiểm tra độ dài mật khẩu `>= 6` ký tự nếu source code không thực hiện kiểm tra đó.
2. **Chuẩn hóa thông báo lỗi theo ứng dụng:**
   - `LoginServlet`: `Sai tài khoản hoặc mật khẩu!`
   - `RegisterServlet`: `Tên đăng nhập đã tồn tại!` và `Email đã được sử dụng!`
3. **Bổ sung trường hợp biên/đoán lỗi có căn cứ từ code:**
   - `TC_LG_04`: username có khoảng trắng ở hai đầu được xử lý bằng trim.
   - `TC_RG_03`: email trùng được xử lý thành thông báo nghiệp vụ thay vì lỗi SQL 500.
   - `TC_AR_02`, `TC_AR_03`, `TC_AR_04`: tìm nghệ sĩ theo name, id không phải số trả 400, id không tồn tại trả 404.
   - `TC_FV_04`: `songId` không phải số được xử lý an toàn.
   - `TC_AD_01`, `TC_AD_02`: kiểm tra quyền USER với GET và POST tới `AdminController`.
4. **Chốt phạm vi 20 case:** Loại khỏi bảng cuối cùng `TC_HM_01`, `TC_HM_02`, `TC_AS_01`, `TC_AS_02`. Không đưa `PlaylistServlet` vào bảng Test Case cuối cùng.

## 4. Minh chứng hiện có và phần cần lưu thêm

**Hiện có trong project:**
- Prompt và nguồn RAG được ghi trong file này.
- Tài liệu `docs/business-rules.md`.
- Bản Test Plan và 20 Test Case cuối cùng trong `docs/test-plan-and-cases.md`.
- Tóm tắt các điểm AI sinh chưa khớp và quyết định chỉnh sửa của người học.

**Để hồ sơ Y6 đầy đủ hơn khi nộp/bảo vệ, nên lưu thêm:**
- Ảnh chụp hoặc bản export cuộc trò chuyện Gemini thể hiện model được chọn (`Gemini 4 Hydrogen` theo thông tin người học cung cấp), prompt thực tế và output gốc.
- Nếu output gốc dài, lưu toàn bộ vào phụ lục riêng; không thay thế bằng bản tóm tắt này.

