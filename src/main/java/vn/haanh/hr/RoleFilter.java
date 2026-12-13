package vn.haanh.hr;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.security.core.context.SecurityContextHolder;
public class RoleFilter extends OncePerRequestFilter {
 private final EmployeeRepository repo;
 public RoleFilter(EmployeeRepository repo){this.repo=repo;}
 @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain) throws ServletException,IOException {
  var auth=SecurityContextHolder.getContext().getAuthentication();
  if(auth!=null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())){
   Employee e=repo.findByUsername(auth.getName()).orElse(null);
   if(e==null || !e.isActive()){SecurityContextHolder.clearContext();if(req.getSession(false)!=null)req.getSession(false).invalidate();res.sendRedirect(req.getContextPath()+"/login?disabled");return;}
   if(req.getServletPath().startsWith("/hr/") && !"HR".equals(e.getRole())){res.sendError(403);return;}
  }
  chain.doFilter(req,res);
 }
}
