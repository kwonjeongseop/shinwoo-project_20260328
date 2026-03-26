package kr.or.klac.shinwoo.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class MemberJoinDto {

    @NotBlank(message = "아이디를 입력하세요.")
    @Size(min = 4, max = 20, message = "아이디는 4~20자 이내로 입력하세요.")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "아이디는 영문/숫자/_만 사용 가능합니다.")
    private String userId;

    @NotBlank(message = "비밀번호를 입력하세요.")
    @Size(min = 8, message = "비밀번호는 8자 이상이어야 합니다.")
    private String password;

    private String passwordConfirm;

    @NotBlank(message = "이름을 입력하세요.")
    private String name;

    @NotBlank(message = "이메일을 입력하세요.")
    @Email(message = "올바른 이메일 형식을 입력하세요.")
    private String email;

    @Pattern(regexp = "^01[0-9]-\\d{3,4}-\\d{4}$", message = "올바른 전화번호 형식을 입력하세요.")
    private String phone;

    private String dept;
    private String position;
    private String joinYear;

    public boolean isPasswordMatch() {
        return password != null && password.equals(passwordConfirm);
    }
}
