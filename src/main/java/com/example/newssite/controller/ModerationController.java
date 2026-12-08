package com.example.newssite.controller;

import com.example.newssite.entity.Comment;
import com.example.newssite.repository.CommentRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/moderation")
@PreAuthorize("hasRole('MODERATOR')")
public class ModerationController {

    private final CommentRepository commentRepository;

    public ModerationController(CommentRepository commentRepository) {
        this.commentRepository = commentRepository;
    }

    @GetMapping("/comments")
    public String pendingComments(Model model) {
        model.addAttribute("title", "Модерация комментариев");
        model.addAttribute("comments", commentRepository.findByIsApprovedFalseOrderByCreatedAtDesc());
        return "moderation/comments";
    }

    @PostMapping("/comments/{id}/approve")
    public String approve(@PathVariable Long id) {
        Comment comment = commentRepository.findById(id).orElseThrow();
        comment.setIsApproved(true);
        commentRepository.save(comment);
        return "redirect:/moderation/comments";
    }

    @PostMapping("/comments/{id}/reject")
    public String reject(@PathVariable Long id) {
        commentRepository.deleteById(id);
        return "redirect:/moderation/comments";
    }
}