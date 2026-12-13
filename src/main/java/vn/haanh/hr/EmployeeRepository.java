package vn.haanh.hr;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.*;
public interface EmployeeRepository extends JpaRepository<Employee,Long> {
 Optional<Employee> findByUsername(String username);
 boolean existsByDepartmentId(Long id);
 boolean existsByPositionId(Long id);
 long countByActiveTrue();
 boolean existsByUsername(String username);
 @Query("select e from Employee e where (:department = '' or e.department.name = :department) and (lower(e.fullName) like lower(concat('%',:q,'%')) or lower(e.username) like lower(concat('%',:q,'%')) or lower(e.email) like lower(concat('%',:q,'%')))")
 Page<Employee> search(String q, String department, Pageable pageable);
 @Query("select distinct e.department.name from Employee e order by e.department.name") java.util.List<String> departments();
 @Query("select coalesce(sum(e.salary),0) from Employee e where e.active=true") java.math.BigDecimal totalSalary();
}
