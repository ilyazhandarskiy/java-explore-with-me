package ru.practicum.comment.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.lang.NonNull;
import ru.practicum.comment.model.Comment;
import ru.practicum.comment.model.CommentStatus;

import java.util.List;
import java.util.Optional;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    @Override
    @NonNull
    @EntityGraph(attributePaths = "author")
    Optional<Comment> findById(@NonNull Long id);

    @Lock(LockModeType.PESSIMISTIC_READ)
    Optional<Comment> findForLikeById(Long id);

    @EntityGraph(attributePaths = "author")
    List<Comment> findAllByEventIdAndStatus(Long eventId, CommentStatus status, Pageable pageable);

    @EntityGraph(attributePaths = "author")
    List<Comment> findAllByAuthor_Id(Long authorId, Pageable pageable);

    @EntityGraph(attributePaths = "author")
    List<Comment> findAllByStatus(CommentStatus status, Pageable pageable);

    @EntityGraph(attributePaths = "author")
    List<Comment> findAllBy(Pageable pageable);
}
