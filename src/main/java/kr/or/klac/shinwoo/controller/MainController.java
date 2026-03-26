package kr.or.klac.shinwoo.controller;

import kr.or.klac.shinwoo.service.MemberService;
import kr.or.klac.shinwoo.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class MainController {

    private final PostService postService;
    private final MemberService memberService;

    @GetMapping({"/", "/main"})
    public String main(Model model) {
	model.addAttribute("recentNotices", postService.getRecentNotices());
	model.addAttribute("recentFree",    postService.getRecentFree());
	model.addAttribute("memberCount",   memberService.countActive());
	return "main";
    }

    @GetMapping("/intro")
    public String intro() { return "intro"; }

    @GetMapping("/rule")
    public String rule() { return "rule"; }

    @GetMapping("/org")
    public String org() { return "org"; }
}
