package kr.or.klac.shinwoo.controller;

import jakarta.validation.Valid;
import kr.or.klac.shinwoo.dto.PostDto;
import kr.or.klac.shinwoo.entity.Member;
import kr.or.klac.shinwoo.entity.Post;
import kr.or.klac.shinwoo.service.MemberService;
import kr.or.klac.shinwoo.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/board")
public class BoardController {

    private final PostService postService;
    private final MemberService memberService;

    private static final int PAGE_SIZE = 10;

    /** 게시판 목록 */
    @GetMapping("/{boardType}")
    public String list(@PathVariable String boardType,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(required = false) String keyword,
                       Model model) {
        Post.BoardType type = Post.BoardType.valueOf(boardType.toUpperCase());
        Pageable pageable = PageRequest.of(page, PAGE_SIZE);
        Page<Post> posts = postService.searchPosts(type, keyword, pageable);

        model.addAttribute("posts", posts);
        model.addAttribute("boardType", boardType.toLowerCase());
        model.addAttribute("boardTypeName", getBoardName(type));
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentPage", page);
        return "board/list";
    }

    /** 게시글 상세 */
    @GetMapping("/{boardType}/{id}")
    public String detail(@PathVariable String boardType,
                         @PathVariable Long id, Model model) {
        Post post = postService.getPost(id);
        model.addAttribute("post", post);
        model.addAttribute("boardType", boardType.toLowerCase());
        model.addAttribute("boardTypeName", getBoardName(post.getBoardType()));
        return "board/detail";
    }

    /** 글쓰기 폼 */
    @GetMapping("/{boardType}/write")
    public String writeForm(@PathVariable String boardType, Model model) {
        PostDto dto = new PostDto();
        dto.setBoardType(Post.BoardType.valueOf(boardType.toUpperCase()));
        model.addAttribute("postDto", dto);
        model.addAttribute("boardType", boardType.toLowerCase());
        return "board/write";
    }

    /** 글쓰기 처리 */
    @PostMapping("/{boardType}/write")
    public String write(@PathVariable String boardType,
                        @Valid @ModelAttribute("postDto") PostDto dto,
                        BindingResult result,
                        @AuthenticationPrincipal UserDetails userDetails,
                        RedirectAttributes ra) {
        if (result.hasErrors()) return "board/write";
        Member member = memberService.findByUserId(userDetails.getUsername()).orElseThrow();
        Post post = postService.createPost(dto, member);
        ra.addFlashAttribute("msg", "게시글이 등록되었습니다.");
        return "redirect:/board/" + boardType + "/" + post.getId();
    }

    /** 글수정 폼 */
    @GetMapping("/{boardType}/{id}/edit")
    public String editForm(@PathVariable String boardType, @PathVariable Long id,
                           @AuthenticationPrincipal UserDetails userDetails, Model model) {
        Post post = postService.getPostReadOnly(id);
        Member member = memberService.findByUserId(userDetails.getUsername()).orElseThrow();
        if (!member.isAdmin() && !post.getAuthor().getId().equals(member.getId())) {
            return "redirect:/board/" + boardType;
        }
        PostDto dto = new PostDto();
        dto.setBoardType(post.getBoardType());
        dto.setTitle(post.getTitle());
        dto.setContent(post.getContent());
        dto.setNotice(post.isNotice());
        dto.setSecret(post.isSecret());
        model.addAttribute("postDto", dto);
        model.addAttribute("postId", id);
        model.addAttribute("boardType", boardType.toLowerCase());
        return "board/write";
    }

    /** 글수정 처리 */
    @PostMapping("/{boardType}/{id}/edit")
    public String edit(@PathVariable String boardType, @PathVariable Long id,
                       @Valid @ModelAttribute("postDto") PostDto dto,
                       BindingResult result,
                       @AuthenticationPrincipal UserDetails userDetails,
                       RedirectAttributes ra) {
        if (result.hasErrors()) return "board/write";
        Member member = memberService.findByUserId(userDetails.getUsername()).orElseThrow();
        postService.updatePost(id, dto, member);
        ra.addFlashAttribute("msg", "게시글이 수정되었습니다.");
        return "redirect:/board/" + boardType + "/" + id;
    }

    /** 글삭제 */
    @PostMapping("/{boardType}/{id}/delete")
    public String delete(@PathVariable String boardType, @PathVariable Long id,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes ra) {
        Member member = memberService.findByUserId(userDetails.getUsername()).orElseThrow();
        postService.deletePost(id, member);
        ra.addFlashAttribute("msg", "게시글이 삭제되었습니다.");
        return "redirect:/board/" + boardType;
    }

    private String getBoardName(Post.BoardType type) {
        return switch (type) {
            case NOTICE  -> "공지사항";
            case FREE    -> "자유게시판";
            case QNA     -> "Q&A";
            case GALLERY -> "갤러리";
        };
    }
}
