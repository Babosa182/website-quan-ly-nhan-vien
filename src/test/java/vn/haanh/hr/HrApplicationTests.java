package vn.haanh.hr;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.assertj.core.api.Assertions.assertThat;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:hrtest;MODE=MySQL;DB_CLOSE_DELAY=-1","spring.jpa.hibernate.ddl-auto=create-drop","app.seed-enabled=true"})
@AutoConfigureMockMvc
@Transactional
class HrApplicationTests {
 @Autowired MockMvc mvc;
 @Autowired EmployeeRepository repo;
 @Test void actualLoginAndBadPassword() throws Exception {
  mvc.perform(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin().user("hr").password("Hr@123456")).andExpect(org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated().withRoles("HR")).andExpect(request().sessionAttribute("role","HR")).andExpect(request().sessionAttribute("username","hr"));
  mvc.perform(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin().user("hr").password("wrong")).andExpect(org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated());
 }
 @Test void anonymousMustLogin() throws Exception {mvc.perform(get("/hr/employees")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrlPattern("**/login"));mvc.perform(get("/login")).andExpect(status().isOk());}
 @Test @WithMockUser(username="nv001",roles="EMPLOYEE") void employeeCannotUseHr() throws Exception {mvc.perform(get("/hr/employees")).andExpect(status().isForbidden());mvc.perform(post("/hr/employees/2/delete").with(csrf())).andExpect(status().isForbidden());}
 @Test @WithMockUser(username="hr",roles="HR") void allHrPagesRender() throws Exception {
  mvc.perform(get("/hr/employees")).andExpect(status().isOk()).andExpect(view().name("employees"));
  mvc.perform(get("/hr/employees/new")).andExpect(status().isOk());
  mvc.perform(get("/hr/employees/{id}/edit",repo.findByUsername("nv001").orElseThrow().getId())).andExpect(status().isOk());
  mvc.perform(get("/hr/employees").param("q","nv001")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Trần Minh Anh")));
 }
 @Test @WithMockUser(username="nv001",roles="EMPLOYEE") void profileIgnoresInjectedSalaryAndIdentity() throws Exception {
  Employee before=repo.findByUsername("nv001").orElseThrow();java.math.BigDecimal salary=before.getSalary();
  mvc.perform(get("/profile")).andExpect(status().isOk());
  mvc.perform(post("/profile").with(csrf()).param("email","changed@example.com").param("phone","0987654321").param("address","Đà Nẵng").param("salary","999999999").param("username","hr").param("role","HR")).andExpect(redirectedUrl("/profile"));
  Employee after=repo.findByUsername("nv001").orElseThrow();assertThat(after.getSalary()).isEqualByComparingTo(salary);assertThat(after.getRole()).isEqualTo("EMPLOYEE");assertThat(after.getEmail()).isEqualTo("changed@example.com");assertThat(repo.findByUsername("hr").orElseThrow().getEmail()).isEqualTo("hr@example.com");
 }
 @Test @WithMockUser(username="hr",roles="HR") void csrfRequired() throws Exception {mvc.perform(post("/hr/employees/2/delete")).andExpect(status().isForbidden());}
 @Test @WithMockUser(username="hr",roles="HR") void createUpdateDeleteAndValidation() throws Exception {
  mvc.perform(post("/hr/employees").with(csrf()).param("username","test01").param("password","Test@12345").param("fullName","Nhân viên thử").param("email","test@example.com").param("department","Kỹ thuật").param("position","Lập trình viên").param("salary","12000000").param("joinDate","2025-01-01")).andExpect(redirectedUrl("/hr/employees"));
  Employee e=repo.findByUsername("test01").orElseThrow();assertThat(e.getPassword()).startsWith("$2a$");
  mvc.perform(post("/hr/employees/{id}",e.getId()).with(csrf()).param("username","test01").param("password","").param("fullName","Đã cập nhật").param("email","new@example.com").param("department","Kỹ thuật").param("position","Kiểm thử phần mềm").param("salary","15000000").param("joinDate","2025-01-01")).andExpect(redirectedUrl("/hr/employees"));
  assertThat(repo.findById(e.getId()).orElseThrow().getFullName()).isEqualTo("Đã cập nhật");
  mvc.perform(post("/hr/employees").with(csrf()).param("username","test01").param("salary","-1")).andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("form","username","salary"));
  mvc.perform(post("/hr/employees/{id}/delete",e.getId()).with(csrf())).andExpect(redirectedUrl("/hr/employees"));assertThat(repo.findById(e.getId()).orElseThrow().isActive()).isFalse();
 }
 @Test @WithMockUser(username="hr",roles="HR") void cannotDeleteHrOrEditMissingEmployee() throws Exception {
  mvc.perform(post("/hr/employees/{id}/delete",repo.findByUsername("hr").orElseThrow().getId()).with(csrf())).andExpect(status().isForbidden());
  mvc.perform(get("/hr/employees/99999/edit")).andExpect(status().isNotFound());
 }

