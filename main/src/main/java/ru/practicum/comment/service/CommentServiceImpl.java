package ru.practicum.comment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.comment.dto.CommentDto;
import ru.practicum.comment.dto.CommentModerationRequest;
import ru.practicum.comment.dto.NewCommentDto;
import ru.practicum.comment.dto.UpdateCommentRequest;
import ru.practicum.comment.mapper.CommentMapper;
import ru.practicum.comment.model.Comment;
import ru.practicum.comment.model.CommentLikeId;
import ru.practicum.comment.model.CommentStatus;
import ru.practicum.comment.repository.CommentLikeCount;
import ru.practicum.comment.repository.CommentLikeRepository;
import ru.practicum.comment.repository.CommentRepository;
import ru.practicum.event.model.Event;
import ru.practicum.event.model.EventState;
import ru.practicum.event.repository.EventRepository;
import ru.practicum.exception.BadRequestException;
import ru.practicum.exception.ConflictException;
import ru.practicum.exception.ForbiddenException;
import ru.practicum.exception.NotFoundException;
import ru.practicum.user.model.User;
import ru.practicum.user.repository.UserRepository;
import ru.practicum.util.OffsetPageRequest;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentServiceImpl implements CommentService {

    private static final Sort DEFAULT_SORT = Sort.by(Sort.Direction.DESC, "createdOn", "id");

    private final CommentRepository commentRepository;
    private final CommentLikeRepository commentLikeRepository;
    private final CommentMapper commentMapper;
    private final UserRepository userRepository;
    private final EventRepository eventRepository;

    @Override
    @Transactional
    public CommentDto create(Long userId, NewCommentDto dto) {
        User author = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User with id=" + userId + " was not found"));
        requirePublishedEvent(dto.getEventId());

        Comment comment = commentRepository.save(commentMapper.toEntity(dto, author));
        return commentMapper.toDto(comment, 0L);
    }

    @Override
    @Transactional
    public CommentDto update(Long userId, Long commentId, UpdateCommentRequest request) {
        Comment comment = findOwnComment(userId, commentId);
        comment.edit(request.getContent());
        commentRepository.flush();
        return toDto(comment);
    }

    @Override
    @Transactional
    public void delete(Long userId, Long commentId) {
        commentRepository.delete(findOwnComment(userId, commentId));
    }

    @Override
    @Transactional
    public void deleteByAdmin(Long commentId) {
        commentRepository.delete(findComment(commentId));
    }

    @Override
    public List<CommentDto> findOwn(Long userId, int from, int size) {
        Pageable pageable = new OffsetPageRequest(from, size, DEFAULT_SORT);
        requireUser(userId);
        return toDtoList(commentRepository.findAllByAuthor_Id(userId, pageable));
    }

    @Override
    public List<CommentDto> findByEvent(Long eventId, int from, int size) {
        Pageable pageable = new OffsetPageRequest(from, size, DEFAULT_SORT);
        if (!eventRepository.existsById(eventId)) {
            throw new NotFoundException("Event with id=" + eventId + " was not found");
        }
        return toDtoList(commentRepository.findAllByEventIdAndStatus(eventId, CommentStatus.APPROVED, pageable));
    }

    @Override
    public List<CommentDto> findForModeration(CommentStatus status, int from, int size) {
        Pageable pageable = new OffsetPageRequest(from, size, DEFAULT_SORT);
        List<Comment> comments = status == null
                ? commentRepository.findAllBy(pageable)
                : commentRepository.findAllByStatus(status, pageable);
        return toDtoList(comments);
    }

    @Override
    @Transactional
    public CommentDto moderate(Long commentId, CommentModerationRequest request) {
        Comment comment = findComment(commentId);
        if (!comment.getVersion().equals(request.getVersion())) {
            throw new ConflictException("Comment version is outdated. Reload the comment before moderating.");
        }
        if (comment.getStatus() != CommentStatus.PENDING) {
            throw new ConflictException("Comment with id=" + commentId + " has already been moderated");
        }

        switch (request.getDecision()) {
            case APPROVED -> comment.approve();
            case REJECTED -> {
                String reason = request.getRejectionReason();
                if (reason == null || reason.isBlank()) {
                    throw new BadRequestException("Причина отклонения обязательна для статуса REJECTED");
                }
                comment.reject(reason);
            }
        }
        commentRepository.flush();
        return toDto(comment);
    }

    @Override
    @Transactional
    public CommentDto like(Long userId, Long commentId) {
        Comment comment = findCommentForLike(commentId);
        requireUser(userId);
        requireApproved(comment);

        if (commentLikeRepository.insertLike(commentId, userId) == 0) {
            throw new ConflictException("User with id=" + userId + " has already liked comment with id=" + commentId);
        }

        return toDto(comment);
    }

    @Override
    @Transactional
    public CommentDto unlike(Long userId, Long commentId) {
        Comment comment = findCommentForLike(commentId);
        requireApproved(comment);

        if (commentLikeRepository.deleteLike(new CommentLikeId(commentId, userId)) == 0) {
            throw new NotFoundException("Like of user with id=" + userId
                    + " for comment with id=" + commentId + " was not found");
        }
        return toDto(comment);
    }

    private Comment findComment(Long commentId) {
        return commentRepository.findById(commentId)
                .orElseThrow(() -> commentNotFound(commentId));
    }

    private Comment findCommentForLike(Long commentId) {
        return commentRepository.findForLikeById(commentId)
                .orElseThrow(() -> commentNotFound(commentId));
    }

    private NotFoundException commentNotFound(Long commentId) {
        return new NotFoundException("Comment with id=" + commentId + " was not found");
    }

    private Comment findOwnComment(Long userId, Long commentId) {
        Comment comment = findComment(commentId);
        if (!comment.getAuthor().getId().equals(userId)) {
            throw new ForbiddenException("User with id=" + userId
                    + " is not the author of comment with id=" + commentId);
        }
        return comment;
    }

    private void requireApproved(Comment comment) {
        if (comment.getStatus() != CommentStatus.APPROVED) {
            throw new ConflictException("Comment with id=" + comment.getId() + " is not approved");
        }
    }

    private void requireUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new NotFoundException("User with id=" + userId + " was not found");
        }
    }

    private void requirePublishedEvent(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Event with id=" + eventId + " was not found"));
        if (event.getState() != EventState.PUBLISHED) {
            throw new ConflictException("Event with id=" + eventId + " is not published");
        }
    }

    private CommentDto toDto(Comment comment) {
        return commentMapper.toDto(comment, commentLikeRepository.countById_CommentId(comment.getId()));
    }

    private List<CommentDto> toDtoList(List<Comment> comments) {
        if (comments.isEmpty()) {
            return List.of();
        }

        List<Long> commentIds = comments.stream().map(Comment::getId).toList();
        Map<Long, Long> likes = commentLikeRepository.countByCommentIds(commentIds).stream()
                .collect(Collectors.toMap(CommentLikeCount::getCommentId, CommentLikeCount::getLikes));
        return commentMapper.toDtoList(comments, likes);
    }
}
