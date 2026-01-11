package com.hotello.modules.user.dto.request;

import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Builder
public class UserCreateRequest {

    @NotBlank(message = "Tên không được để trống")
    @Size(min = 2, max = 200, message = "Tên phải từ 2 đến 200 ký tự")
    @Schema(example = "Nguyễn Văn A", description = "Họ và tên người dùng")
    private String name;

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không đúng định dạng")
    @Schema(example = "example@hotello.com", description = "Địa chỉ email đăng nhập")
    private String email;

    @NotBlank(message = "Mật khẩu không được để trống")
    @Size(min = 8, message = "Mật khẩu phải có ít nhất 8 ký tự")
    @Pattern(regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$", message = "Mật khẩu phải có ít nhất 8 ký tự, bao gồm chữ hoa, chữ thường, số và ký tự đặc biệt (@$!%*?&)")
    @Schema(example = "P@sswOrd123", description = "Mật khẩu (tối thiểu 8 ký tự, phải phức tạp)")
    private String password;

    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(regexp = "^[0-9]{10}$", message = "Số điện thoại phải có 10 chữ số")
    @Schema(example = "0901234567", description = "Số điện thoại 10 chữ số")
    private String phoneNumber;
}
