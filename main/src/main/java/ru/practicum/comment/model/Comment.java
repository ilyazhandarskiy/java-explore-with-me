package ru.practicum.comment.model;

import jakarta.persistence.*;
import lombok.*;
import ru.practicum.user.model.User;

import java.time.LocalDateTime;

@Entity
@Table(name = "comments")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    @Column(nullable = false)
    private Long version;

    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @Column(nullable = false, length = 2000)
    private String content;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CommentStatus status = CommentStatus.PENDING;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @Column(name = "created_on", nullable = false)
    private LocalDateTime createdOn;

    @Column(name = "edited_on")
    private LocalDateTime editedOn;

    @Column(name = "moderated_on")
    private LocalDateTime moderatedOn;

    @PrePersist
    private void prePersist() {
        if (createdOn == null) {
            createdOn = LocalDateTime.now();
        }
    }

    public void edit(String content) {
        this.content = content;
        status = CommentStatus.PENDING;
        rejectionReason = null;
        moderatedOn = null;
        editedOn = LocalDateTime.now();
    }

    public void approve() {
        status = CommentStatus.APPROVED;
        rejectionReason = null;
        moderatedOn = LocalDateTime.now();
    }

    public void reject(String reason) {
        status = CommentStatus.REJECTED;
        rejectionReason = reason;
        moderatedOn = LocalDateTime.now();
    }
}
