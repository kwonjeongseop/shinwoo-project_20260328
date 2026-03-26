package kr.or.klac.shinwoo.controller;

import jakarta.validation.Valid;
import kr.or.klac.shinwoo.dto.MemberJoinDto;
import kr.or.klac.shinwoo.entity.Member;
import kr.or.klac.shinwoo.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
@RequiredArgsConstructor
@RequestMapping("/member")
public class MemberController {

    private final MemberService memberService;

    /** 로그인 페이지 */
    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error, Model model) {
        if (error != null) model.addAttribute("errorMsg", error);
        return "member/login";
    }

    /** 회원가입 페이지 */
    @GetMapping("/join")
    public String joinPage(Model model) {
        model.addAttribute("joinDto", new MemberJoinDto());
        return "member/join";
    }

    /** 회원가입 처리 */
    @PostMapping("/join")
    public String join(@Valid @ModelAttribute("joinDto") MemberJoinDto dto,
                       BindingResult result,
                       RedirectAttributes ra) {
        if (!dto.isPasswordMatch()) {
            result.rejectValue("passwordConfirm", "mismatch", "비밀번호가 일치하지 않습니다.");
        }
        if (result.hasErrors()) return "member/join";

        try {
            memberService.join(dto);
            ra.addFlashAttribute("msg", "가입 신청이 완료되었습니다. 관리자 승인 후 이용 가능합니다.");
            return "redirect:/member/login";
        } catch (IllegalArgumentException e) {
            result.reject("join.fail", e.getMessage());
            return "member/join";
        }
    }

    /** 아이디 중복 확인 (AJAX) */
    @GetMapping("/api/check-id")
    @ResponseBody
    public ResponseEntity<Map<String, Boolean>> checkId(@RequestParam String userId) {
        return ResponseEntity.ok(Map.of("available", memberService.isUserIdAvailable(userId)));
    }

    /** 이메일 중복 확인 (AJAX) */
    @GetMapping("/api/check-email")
    @ResponseBody
    public ResponseEntity<Map<String, Boolean>> checkEmail(@RequestParam String email) {
        return ResponseEntity.ok(Map.of("available", memberService.isEmailAvailable(email)));
    }

    /** 내 정보 */
    @GetMapping("/mypage")
    public String mypage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Member member = memberService.findByUserId(userDetails.getUsername())
                .orElseThrow();
        model.addAttribute("member", member);
        return "member/mypage";
    }

    /** 내 정보 수정 */
    @PostMapping("/mypage")
    public String updateMypage(@AuthenticationPrincipal UserDetails userDetails,
                               @ModelAttribute MemberJoinDto dto,
                               RedirectAttributes ra) {
        Member member = memberService.findByUserId(userDetails.getUsername()).orElseThrow();
        memberService.updateMember(member.getId(), dto);
        ra.addFlashAttribute("msg", "정보가 수정되었습니다.");
        return "redirect:/member/mypage";
    }
}
