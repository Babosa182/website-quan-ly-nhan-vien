package vn.haanh.hr;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
public class EmployeeForm {
 @NotBlank(message="Nhập mã nhân viên") @Pattern(regexp="[a-zA-Z0-9._-]{3,30}",message="Mã gồm 3–30 ký tự chữ, số, dấu chấm, gạch dưới hoặc gạch ngang") public String username;
 @Size(max=72,message="Mật khẩu tối đa 72 ký tự") public String password="";
 @NotBlank(message="Nhập họ tên") @Size(max=100) public String fullName;
 @NotBlank(message="Nhập email") @Email(message="Email không hợp lệ") @Size(max=120) public String email;
 @Pattern(regexp="[+0-9 ()-]{0,20}",message="Số điện thoại không hợp lệ") public String phone="";
 @Size(max=255) public String address="";
 @NotBlank(message="Nhập phòng ban") @Size(max=80) public String department;
 @NotBlank(message="Nhập chức vụ") @Size(max=80) public String position;
 @NotNull(message="Nhập lương") @DecimalMin(value="0",message="Lương không được âm") @Digits(integer=13,fraction=2) public BigDecimal salary;
 @org.springframework.format.annotation.DateTimeFormat(iso=org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
 @NotNull(message="Chọn ngày vào làm") public LocalDate joinDate;
 public String getUsername(){return username;} public void setUsername(String v){username=v;}
 public String getPassword(){return password;} public void setPassword(String v){password=v;}
 public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
 public String getEmail(){return email;} public void setEmail(String v){email=v;}
 public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
 public String getAddress(){return address;} public void setAddress(String v){address=v;}
 public String getDepartment(){return department;} public void setDepartment(String v){department=v;}
 public String getPosition(){return position;} public void setPosition(String v){position=v;}
 public BigDecimal getSalary(){return salary;} public void setSalary(BigDecimal v){salary=v;}
 public LocalDate getJoinDate(){return joinDate;} public void setJoinDate(LocalDate v){joinDate=v;}
 public static EmployeeForm from(Employee e){
  EmployeeForm f=new EmployeeForm(); f.username=e.getUsername(); f.fullName=e.getFullName(); f.email=e.getEmail(); f.phone=e.getPhone(); f.address=e.getAddress(); f.department=e.getDepartment(); f.position=e.getPosition(); f.salary=e.getSalary(); f.joinDate=e.getJoinDate(); return f;
 }
}
