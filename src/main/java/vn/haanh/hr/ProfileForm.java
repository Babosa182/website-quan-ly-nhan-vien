package vn.haanh.hr;
import jakarta.validation.constraints.*;
public class ProfileForm {
 @NotBlank(message="Nhập email") @Email(message="Email không hợp lệ") @Size(max=120) private String email;
 @Pattern(regexp="[+0-9 ()-]{0,20}",message="Số điện thoại không hợp lệ") private String phone;
 @Size(max=255,message="Địa chỉ tối đa 255 ký tự") private String address;
 public String getEmail(){return email;} public void setEmail(String v){email=v;}
 public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
 public String getAddress(){return address;} public void setAddress(String v){address=v;}
}
