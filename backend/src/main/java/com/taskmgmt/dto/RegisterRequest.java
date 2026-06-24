package com.taskmgmt.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名长度3-50")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 100, message = "密码长度6-100")
    private String password;

    @NotBlank(message = "姓名不能为空")
    @Size(max = 20, message = "姓名最长20字符")
    private String name;

    @Size(max = 100, message = "邮箱最长100字符")
    private String email;

    @Size(max = 20, message = "手机号最长20字符")
    private String phone;

    @NotNull(message = "角色不能为空")
    private String role;  // MENTOR / INTERN

    private Long mentorId;  // 实习生需指定导师
}
