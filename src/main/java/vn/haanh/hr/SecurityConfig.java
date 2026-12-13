package vn.haanh.hr;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
@Configuration
public class SecurityConfig {
 private final EmployeeRepository repository; public SecurityConfig(EmployeeRepository repository){this.repository=repository;}
 private Employee usersEmployee(String name){return repository.findByUsername(name).orElseThrow();}
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
 @Bean UserDetailsService users(EmployeeRepository repository){return username -> {
  Employee e=repository.findByUsername(username).orElseThrow(()->new UsernameNotFoundException("Không tìm thấy tài khoản"));
  return User.withUsername(e.getUsername()).password(e.getPassword()).roles(e.getRole()).disabled(!e.isActive()).build();
 };}
 @Bean SecurityFilterChain security(HttpSecurity http) throws Exception {
  return http.authorizeHttpRequests(a->a.requestMatchers("/login","/style.css","/error").permitAll().requestMatchers("/hr/**").hasRole("HR").anyRequest().authenticated())
   .addFilterAfter(new RoleFilter(repository),org.springframework.security.web.authentication.AnonymousAuthenticationFilter.class)
   .formLogin(f->f.loginPage("/login").successHandler((request,response,authentication)->{Employee e=usersEmployee(authentication.getName());request.getSession().setAttribute("username",e.getUsername());request.getSession().setAttribute("role",e.getRole());response.sendRedirect(request.getContextPath()+"/");}).permitAll())
   .logout(l->l.logoutSuccessUrl("/login?logout")).build();
 }
}
