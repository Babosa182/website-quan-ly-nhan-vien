package vn.haanh.hr;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Service
public class EmployeeService {
 private final EmployeeRepository repo; private final PasswordEncoder encoder; private final DepartmentRepository departments; private final PositionRepository positions;
 public EmployeeService(EmployeeRepository repo,PasswordEncoder encoder,DepartmentRepository departments,PositionRepository positions){this.repo=repo;this.encoder=encoder;this.departments=departments;this.positions=positions;}
 public Employee get(Long id){return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));}
 public Employee current(String username){return repo.findByUsername(username).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));}
 @Transactional public void save(Long id,EmployeeForm f){
  Employee e=id==null?new Employee():get(id);
  if(id==null){e.setUsername(f.username);e.setRole("EMPLOYEE");}
  if(f.password!=null && !f.password.isBlank())e.setPassword(encoder.encode(f.password));
  e.setFullName(f.fullName.trim());e.setEmail(f.email.trim());e.setPhone(f.phone);e.setAddress(f.address);e.setDepartment(departments.findByName(f.department).orElseThrow());e.setPosition(positions.findByName(f.position).orElseThrow());e.setSalary(f.salary);e.setJoinDate(f.joinDate);repo.saveAndFlush(e);
 }
 @Transactional public void delete(Long id){Employee e=get(id);if("HR".equals(e.getRole()))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Không thể xóa tài khoản HR");e.setActive(false);}
 @Transactional public void updateProfile(String username,ProfileForm f){Employee e=current(username);e.setEmail(f.getEmail().trim());e.setPhone(f.getPhone());e.setAddress(f.getAddress());}
}
