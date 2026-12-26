package ru.practicum.comment.service;

import ru.practicum.comment.dto.CommentDto;
import ru.practicum.comment.dto.CommentModerationRequest;
import ru.practicum.comment.dto.NewCommentDto;
import ru.practicum.comment.dto.UpdateCommentRequest;
import ru.practicum.comment.model.CommentStatus;

import java.util.List;

public interface CommentService {

    CommentDto create(Long userId, NewCommentDto dto);

    CommentDto update(Long userId, Long commentId, UpdateCommentRequest request);

    void delete(Long userId, Long commentId);

    void deleteByAdmin(Long commentId);

    List<CommentDto> findOwn(Long userId, int from, int size);

    List<CommentDto> findByEvent(Long eventId, int from, int size);

    List<CommentDto> findForModeration(CommentStatus status, int from, int size);

    CommentDto moderate(Long commentId, CommentModerationRequest request);

    CommentDto like(Long userId, Long commentId);

    CommentDto unlike(Long userId, Long commentId);
}
