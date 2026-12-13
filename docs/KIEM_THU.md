# Kết quả kiểm thử — bản bổ sung

`mvn package` thành công trên Java 21, biên dịch target Java 17.
13 ca kiểm thử: 0 lỗi, 0 thất bại, 0 bỏ qua.

- Đăng nhập thật với BCrypt; session chứa username/role; mật khẩu sai bị từ chối.
- Chuyển khách tới login, chặn nhân viên truy cập các URL HR (kể cả xuất CSV), kiểm tra CSRF.
- Render danh sách, biểu mẫu, dashboard, danh mục, nghỉ phép, bảng lương và đổi mật khẩu.
- Thêm tài khoản, cập nhật, tìm kiếm, validation và nghỉ việc giữ hồ sơ; không cho nghỉ HR.
- Hồ sơ bỏ qua tham số giả mạo lương/vai trò/danh tính.
- Lương 18 triệu × 13/26 + 1 triệu − 500 nghìn = 9,5 triệu; nhập lại cùng kỳ không tạo bản ghi trùng; xuất CSV; từ chối kỳ tháng 13.
- Không xóa phòng ban đang được sử dụng.
- Gửi đơn nghỉ, từ chối ngày kết thúc trước ngày bắt đầu; nhân viên không xem đơn người khác; HR duyệt và không thể đổi quyết định đã chốt.
- Đổi mật khẩu kiểm tra mật khẩu cũ; phiên tài khoản đã nghỉ bị chặn.
- Migration dữ liệu cũ sang users và danh mục giữ nguyên hash mật khẩu, tên phòng ban, trạng thái; chạy lại không nhân bản dữ liệu.

DB kiểm thử: H2 chế độ tương thích MySQL. Chưa kiểm thử trực tiếp MySQL/Docker.
MockMvc kiểm tra HTTP và render template, không dùng trình duyệt để đánh giá hiển thị trực quan.
