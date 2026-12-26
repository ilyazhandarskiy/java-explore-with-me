package ru.practicum.comment.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.practicum.comment.dto.CommentDto;
import ru.practicum.comment.dto.NewCommentDto;
import ru.practicum.comment.model.Comment;
import ru.practicum.user.mapper.UserMapper;
import ru.practicum.user.model.User;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class CommentMapper {

    private final UserMapper userMapper;

    public Comment toEntity(NewCommentDto dto, User author) {
        return Comment.builder()
                .eventId(dto.getEventId())
                .author(author)
                .content(dto.getContent())
                .build();
    }

    public CommentDto toDto(Comment comment, long likes) {
        return CommentDto.builder()
                .id(comment.getId())
                .version(comment.getVersion())
                .eventId(comment.getEventId())
                .author(userMapper.toShortDto(comment.getAuthor()))
                .content(comment.getContent())
                .status(comment.getStatus())
                .rejectionReason(comment.getRejectionReason())
                .likes(likes)
                .createdOn(comment.getCreatedOn())
                .editedOn(comment.getEditedOn())
                .moderatedOn(comment.getModeratedOn())
                .build();
    }

    public List<CommentDto> toDtoList(List<Comment> comments, Map<Long, Long> likes) {
        return comments.stream()
                .map(comment -> toDto(comment, likes.getOrDefault(comment.getId(), 0L)))
                .toList();
    }
}
