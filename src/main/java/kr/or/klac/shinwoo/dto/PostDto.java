package kr.or.klac.shinwoo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import kr.or.klac.shinwoo.entity.Post;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class PostDto {

    @NotNull(message = "게시판 종류를 선택하세요.")
    private Post.BoardType boardType;

    @NotBlank(message = "제목을 입력하세요.")
    private String title;

    @NotBlank(message = "내용을 입력하세요.")
    private String content;

    private boolean notice;
    private boolean secret;
}
