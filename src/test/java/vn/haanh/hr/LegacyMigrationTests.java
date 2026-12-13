package vn.haanh.hr;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import java.sql.*;
import static org.assertj.core.api.Assertions.assertThat;
class LegacyMigrationTests {
 @Test void keepsOriginalAccountAndCatalogNamesAndCanRunTwice() throws Exception {
  var ds=new DriverManagerDataSource("jdbc:h2:mem:legacy;MODE=MySQL;DB_CLOSE_DELAY=-1","sa","");
  try(var c=ds.getConnection();var s=c.createStatement()){
   s.executeUpdate("CREATE TABLE employees(id BIGINT PRIMARY KEY,username VARCHAR(30) NOT NULL UNIQUE,password VARCHAR(255) NOT NULL,role VARCHAR(20) NOT NULL,department VARCHAR(80) NOT NULL,position VARCHAR(80) NOT NULL)");
   s.executeUpdate("INSERT INTO employees VALUES(1,'nv001','original-hash','EMPLOYEE','IT','Developer')");
  }
  new LegacyMigration().migrate(ds);new LegacyMigration().migrate(ds);
  try(var c=ds.getConnection();var s=c.createStatement();var r=s.executeQuery("SELECT u.password,d.name,e.active FROM employees e JOIN users u ON u.employee_id=e.id JOIN departments d ON d.id=e.department_id")){
   assertThat(r.next()).isTrue();assertThat(r.getString(1)).isEqualTo("original-hash");assertThat(r.getString(2)).isEqualTo("IT");assertThat(r.getBoolean(3)).isTrue();assertThat(r.next()).isFalse();
  }
 }
}
