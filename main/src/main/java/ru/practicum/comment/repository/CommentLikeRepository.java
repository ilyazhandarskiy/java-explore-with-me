package ru.practicum.comment.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.practicum.comment.model.CommentLike;
import ru.practicum.comment.model.CommentLikeId;

import java.util.Collection;
import java.util.List;

public interface CommentLikeRepository extends JpaRepository<CommentLike, CommentLikeId> {

    long countById_CommentId(Long commentId);

    @Query("""
            select l.id.commentId as commentId, count(l) as likes
            from CommentLike l
            where l.id.commentId in :commentIds
            group by l.id.commentId
            """)
    List<CommentLikeCount> countByCommentIds(@Param("commentIds") Collection<Long> commentIds);

    @Modifying
    @Query(value = """
            insert into comment_likes (comment_id, user_id)
            values (:commentId, :userId)
            on conflict do nothing
            """, nativeQuery = true)
    int insertLike(@Param("commentId") Long commentId, @Param("userId") Long userId);

    @Modifying
    @Query("delete from CommentLike l where l.id = :likeId")
    int deleteLike(@Param("likeId") CommentLikeId likeId);
}
