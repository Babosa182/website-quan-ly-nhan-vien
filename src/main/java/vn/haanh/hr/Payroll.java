package vn.haanh.hr;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name="payrolls",uniqueConstraints=@UniqueConstraint(columnNames={"employee_id","pay_month","pay_year"}))
public class Payroll {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="employee_id") private Employee employee;
 @Column(name="pay_month",nullable=false) private int month;
 @Column(name="pay_year",nullable=false) private int year;
 @Column(nullable=false,precision=5,scale=2) private BigDecimal days;
 @Column(nullable=false,precision=18,scale=2) private BigDecimal baseSalary,bonus,penalty,net;
 public Payroll(){}
 public void calculate(Employee e,int m,int y,BigDecimal d,BigDecimal b,BigDecimal p){employee=e;month=m;year=y;days=d;baseSalary=e.getSalary();bonus=b;penalty=p;net=baseSalary.multiply(d).divide(BigDecimal.valueOf(26),2,java.math.RoundingMode.HALF_UP).add(b).subtract(p);}
 public Long getId(){return id;} public Employee getEmployee(){return employee;} public int getMonth(){return month;} public int getYear(){return year;}
 public BigDecimal getDays(){return days;} public BigDecimal getBaseSalary(){return baseSalary;} public BigDecimal getBonus(){return bonus;} public BigDecimal getPenalty(){return penalty;} public BigDecimal getNet(){return net;}
}
