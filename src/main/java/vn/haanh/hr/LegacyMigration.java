package vn.haanh.hr;

import java.sql.*;
import java.util.*;
import javax.sql.DataSource;
import org.springframework.context.annotation.*;
import org.springframework.boot.autoconfigure.orm.jpa.EntityManagerFactoryDependsOnPostProcessor;

/** Upgrade the original coursework schema before Hibernate checks its new mappings. */
@Configuration
public class LegacyMigration {
 @Bean static EntityManagerFactoryDependsOnPostProcessor migrationDependency(){return new EntityManagerFactoryDependsOnPostProcessor("legacySchemaUpgrade");}
 @Bean(name="legacySchemaUpgrade") Object migrate(DataSource dataSource) throws SQLException {
  try(Connection c=dataSource.getConnection()){
   Set<String> columns=new HashSet<>();
   try(ResultSet rs=c.getMetaData().getColumns(c.getCatalog(),null,null,null)){
    while(rs.next())if("employees".equalsIgnoreCase(rs.getString("TABLE_NAME")))columns.add(rs.getString("COLUMN_NAME").toLowerCase(Locale.ROOT));
   }
   if(!columns.contains("department") || !columns.contains("username"))return new Object();
   try(Statement s=c.createStatement()){
    s.executeUpdate("CREATE TABLE IF NOT EXISTS departments (id BIGINT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(80) NOT NULL UNIQUE)");
    s.executeUpdate("CREATE TABLE IF NOT EXISTS positions (id BIGINT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(80) NOT NULL UNIQUE)");
    s.executeUpdate("CREATE TABLE IF NOT EXISTS users (employee_id BIGINT PRIMARY KEY, username VARCHAR(30) NOT NULL UNIQUE, password VARCHAR(255) NOT NULL, role VARCHAR(20) NOT NULL, FOREIGN KEY (employee_id) REFERENCES employees(id))");
    s.executeUpdate("INSERT INTO departments(name) SELECT DISTINCT e.department FROM employees e WHERE NOT EXISTS (SELECT 1 FROM departments d WHERE d.name=e.department)");
    s.executeUpdate("INSERT INTO positions(name) SELECT DISTINCT e.position FROM employees e WHERE NOT EXISTS (SELECT 1 FROM positions p WHERE p.name=e.position)");
    s.executeUpdate("INSERT INTO users(employee_id,username,password,role) SELECT e.id,e.username,e.password,e.role FROM employees e WHERE NOT EXISTS (SELECT 1 FROM users u WHERE u.employee_id=e.id)");
    if(!columns.contains("department_id"))s.executeUpdate("ALTER TABLE employees ADD COLUMN department_id BIGINT");
    if(!columns.contains("position_id"))s.executeUpdate("ALTER TABLE employees ADD COLUMN position_id BIGINT");
    if(!columns.contains("active"))s.executeUpdate("ALTER TABLE employees ADD COLUMN active BOOLEAN NOT NULL DEFAULT TRUE");
    s.executeUpdate("UPDATE employees SET department_id=(SELECT d.id FROM departments d WHERE d.name=employees.department), position_id=(SELECT p.id FROM positions p WHERE p.name=employees.position)");
    for(String column:List.of("department","position","username","password","role"))s.executeUpdate("ALTER TABLE employees DROP COLUMN "+column);
   }
  }
  return new Object();
 }
}
