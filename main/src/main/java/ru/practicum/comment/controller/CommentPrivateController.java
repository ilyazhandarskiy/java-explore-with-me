package ru.practicum.comment.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.practicum.comment.dto.CommentDto;
import ru.practicum.comment.dto.NewCommentDto;
import ru.practicum.comment.dto.UpdateCommentRequest;
import ru.practicum.comment.service.CommentService;

import java.util.List;

@RestController
@RequestMapping("/users/{userId}/comments")
@RequiredArgsConstructor
public class CommentPrivateController {

    private final CommentService commentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommentDto create(@PathVariable Long userId,
                             @Valid @RequestBody NewCommentDto newCommentDto) {
        return commentService.create(userId, newCommentDto);
    }

    @PatchMapping("/{commentId}")
    public CommentDto update(@PathVariable Long userId,
                             @PathVariable Long commentId,
                             @Valid @RequestBody UpdateCommentRequest request) {
        return commentService.update(userId, commentId, request);
    }

    @DeleteMapping("/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long userId, @PathVariable Long commentId) {
        commentService.delete(userId, commentId);
    }

    @GetMapping
    public List<CommentDto> findOwn(@PathVariable Long userId,
                                    @RequestParam(defaultValue = "0") int from,
                                    @RequestParam(defaultValue = "10") int size) {
        return commentService.findOwn(userId, from, size);
    }

    @PostMapping("/{commentId}/likes")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentDto like(@PathVariable Long userId, @PathVariable Long commentId) {
        return commentService.like(userId, commentId);
    }

    @DeleteMapping("/{commentId}/likes")
    public CommentDto unlike(@PathVariable Long userId, @PathVariable Long commentId) {
        return commentService.unlike(userId, commentId);
    }
}
