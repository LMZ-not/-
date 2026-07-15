package com.library.controller;

import com.library.entity.BorrowRecord;
import com.library.entity.User;
import com.library.service.BorrowService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;

@Controller
public class BorrowController {

    @Resource
    private BorrowService borrowService;

    /**
     * 借阅图书
     */
    @GetMapping("/borrow/{bookId}")
    public String borrow(@PathVariable Long bookId, HttpSession session,
                         RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        try {
            borrowService.borrow(user.getId(), bookId);
            redirectAttributes.addFlashAttribute("success", "借阅成功！请按时归还。");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/books";
    }

    /**
     * 归还图书
     */
    @GetMapping("/return/{recordId}")
    public String returnBook(@PathVariable Long recordId,
                             RedirectAttributes redirectAttributes) {
        try {
            borrowService.returnBook(recordId);
            redirectAttributes.addFlashAttribute("success", "归还成功！");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/borrows";
    }

    /**
     * 我的借阅记录
     */
    @GetMapping("/borrows")
    public String myBorrows(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        model.addAttribute("user", user);
        model.addAttribute("records", borrowService.findByUserId(user.getId()));
        return "borrow-list";
    }

    /**
     * 所有借阅记录（管理员）
     */
    @GetMapping("/borrows-all")
    public String allBorrows(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (!user.isAdmin()) {
            return "redirect:/borrows";
        }
        model.addAttribute("user", user);
        model.addAttribute("records", borrowService.findAll());
        model.addAttribute("isAdmin", true);
        return "borrow-list";
    }
}
