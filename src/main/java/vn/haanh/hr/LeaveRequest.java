package vn.haanh.hr;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity @Table(name="leave_requests")
public class LeaveRequest {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) private Employee employee;
 @Column(nullable=false) private LocalDate startDate;
 @Column(nullable=false) private LocalDate endDate;
 @Column(nullable=false,length=500) private String reason;
 @Column(nullable=false) private String status="PENDING";
 @Version private Long version;
 public Long getId(){return id;} public Employee getEmployee(){return employee;}
 public LocalDate getStartDate(){return startDate;} public LocalDate getEndDate(){return endDate;}
 public String getReason(){return reason;} public String getStatus(){return status;}
 public void setStatus(String s){status=s;}
 public LeaveRequest(){} public LeaveRequest(Employee e,LocalDate a,LocalDate b,String r){employee=e;startDate=a;endDate=b;reason=r;}
}
