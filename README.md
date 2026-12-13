# HaAnh HR — Website quản lý nhân viên

Đồ án môn **Kỹ thuật lập trình hướng đối tượng**.

- Sinh viên: **Nguyễn Hà Anh**
- MSV: **K24DTCN001**
- Lớp: **D24TXCN01-K**
- Công nghệ: Java 17+, Spring Boot 3.5, Spring MVC, Spring Security, Spring Data JPA, Thymeleaf, MySQL.

## Chức năng theo đề bài

| Vai trò | Chức năng |
|---|---|
| HR | Đăng nhập/đăng xuất; xem danh sách; thêm, sửa, cho nhân viên nghỉ việc; tìm theo tên, mã, email; lọc phòng ban; danh mục phòng ban/chức vụ; duyệt nghỉ phép; tính lương, xuất CSV; dashboard |
| Nhân viên | Đăng nhập/đăng xuất; xem hồ sơ, lương và công việc của chính mình; sửa email, điện thoại, địa chỉ; đổi mật khẩu; gửi và theo dõi đơn nghỉ phép |

HR tạo tài khoản cùng lúc thêm nhân viên, đặt lại mật khẩu qua màn hình sửa. Mã đăng nhập không đổi. Nhân viên không được tự sửa lương, chức vụ, phòng ban hoặc vai trò. Tài khoản HR không được cho nghỉ việc qua giao diện này. Nhân viên nghỉ việc được giữ hồ sơ và lịch sử, tài khoản bị khóa cả khi đang có phiên đăng nhập.

## Chạy nhanh file đã đóng gói

Có Java 17+ thì chạy tại thư mục project:

```bash
java -jar target/employee-management-1.0.0.jar
```

Mở **http://localhost:8080**. Lệnh này dùng chế độ demo H2. Không cần Maven để chạy JAR đã có.

## Cách 1 — Chạy đầy đủ Java + MySQL bằng Docker

Cài Docker có Docker Compose, mở terminal tại thư mục project:

```bash
docker compose up --build -d
```

Mở **http://localhost:8080**. Lần đầu cần tải image và thư viện. Theo dõi: `docker compose logs -f app`. Dừng: `docker compose down`. Dữ liệu MySQL được giữ trong volume `mysql-data`.

## Cách 2 — Chạy bằng IDE/Maven

Cần JDK 17 trở lên và Maven 3.9+. Mở `pom.xml` bằng IntelliJ IDEA hoặc VS Code Java.

```bash
mvn spring-boot:run
```

Mặc định dùng profile `demo`, lưu H2 tại `./data/hr` để chạy thử ngay không cần MySQL. Giao diện và chức năng tương tự profile MySQL. Khi nộp bài đúng yêu cầu DB, dùng cách 1 hoặc cấu hình MySQL bên dưới.

### Dùng MySQL với ứng dụng Java chạy trên máy

```bash
docker compose up -d mysql
```

Linux/macOS:

```bash
export SPRING_PROFILES_ACTIVE=mysql
export DB_USER=haanh
export DB_PASSWORD=haanh_local
export SEED_ENABLED=true
mvn spring-boot:run
```

PowerShell:

```powershell
$env:SPRING_PROFILES_ACTIVE="mysql"
$env:DB_USER="haanh"
$env:DB_PASSWORD="haanh_local"
$env:SEED_ENABLED="true"
mvn spring-boot:run
```

Nếu dùng MySQL đã cài sẵn, tạo database `haanh_hr` (utf8mb4), cấp quyền cho user và đặt `DB_URL`, `DB_USER`, `DB_PASSWORD` phù hợp. Hibernate tự tạo/cập nhật bảng. Schema tham khảo ở `docs/schema.sql`.

## Tài khoản dữ liệu mẫu

| Vai trò | Đăng nhập | Mật khẩu |
|---|---|---|
| HR | `hr` | `Hr@123456` |
| Nhân viên | `nv001` | `Nv@123456` |
| Nhân viên khác | `nv002` đến `nv005` | `Nv@123456` |

Dữ liệu mẫu chỉ được tạo khi `SEED_ENABLED=true` và bảng nhân viên trống (profile demo bật sẵn). Profile MySQL mặc định tắt seed; Docker Compose bật để tiện trình diễn. Đây là tài khoản phục vụ đồ án; đổi mật khẩu và cấu hình bí mật trước khi dùng thực tế. Font Google là tùy chọn; khi offline giao diện dùng font hệ thống.

