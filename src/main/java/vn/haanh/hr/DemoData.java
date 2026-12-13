package vn.haanh.hr;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.math.BigDecimal;
import java.time.LocalDate;
@Component
@ConditionalOnProperty(name="app.seed-enabled",havingValue="true")
public class DemoData implements CommandLineRunner {
 private final EmployeeRepository repo;private final PasswordEncoder encoder; private final DepartmentRepository departments; private final PositionRepository positions;
 public DemoData(EmployeeRepository repo,PasswordEncoder encoder,DepartmentRepository departments,PositionRepository positions){this.repo=repo;this.encoder=encoder;this.departments=departments;this.positions=positions;}
 public void run(String... args){if(repo.count()>0)return;
  add("hr","Nguyễn Hà Anh","Nhân sự","Trưởng phòng HR",25000000,"HR");
  add("nv001","Trần Minh Anh","Kỹ thuật","Lập trình viên",18000000,"EMPLOYEE");
  add("nv002","Nguyễn Hoàng Nam","Kinh doanh","Chuyên viên kinh doanh",15000000,"EMPLOYEE");
  add("nv003","Lê Thu Hà","Kế toán","Kế toán viên",14000000,"EMPLOYEE");
  add("nv004","Phạm Đức Huy","Kỹ thuật","Kiểm thử phần mềm",16000000,"EMPLOYEE");
  add("nv005","Vũ Ngọc Linh","Nhân sự","Chuyên viên tuyển dụng",13500000,"EMPLOYEE");
 }
 private void add(String username,String name,String department,String position,int salary,String role){
  Employee e=new Employee();e.setUsername(username);e.setPassword(encoder.encode("HR".equals(role)?"Hr@123456":"Nv@123456"));e.setFullName(name);e.setEmail(username+"@example.com");e.setPhone("0901234567");e.setAddress("Hà Nội");e.setDepartment(departments.findByName(department).orElseGet(()->departments.save(new Department(department))));e.setPosition(positions.findByName(position).orElseGet(()->positions.save(new Position(position))));e.setSalary(BigDecimal.valueOf(salary));e.setJoinDate(LocalDate.of(2024,9,1));e.setRole(role);repo.save(e);
 }
}
