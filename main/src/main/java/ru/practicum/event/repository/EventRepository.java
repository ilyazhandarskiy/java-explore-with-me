package ru.practicum.event.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.lang.NonNull;
import ru.practicum.event.model.Event;
import ru.practicum.event.model.EventState;

import java.util.List;
import java.util.Optional;

public interface EventRepository extends JpaRepository<Event, Long>, JpaSpecificationExecutor<Event> {

    @EntityGraph(attributePaths = {"category", "initiator"})
    Page<Event> findByInitiator_Id(Long initiatorId, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"category", "initiator"})
    @NonNull
    Page<Event> findAll(Specification<Event> spec, @NonNull Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"category", "initiator"})
    @NonNull
    List<Event> findAll(Specification<Event> spec, @NonNull Sort sort);

    @Override
    @EntityGraph(attributePaths = {"category", "initiator"})
    @NonNull
    List<Event> findAllById(@NonNull Iterable<Long> ids);

    Optional<Event> findByIdAndInitiator_Id(Long eventId, Long initiatorId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Event> findLockedById(Long eventId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Event> findLockedByIdAndInitiator_Id(Long eventId, Long initiatorId);

    Optional<Event> findByIdAndState(Long eventId, EventState state);
}
