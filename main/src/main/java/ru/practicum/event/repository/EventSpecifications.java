package ru.practicum.event.repository;

import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;
import ru.practicum.event.model.Event;
import ru.practicum.event.model.EventState;
import ru.practicum.request.model.ParticipationRequest;
import ru.practicum.request.model.RequestStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

public final class EventSpecifications {

    private EventSpecifications() {
    }

    public static Specification<Event> forAdmin(
            List<Long> users,
            List<EventState> states,
            List<Long> categories,
            LocalDateTime rangeStart,
            LocalDateTime rangeEnd
    ) {
        Specification<Event> spec = (root, query, cb) -> cb.conjunction();

        if (users != null && !users.isEmpty()) {
            spec = spec.and((root, query, cb) ->
                    root.get("initiator").get("id").in(users)
            );
        }

        if (states != null && !states.isEmpty()) {
            spec = spec.and((root, query, cb) ->
                    root.get("state").in(states)
            );
        }

        if (categories != null && !categories.isEmpty()) {
            spec = spec.and((root, query, cb) ->
                    root.get("category").get("id").in(categories)
            );
        }

        return getEventSpecification(rangeStart, rangeEnd, spec);
    }

    private static Specification<Event> getEventSpecification(LocalDateTime rangeStart, LocalDateTime rangeEnd, Specification<Event> spec) {
        if (rangeStart != null) {
            spec = spec.and((root, query, cb) ->
                    cb.greaterThanOrEqualTo(
                            root.get("eventDate"),
                            rangeStart
                    )
            );
        }

        if (rangeEnd != null) {
            spec = spec.and((root, query, cb) ->
                    cb.lessThanOrEqualTo(
                            root.get("eventDate"),
                            rangeEnd
                    )
            );
        }

        return spec;
    }

    public static Specification<Event> forPublic(
            String text,
            List<Long> categories,
            Boolean paid,
            LocalDateTime rangeStart,
            LocalDateTime rangeEnd
    ) {
        Specification<Event> spec = (root, query, cb) ->
                cb.equal(root.get("state"), EventState.PUBLISHED);

        if (text != null && !text.isBlank()) {
            String escaped = text.toLowerCase(Locale.ROOT)
                    .replace("\\", "\\\\")
                    .replace("%", "\\%")
                    .replace("_", "\\_");

            String pattern = "%" + escaped + "%";

            spec = spec.and((root, query, cb) ->
                    cb.or(
                            cb.like(
                                    cb.lower(root.get("annotation")),
                                    pattern,
                                    '\\'
                            ),
                            cb.like(
                                    cb.lower(root.get("description")),
                                    pattern,
                                    '\\'
                            )
                    )
            );
        }

        if (categories != null && !categories.isEmpty()) {
            spec = spec.and((root, query, cb) ->
                    root.get("category").get("id").in(categories)
            );
        }

        if (paid != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("paid"), paid)
            );
        }

        return getEventSpecification(rangeStart, rangeEnd, spec);
    }

    public static Specification<Event> available() {
        return (root, query, cb) -> {
            assert query != null;
            Subquery<Long> confirmed = query.subquery(Long.class);
            Root<ParticipationRequest> request = confirmed.from(ParticipationRequest.class);
            confirmed.select(cb.count(request))
                    .where(
                            cb.equal(request.get("event"), root),
                            cb.equal(request.get("status"), RequestStatus.CONFIRMED)
                    );

            return cb.or(
                    cb.equal(root.get("participantLimit"), 0),
                    cb.gt(root.get("participantLimit"), confirmed)
            );
        };
    }
}
