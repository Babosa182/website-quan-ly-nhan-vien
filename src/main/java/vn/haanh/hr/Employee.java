package vn.haanh.hr;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity
@Table(name="employees")
@SecondaryTable(name="users",pkJoinColumns=@PrimaryKeyJoinColumn(name="employee_id"))
public class Employee {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(table="users", nullable=false, unique=true, length=30) private String username;
 @Column(table="users",nullable=false) private String password;
 @Column(nullable=false, length=100) private String fullName;
 @Column(nullable=false, length=120) private String email;
 @Column(length=20) private String phone;
 @Column(length=255) private String address;
 @ManyToOne(optional=false) @JoinColumn(name="department_id",nullable=false) private Department department;
 @ManyToOne(optional=false) @JoinColumn(name="position_id",nullable=false) private Position position;
 @Column(nullable=false) private boolean active=true;
 public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
 @Column(nullable=false, precision=15, scale=2) private BigDecimal salary;
 @Column(nullable=false) private LocalDate joinDate;
 @Column(table="users",nullable=false, length=20) private String role;
 public Long getId(){return id;}
 public String getUsername(){return username;} public void setUsername(String v){username=v;}
 public String getPassword(){return password;} public void setPassword(String v){password=v;}
 public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
 public String getEmail(){return email;} public void setEmail(String v){email=v;}
 public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
 public String getAddress(){return address;} public void setAddress(String v){address=v;}
 public String getDepartment(){return department.getName();} public void setDepartment(Department v){department=v;}
 public String getPosition(){return position.getName();} public void setPosition(Position v){position=v;}
 public BigDecimal getSalary(){return salary;} public void setSalary(BigDecimal v){salary=v;}
 public LocalDate getJoinDate(){return joinDate;} public void setJoinDate(LocalDate v){joinDate=v;}
 public String getRole(){return role;} public void setRole(String v){role=v;}
}
