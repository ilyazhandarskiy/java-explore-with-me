package ru.practicum.comment.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CommentModerationRequest {

    @NotNull
    @PositiveOrZero
    private Long version;

    @NotNull
    private CommentModerationDecision decision;

    @Size(max = 500)
    private String rejectionReason;
}