## Kiểm thử và đóng gói

```bash
mvn test
mvn package
java -jar target/employee-management-1.0.0.jar
```

Bộ kiểm thử tích hợp dùng H2 trong bộ nhớ, kiểm tra trang HTML, CRUD, validation, CSRF, quyền HR và việc sửa hồ sơ không thể tác động đến lương/vai trò/người khác. MySQL cần kiểm tra thêm bằng cách chạy Docker ở trên.

## Cấu trúc và tài liệu

- `src/main/java/vn/haanh/hr`: entity, repository, service, controller, phân quyền, dữ liệu mẫu.
- `src/main/resources/templates`: các trang Thymeleaf bằng tiếng Việt.
- `src/main/resources/static/style.css`: giao diện responsive.
- `docs/BAO_CAO.md`: phân tích, thiết kế hướng đối tượng, luồng sử dụng, kịch bản bảo vệ.
- `docs/schema.sql`: cấu trúc dữ liệu MySQL tham khảo.

Ứng dụng dùng BCrypt, CSRF mặc định của Spring Security và phân quyền tại server. Thông tin lương không công khai. Đăng xuất qua POST. Project là đồ án chạy local, chưa gồm chấm công tự động, tính thuế hoặc triển khai production.

## Các chức năng bổ sung

- `/hr/dashboard`: COUNT nhân viên đang làm, COUNT đơn PENDING, SUM thực lĩnh tháng hiện tại và số phòng ban.
- `/hr/catalogs`: thêm/sửa/xóa phòng ban và chức vụ; không xóa danh mục đã có nhân viên tham chiếu (kể cả đã nghỉ). Sửa tên không làm mất liên kết.
- `/hr/employees`: tìm tên/mã/email kết hợp phòng ban, phân trang 8 dòng; danh mục chọn bằng dropdown; tạo hồ sơ và tài khoản `users` trong một giao dịch; xóa mềm bằng `active=false`.
- `/leaves`: nhân viên gửi ngày bắt đầu/kết thúc và lý do, chỉ xem đơn của mình. `/hr/leaves`: HR duyệt hoặc từ chối đơn đang chờ; trạng thái PENDING → APPROVED/REJECTED.
- `/hr/payroll`: nhập nhân viên, tháng/năm, ngày công, thưởng/phạt. Thực lĩnh = lương cơ bản × ngày công / 26 + thưởng − phạt; làm tròn phần lương theo công đến 2 chữ số. Ngày công 0–31, thưởng/phạt không âm. Một nhân viên chỉ có một bảng lương/kỳ; nhập lại sẽ cập nhật. Lưu ảnh chụp lương cơ bản để thay đổi lương nhân viên không tác động bảng lương cũ. Công thức chưa tính thuế/BHXH.
- Xuất CSV theo tháng/năm, có BOM UTF-8, escape dấu phẩy/ngoặc kép và bảo vệ ô văn bản bắt đầu bằng ký tự công thức. Excel có thể dùng Data → From Text/CSV và chọn dấu phẩy nếu thiết lập vùng không tự tách cột.
- `/password`: kiểm tra mật khẩu cũ BCrypt, xác nhận mật khẩu mới; `/profile` chỉ cho sửa liên hệ.
- Spring Security giữ xác thực trong HttpSession; session có `username` và `role` sau đăng nhập. `RoleFilter` kiểm tra trạng thái tài khoản và chặn `/hr/**`, đồng thời cấu hình Security kiểm tra quyền HR và CSRF.

## Nâng cấp dữ liệu phiên bản cũ

Dừng bản cũ và sao lưu DB trước lần chạy bản mới. `LegacyMigration` chạy trước Hibernate, tự chuẩn hóa phòng ban/chức vụ thành danh mục có ID, chuyển username/password/role từ employees sang users (giữ nguyên mã BCrypt), thêm khóa danh mục và trạng thái đang làm. Các cột chuỗi cũ được bỏ sau khi sao chép. Không cần xóa dữ liệu hoặc bật lại seed. Migration được kiểm thử bằng H2; MySQL cần kiểm tra trên bản sao DB trước khi dùng dữ liệu thật. Không chạy đồng thời hai phiên bản ứng dụng trên cùng DB.
