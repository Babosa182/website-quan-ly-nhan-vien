package vn.haanh.hr;
import jakarta.persistence.*;
@Entity @Table(name="positions")
public class Position {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=80) private String name;
 public Position(){} public Position(String name){this.name=name;}
 public Long getId(){return id;} public String getName(){return name;} public void setName(String name){this.name=name;}
}
