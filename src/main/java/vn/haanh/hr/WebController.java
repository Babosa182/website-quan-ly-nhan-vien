package vn.haanh.hr;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.BindingResult;
import org.springframework.data.domain.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.dao.DataIntegrityViolationException;
@Controller
public class WebController {
 private final EmployeeRepository repo;private final EmployeeService service; private final DepartmentRepository departments; private final PositionRepository positions;
 public WebController(EmployeeRepository repo,EmployeeService service,DepartmentRepository departments,PositionRepository positions){this.repo=repo;this.service=service;this.departments=departments;this.positions=positions;}
 @ModelAttribute public void common(Model m,Principal p){m.addAttribute("departmentOptions",departments.findAll());m.addAttribute("positionOptions",positions.findAll());if(p!=null){Employee e=service.current(p.getName());m.addAttribute("viewer",e);m.addAttribute("isHr","HR".equals(e.getRole()));}}
 @GetMapping("/login") public String login(){return "login";}
 @GetMapping("/") public String home(Principal p){return "redirect:"+("HR".equals(service.current(p.getName()).getRole())?"/hr/dashboard":"/profile");}
 @GetMapping("/hr/employees") public String list(@RequestParam(defaultValue="") String q,@RequestParam(defaultValue="") String department,@RequestParam(defaultValue="0") int page,Model m){
  m.addAttribute("employees",repo.search(q.trim(),department,PageRequest.of(Math.max(0,page),8,Sort.by("id").descending())));m.addAttribute("q",q);m.addAttribute("department",department);m.addAttribute("departments",repo.departments());m.addAttribute("count",repo.countByActiveTrue());m.addAttribute("totalSalary",repo.totalSalary());return "employees";
 }
 @GetMapping("/hr/employees/new") public String create(Model m){EmployeeForm f=new EmployeeForm();f.joinDate=java.time.LocalDate.now();m.addAttribute("form",f);m.addAttribute("editing",false);return "employee-form";}
 @GetMapping("/hr/employees/{id}/edit") public String edit(@PathVariable Long id,Model m){m.addAttribute("form",EmployeeForm.from(service.get(id)));m.addAttribute("editing",true);m.addAttribute("id",id);return "employee-form";}
 @PostMapping("/hr/employees") public String add(@Valid @ModelAttribute("form") EmployeeForm f,BindingResult errors,Model m,RedirectAttributes flash){return save(null,f,errors,m,flash);}
 @PostMapping("/hr/employees/{id}") public String update(@PathVariable Long id,@Valid @ModelAttribute("form") EmployeeForm f,BindingResult errors,Model m,RedirectAttributes flash){return save(id,f,errors,m,flash);}
 private String save(Long id,EmployeeForm f,BindingResult errors,Model m,RedirectAttributes flash){
  if(f.department!=null && departments.findByName(f.department).isEmpty())errors.rejectValue("department","invalid","Chọn phòng ban trong danh mục");
  if(f.position!=null && positions.findByName(f.position).isEmpty())errors.rejectValue("position","invalid","Chọn chức vụ trong danh mục");
  if(id!=null && !service.get(id).getUsername().equals(f.username))errors.rejectValue("username","immutable","Không thể thay đổi mã nhân viên");
  if(id==null && repo.existsByUsername(f.username))errors.rejectValue("username","duplicate","Mã nhân viên đã tồn tại");
  if((id==null || (f.password!=null&&!f.password.isBlank())) && (f.password==null||f.password.length()<8))errors.rejectValue("password","weak","Mật khẩu cần ít nhất 8 ký tự");
  if(f.password!=null && f.password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72)errors.rejectValue("password","long","Mật khẩu tối đa 72 byte UTF-8");
  m.addAttribute("editing",id!=null);m.addAttribute("id",id);
  if(errors.hasErrors())return "employee-form";
  try{service.save(id,f);}catch(DataIntegrityViolationException ex){errors.rejectValue("username","duplicate","Mã nhân viên đã tồn tại");return "employee-form";}
  flash.addFlashAttribute("success",id==null?"Đã thêm nhân viên và tạo tài khoản.":"Đã cập nhật nhân viên.");return "redirect:/hr/employees";
 }
 @PostMapping("/hr/employees/{id}/delete") public String delete(@PathVariable Long id,RedirectAttributes f){service.delete(id);f.addFlashAttribute("success","Đã chuyển nhân viên sang trạng thái nghỉ việc.");return "redirect:/hr/employees";}
 @GetMapping("/profile") public String profile(Principal p,Model m){Employee e=service.current(p.getName());ProfileForm f=new ProfileForm();f.setEmail(e.getEmail());f.setPhone(e.getPhone());f.setAddress(e.getAddress());m.addAttribute("form",f);return "profile";}
 @PostMapping("/profile") public String profileSave(Principal p,@Valid @ModelAttribute("form") ProfileForm f,BindingResult errors,RedirectAttributes flash){if(errors.hasErrors())return "profile";service.updateProfile(p.getName(),f);flash.addFlashAttribute("success","Đã lưu thông tin cá nhân.");return "redirect:/profile";}
}