 @Autowired LeaveRepository leaves;
 @Autowired PayrollRepository payrolls;
 @Autowired DepartmentRepository departments;
 @Test @WithMockUser(username="hr",roles="HR") void newHrPagesAndPayrollCalculation() throws Exception {
  for(String path:java.util.List.of("/hr/dashboard","/hr/catalogs","/hr/leaves","/hr/payroll","/password"))mvc.perform(get(path)).andExpect(status().isOk());
  Long id=repo.findByUsername("nv001").orElseThrow().getId();
  mvc.perform(post("/hr/payroll").with(csrf()).param("employeeId",id.toString()).param("month","12").param("year","2026").param("days","13").param("bonus","1000000").param("penalty","500000")).andExpect(status().is3xxRedirection());
  assertThat(payrolls.findByEmployeeIdAndMonthAndYear(id,12,2026).orElseThrow().getNet()).isEqualByComparingTo("9500000");
  mvc.perform(get("/hr/payroll/export").param("month","12").param("year","2026")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("9500000")));
  mvc.perform(post("/hr/payroll").with(csrf()).param("employeeId",id.toString()).param("month","12").param("year","2026").param("days","26").param("bonus","0").param("penalty","0")).andExpect(status().is3xxRedirection());
  assertThat(payrolls.findByMonthAndYearOrderByIdDesc(12,2026)).hasSize(1);
  mvc.perform(get("/hr/payroll").param("month","13")).andExpect(status().isBadRequest());
  mvc.perform(post("/hr/catalogs/departments/{id}/delete",departments.findByName("Kỹ thuật").orElseThrow().getId()).with(csrf())).andExpect(flash().attributeExists("error"));
 }
 @Test @WithMockUser(username="nv001",roles="EMPLOYEE") void employeeLeavePrivacyAndPassword() throws Exception {
  mvc.perform(get("/password")).andExpect(status().isOk());
  mvc.perform(post("/leaves").with(csrf()).param("startDate","2026-12-10").param("endDate","2026-12-09").param("reason","Việc riêng")).andExpect(flash().attributeExists("error"));
  mvc.perform(post("/leaves").with(csrf()).param("startDate","2026-12-10").param("endDate","2026-12-11").param("reason","Việc riêng")).andExpect(redirectedUrl("/leaves"));
  assertThat(leaves.findByEmployeeUsernameOrderByIdDesc("nv001")).hasSize(1);
  leaves.save(new LeaveRequest(repo.findByUsername("nv002").orElseThrow(),java.time.LocalDate.now(),java.time.LocalDate.now(),"PRIVATE_NV002"));
  mvc.perform(get("/leaves")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("PRIVATE_NV002"))));
  for(String path:java.util.List.of("/hr/dashboard","/hr/catalogs","/hr/payroll","/hr/payroll/export?month=12&year=2026","/hr/leaves"))mvc.perform(get(path)).andExpect(status().isForbidden());
  mvc.perform(post("/password").with(csrf()).param("oldPassword","wrong").param("newPassword","New@123456").param("confirmPassword","New@123456")).andExpect(flash().attributeExists("error"));
  mvc.perform(post("/password").with(csrf()).param("oldPassword","Nv@123456").param("newPassword","New@123456").param("confirmPassword","New@123456")).andExpect(flash().attributeExists("success"));
  assertThat(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().matches("New@123456",repo.findByUsername("nv001").orElseThrow().getPassword())).isTrue();
 }
 @Test @WithMockUser(username="hr",roles="HR") void leaveReviewIsFinalAndInactiveSessionBlocked() throws Exception {
  LeaveRequest l=leaves.save(new LeaveRequest(repo.findByUsername("nv001").orElseThrow(),java.time.LocalDate.now(),java.time.LocalDate.now(),"Nghỉ"));
  mvc.perform(post("/hr/leaves/{id}/review",l.getId()).with(csrf()).param("decision","APPROVED")).andExpect(redirectedUrl("/hr/leaves"));
  assertThat(l.getStatus()).isEqualTo("APPROVED");
  mvc.perform(post("/hr/leaves/{id}/review",l.getId()).with(csrf()).param("decision","REJECTED")).andExpect(flash().attributeExists("error"));
 }
 @Test @WithMockUser(username="nv001",roles="EMPLOYEE") void inactiveSessionBlocked() throws Exception {
  repo.findByUsername("nv001").orElseThrow().setActive(false);
  mvc.perform(get("/profile")).andExpect(redirectedUrl("/login?disabled"));
 }
}
