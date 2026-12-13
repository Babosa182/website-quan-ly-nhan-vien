# Báo cáo đồ án quản lý nhân sự

Nguyễn Hà Anh — K24DTCN001 — D24TXCN01-K

## Thiết kế

Java 17, Spring Boot MVC, Thymeleaf, JPA, Spring Security, H2 demo/MySQL. Controller nhận yêu cầu và kiểm tra dữ liệu; repository xử lý truy vấn; EmployeeService thực hiện giao dịch tạo/cập nhật nhân viên và hồ sơ. FeaturesController xử lý danh mục, mật khẩu, phép và lương trong giao dịch. Entity đóng gói thuộc tính, PasswordEncoder trừu tượng hóa BCrypt; repository kế thừa JpaRepository.

## Cơ sở dữ liệu

employees giữ hồ sơ, active, lương cơ bản và khóa ngoại department_id/position_id. departments và positions có tên duy nhất. users có employee_id vừa là PK vừa là FK, liên kết 1–1 với hồ sơ; JPA dùng SecondaryTable nên thêm Employee tạo cả hai bảng trong một giao dịch. leave_requests liên kết nhân viên, có ngày nghỉ, lý do, trạng thái và version chống duyệt đồng thời. payrolls liên kết nhân viên, duy nhất theo nhân viên/tháng/năm, giữ lương cơ bản tại thời điểm nhập và số tiền tính bằng BigDecimal. Chi tiết DDL: schema.sql.

## Phân quyền và phiên

Đăng nhập lưu SecurityContext cùng username/role trong HttpSession; đăng xuất POST hủy phiên. RoleFilter chặn URL HR và tài khoản đã nghỉ, Spring Security bảo vệ /hr/**. CSRF áp dụng cho POST. Mật khẩu BCrypt; đổi mật khẩu phải xác minh mật khẩu cũ. Đầu vào hồ sơ chỉ có email/phone/address, danh tính lấy từ Principal. Không cho tự sửa lương/phòng ban hoặc cấp quyền HR. Tất cả nội dung người dùng được hiển thị bằng th:text.

## Luồng nghiệp vụ

HR tạo danh mục, thêm nhân viên bằng dropdown, tạo tài khoản, tìm kiếm và điều chuyển. Cho nghỉ việc đổi active=false để giữ dữ liệu và khóa đăng nhập. Danh mục đang sử dụng không được xóa. Nhân viên gửi đơn PENDING, HR duyệt APPROVED hoặc REJECTED; không sửa lại đơn đã quyết định. HR chọn kỳ, nhập công/thưởng/phạt, lưu lương và xuất CSV. Dashboard truy vấn COUNT/SUM.

Thực lĩnh = lương cơ bản × ngày công / 26 + thưởng − phạt, làm tròn đến 2 số thập phân. Mỗi kỳ được nhập lại để cập nhật; thay đổi hồ sơ không tự tính lại bảng lương đã lưu. Quỹ lương dashboard chỉ tính những bảng lương đã nhập trong tháng hiện tại.

## Trình diễn

1. Đăng nhập HR, tạo/sửa danh mục, thêm nhân viên; kiểm tra dropdown và tìm kiếm kết hợp.
2. Đăng nhập nhân viên mới, sửa liên hệ, đổi mật khẩu, gửi nghỉ phép. Tự gõ URL /hr/payroll nhận 403.
3. HR duyệt phép, nhập 13 công với lương 18 triệu, thưởng 1 triệu và phạt 500 nghìn: thực lĩnh 9,5 triệu. Xuất CSV mở bằng Excel.
4. HR cho nhân viên nghỉ; hồ sơ/lịch sử vẫn còn và đăng nhập bị khóa.
5. Chạy mvn test. Migration dữ liệu cũ giữ nguyên mật khẩu và tên danh mục được kiểm thử riêng.

## Giới hạn

Chưa tính thuế, BHXH, phép năm còn lại hoặc chấm công tự động; 26 ngày là quy ước đồ án. Chưa có audit log và phân quyền HR chi tiết. Kiểm thử tự động dùng H2; MySQL chạy kiểm tra riêng bằng Docker Compose.
