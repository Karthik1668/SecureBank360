package com.karthik.securebank360.dto;
import jakarta.validation.constraints.*;
public class ChangePasswordRequest {

	@NotBlank(message="Current Password is required")
	private String currentPassword;
	
	@NotBlank(message="New Password is required")
	@Size(min=8,max=72,message="Password must contain 8 to 72 Characters")
	@Pattern(regexp="^(?=.*[A-Za-z])(?=.*\\\\d).+$",message = "Password must contain at least one letter and one digit")
	private String newPassword;
	
	public String getCurrentPassword() { return currentPassword;}
	public String getNewPassword() {return newPassword;}
	public void setCurrentPassword(String currentPassword) {
		this.currentPassword=currentPassword;
	}
	public void setNewPassword(String newPassword) {
		this.newPassword=newPassword;
	}
}
