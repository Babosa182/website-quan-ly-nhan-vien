package vn.haanh.hr;
import org.springframework.data.jpa.repository.*;
import java.util.*;
import java.math.BigDecimal;
public interface PayrollRepository extends JpaRepository<Payroll,Long>{
 List<Payroll> findByMonthAndYearOrderByIdDesc(int month,int year);
 Optional<Payroll> findByEmployeeIdAndMonthAndYear(Long id,int month,int year);
 @Query("select coalesce(sum(p.net),0) from Payroll p where p.month=:month and p.year=:year") BigDecimal fund(int month,int year);
}
