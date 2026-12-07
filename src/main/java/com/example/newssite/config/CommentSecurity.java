package com.example.newssite.config;

import com.example.newssite.entity.Comment;
import com.example.newssite.repository.CommentRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component("commentSecurity")
public class CommentSecurity {

    private final CommentRepository commentRepository;

    public CommentSecurity(CommentRepository commentRepository) {
        this.commentRepository = commentRepository;
    }

    public boolean isAuthor(Long commentId, String email) {
        Optional<Comment> comment = commentRepository.findById(commentId);
        return comment.isPresent() 
                && comment.get().getUser() != null 
                && comment.get().getUser().getEmail().equals(email);
    }
}