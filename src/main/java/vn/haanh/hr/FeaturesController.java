package vn.haanh.hr;
import java.math.BigDecimal;
import java.time.*;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller
@Transactional
public class FeaturesController {
 private final EmployeeRepository employees; private final EmployeeService service; private final DepartmentRepository departments; private final PositionRepository positions; private final LeaveRepository leaves; private final PayrollRepository payrolls; private final PasswordEncoder encoder;
 public FeaturesController(EmployeeRepository e,EmployeeService s,DepartmentRepository d,PositionRepository p,LeaveRepository l,PayrollRepository w,PasswordEncoder encoder){employees=e;service=s;departments=d;positions=p;leaves=l;payrolls=w;this.encoder=encoder;}
 @ModelAttribute void common(Model m,Principal p){if(p!=null){Employee e=service.current(p.getName());m.addAttribute("viewer",e);m.addAttribute("isHr","HR".equals(e.getRole()));}}
 private String fail(RedirectAttributes f,String message,String url){f.addFlashAttribute("error",message);return "redirect:"+url;}
 @GetMapping("/password") String password(){return "password";}
 @PostMapping("/password") String passwordSave(Principal p,@RequestParam String oldPassword,@RequestParam String newPassword,@RequestParam String confirmPassword,RedirectAttributes f){
  Employee e=service.current(p.getName());
  if(!encoder.matches(oldPassword,e.getPassword()))return fail(f,"Mật khẩu cũ không đúng.","/password");
  if(newPassword.length()<8 || newPassword.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72 || !newPassword.equals(confirmPassword))return fail(f,"Mật khẩu mới cần ít nhất 8 ký tự, tối đa 72 byte và xác nhận khớp.","/password");
  e.setPassword(encoder.encode(newPassword));f.addFlashAttribute("success","Đã đổi mật khẩu.");return "redirect:/password";
 }
 @GetMapping("/hr/dashboard") String dashboard(Model m){LocalDate now=LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"));m.addAttribute("activeCount",employees.countByActiveTrue());m.addAttribute("pendingCount",leaves.countByStatus("PENDING"));m.addAttribute("fund",payrolls.fund(now.getMonthValue(),now.getYear()));m.addAttribute("departmentCount",departments.count());return "dashboard";}
 @GetMapping("/hr/catalogs") String catalogs(Model m){m.addAttribute("departments",departments.findAll());m.addAttribute("positions",positions.findAll());return "catalogs";}
 @PostMapping("/hr/catalogs/{kind}/save") String catalogSave(@PathVariable String kind,@RequestParam(required=false) Long id,@RequestParam String name,RedirectAttributes f){
  name=name.trim();if(name.isEmpty() || name.length()>80)return fail(f,"Tên danh mục cần 1–80 ký tự.","/hr/catalogs");
  if("departments".equals(kind)){var existing=departments.findByName(name);if(existing.isPresent() && !existing.get().getId().equals(id))return fail(f,"Phòng ban đã tồn tại.","/hr/catalogs");Department d=id==null?new Department():departments.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));d.setName(name);departments.save(d);}
  else if("positions".equals(kind)){var existing=positions.findByName(name);if(existing.isPresent() && !existing.get().getId().equals(id))return fail(f,"Chức vụ đã tồn tại.","/hr/catalogs");Position d=id==null?new Position():positions.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));d.setName(name);positions.save(d);}
  else throw new ResponseStatusException(HttpStatus.NOT_FOUND);
  return "redirect:/hr/catalogs";
 }
 @PostMapping("/hr/catalogs/{kind}/{id}/delete") String catalogDelete(@PathVariable String kind,@PathVariable Long id,RedirectAttributes f){
  if("departments".equals(kind)){if(employees.existsByDepartmentId(id))return fail(f,"Phòng ban đang được sử dụng, hãy điều chuyển nhân viên trước.","/hr/catalogs");departments.deleteById(id);}
  else if("positions".equals(kind)){if(employees.existsByPositionId(id))return fail(f,"Chức vụ đang được sử dụng.","/hr/catalogs");positions.deleteById(id);}else throw new ResponseStatusException(HttpStatus.NOT_FOUND);
  return "redirect:/hr/catalogs";
 }
 @GetMapping({"/leaves","/hr/leaves"}) String leaves(Principal p,Model m){boolean hr="HR".equals(service.current(p.getName()).getRole());m.addAttribute("leaves",hr?leaves.findAll(org.springframework.data.domain.Sort.by("id").descending()):leaves.findByEmployeeUsernameOrderByIdDesc(p.getName()));return "leaves";}
 @PostMapping("/leaves") String requestLeave(Principal p,@RequestParam LocalDate startDate,@RequestParam LocalDate endDate,@RequestParam String reason,RedirectAttributes f){
  if(endDate.isBefore(startDate) || reason.isBlank() || reason.length()>500)return fail(f,"Kiểm tra ngày nghỉ và lý do (1–500 ký tự).","/leaves");
  leaves.save(new LeaveRequest(service.current(p.getName()),startDate,endDate,reason.trim()));f.addFlashAttribute("success","Đã gửi đơn nghỉ phép.");return "redirect:/leaves";
 }
 @PostMapping("/hr/leaves/{id}/review") String review(@PathVariable Long id,@RequestParam String decision,RedirectAttributes f){
  LeaveRequest l=leaves.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
  if(!"APPROVED".equals(decision) && !"REJECTED".equals(decision))throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
  if(!"PENDING".equals(l.getStatus()))return fail(f,"Đơn này đã được xử lý.","/hr/leaves");l.setStatus(decision);return "redirect:/hr/leaves";
 }
 private void period(int month,int year){if(month<1||month>12||year<2000||year>2100)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Kỳ lương không hợp lệ");}
 @GetMapping("/hr/payroll") String payroll(@RequestParam(required=false) Integer month,@RequestParam(required=false) Integer year,Model m){LocalDate now=LocalDate.now();int mo=month==null?now.getMonthValue():month,yr=year==null?now.getYear():year;period(mo,yr);m.addAttribute("month",mo);m.addAttribute("year",yr);m.addAttribute("payrolls",payrolls.findByMonthAndYearOrderByIdDesc(mo,yr));m.addAttribute("employees",employees.findAll().stream().filter(Employee::isActive).toList());return "payroll";}
 @PostMapping("/hr/payroll") String savePayroll(@RequestParam Long employeeId,@RequestParam int month,@RequestParam int year,@RequestParam BigDecimal days,@RequestParam BigDecimal bonus,@RequestParam BigDecimal penalty,RedirectAttributes f){
  period(month,year);String url="/hr/payroll?month="+month+"&year="+year;
  if(days.signum()<0 || days.compareTo(BigDecimal.valueOf(31))>0 || bonus.signum()<0 || penalty.signum()<0 || bonus.compareTo(new BigDecimal("9999999999999.99"))>0 || penalty.compareTo(new BigDecimal("9999999999999.99"))>0 || days.scale()>2 || bonus.scale()>2 || penalty.scale()>2)return fail(f,"Ngày công 0–31; thưởng/phạt không âm, tối đa 2 số thập phân.",url);
  Employee e=service.get(employeeId);if(!e.isActive())return fail(f,"Nhân viên đã nghỉ việc.",url);
  Payroll w=payrolls.findByEmployeeIdAndMonthAndYear(employeeId,month,year).orElseGet(Payroll::new);w.calculate(e,month,year,days,bonus,penalty);payrolls.save(w);f.addFlashAttribute("success","Đã lưu bảng lương.");return "redirect:"+url;
 }
 private String cell(String s){if(s.matches("^[=+@\\-].*"))s="'"+s;return "\""+s.replace("\"","\"\"")+"\"";}
 @GetMapping("/hr/payroll/export") ResponseEntity<byte[]> export(@RequestParam int month,@RequestParam int year){period(month,year);StringBuilder csv=new StringBuilder("\uFEFFMã nhân viên,Họ tên,Tháng,Năm,Lương cơ bản,Ngày công,Thưởng,Phạt,Thực lĩnh\r\n");for(Payroll w:payrolls.findByMonthAndYearOrderByIdDesc(month,year)){csv.append(cell(w.getEmployee().getUsername())).append(',').append(cell(w.getEmployee().getFullName())).append(',').append(month).append(',').append(year).append(',').append(w.getBaseSalary()).append(',').append(w.getDays()).append(',').append(w.getBonus()).append(',').append(w.getPenalty()).append(',').append(w.getNet()).append("\r\n");}return ResponseEntity.ok().header("Content-Disposition","attachment; filename=payroll-"+year+"-"+month+".csv").contentType(MediaType.parseMediaType("text/csv;charset=UTF-8")).body(csv.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));}
}
