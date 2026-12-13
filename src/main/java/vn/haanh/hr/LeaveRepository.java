package vn.haanh.hr;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface LeaveRepository extends JpaRepository<LeaveRequest,Long>{
 List<LeaveRequest> findByEmployeeUsernameOrderByIdDesc(String username);
 long countByStatus(String status);
}
