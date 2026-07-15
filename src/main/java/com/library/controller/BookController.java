package com.library.controller;

import com.library.entity.Book;
import com.library.entity.User;
import com.library.service.BookService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;

@Controller
public class BookController {

    @Resource
    private BookService bookService;

    @GetMapping("/index")
    public String index(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        model.addAttribute("user", user);
        model.addAttribute("totalBooks", bookService.findAll().size());
        return "index";
    }

    /**
     * 图书列表页（支持搜索）
     */
    @GetMapping("/books")
    public String list(@RequestParam(required = false) String keyword, Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        model.addAttribute("user", user);
        if (keyword != null && !keyword.trim().isEmpty()) {
            model.addAttribute("books", bookService.search(keyword.trim()));
            model.addAttribute("keyword", keyword);
        } else {
            model.addAttribute("books", bookService.findAll());
        }
        return "book-list";
    }

    /**
     * 添加图书页面（管理员）
     */
    @GetMapping("/book-add")
    public String addPage(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (!user.isAdmin()) {
            return "redirect:/books";
        }
        model.addAttribute("user", user);
        model.addAttribute("book", new Book());
        return "book-add";
    }

    /**
     * 处理添加图书
     */
    @PostMapping("/book-add")
    public String doAdd(@ModelAttribute Book book, RedirectAttributes redirectAttributes,
                        HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (!user.isAdmin()) {
            return "redirect:/books";
        }
        if (book.getTitle() == null || book.getTitle().trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "书名不能为空");
            return "redirect:/book-add";
        }
        bookService.add(book);
        redirectAttributes.addFlashAttribute("success", "图书添加成功");
        return "redirect:/books";
    }

    /**
     * 编辑图书页面（管理员）
     */
    @GetMapping("/book-edit/{id}")
    public String editPage(@PathVariable Long id, Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (!user.isAdmin()) {
            return "redirect:/books";
        }
        Book book = bookService.findById(id);
        if (book == null) {
            return "redirect:/books";
        }
        model.addAttribute("user", user);
        model.addAttribute("book", book);
        return "book-edit";
    }

    /**
     * 处理编辑图书
     */
    @PostMapping("/book-edit")
    public String doEdit(@ModelAttribute Book book, RedirectAttributes redirectAttributes,
                         HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (!user.isAdmin()) {
            return "redirect:/books";
        }
        bookService.update(book);
        redirectAttributes.addFlashAttribute("success", "图书信息更新成功");
        return "redirect:/books";
    }

    /**
     * 删除图书（管理员）
     */
    @GetMapping("/book-delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes,
                         HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (!user.isAdmin()) {
            return "redirect:/books";
        }
        boolean success = bookService.delete(id);
        if (success) {
            redirectAttributes.addFlashAttribute("success", "图书删除成功");
        } else {
            redirectAttributes.addFlashAttribute("error", "该书存在未归还的借阅记录，无法删除");
        }
        return "redirect:/books";
    }
}
