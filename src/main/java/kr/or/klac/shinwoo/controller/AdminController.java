package kr.or.klac.shinwoo.controller;

import kr.or.klac.shinwoo.entity.Member;
import kr.or.klac.shinwoo.service.MemberService;
import kr.or.klac.shinwoo.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminController {

    private final MemberService memberService;
    private final PostService postService;

    /** 관리자 대시보드 */
    @GetMapping({"", "/"})
    public String dashboard(Model model) {
        model.addAttribute("totalMembers",   memberService.countTotal());
        model.addAttribute("pendingMembers", memberService.countPending());
        model.addAttribute("activeMembers",  memberService.countActive());
        model.addAttribute("recentNotices",  postService.getRecentNotices());
        return "admin/dashboard";
    }

    /** 회원 관리 목록 */
    @GetMapping("/members")
    public String memberList(@RequestParam(defaultValue = "0") int page,
                             @RequestParam(required = false) String keyword,
                             Model model) {
        PageRequest pageable = PageRequest.of(page, 15, Sort.by("createdAt").descending());
        Page<Member> members = (keyword != null && !keyword.isBlank())
                ? memberService.searchMembers(keyword, pageable)
                : memberService.findAll(pageable);
        model.addAttribute("members", members);
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentPage", page);
        return "admin/member-list";
    }

    /** 승인 대기 목록 */
    @GetMapping("/members/pending")
    public String pendingList(@RequestParam(defaultValue = "0") int page, Model model) {
        PageRequest pageable = PageRequest.of(page, 15, Sort.by("createdAt").descending());
        Page<Member> members = memberService.findPendingMembers(pageable);
        model.addAttribute("members", members);
        model.addAttribute("currentPage", page);
        return "admin/member-pending";
    }

    /** 회원 상세 */
    @GetMapping("/members/{id}")
    public String memberDetail(@PathVariable Long id, Model model) {
        Member member = memberService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원입니다."));
        model.addAttribute("member", member);
        return "admin/member-detail";
    }

    /** 회원 승인 */
    @PostMapping("/members/{id}/approve")
    public String approve(@PathVariable Long id, RedirectAttributes ra) {
        memberService.approveMember(id);
        ra.addFlashAttribute("msg", "회원이 승인되었습니다.");
        return "redirect:/admin/members/pending";
    }

    /** 회원 비활성화 */
    @PostMapping("/members/{id}/deactivate")
    public String deactivate(@PathVariable Long id, RedirectAttributes ra) {
        memberService.deactivateMember(id);
        ra.addFlashAttribute("msg", "회원이 비활성화되었습니다.");
        return "redirect:/admin/members";
    }
}
