package ru.practicum.request.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.practicum.request.model.ParticipationRequest;
import ru.practicum.request.model.RequestStatus;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ParticipationRequestRepository extends JpaRepository<ParticipationRequest, Long> {

    List<ParticipationRequest> findByRequester_Id(Long requesterId);

    List<ParticipationRequest> findByEvent_Id(Long eventId);

    Optional<ParticipationRequest> findByIdAndRequester_Id(Long requestId, Long requesterId);

    boolean existsByEvent_IdAndRequester_Id(Long eventId, Long requesterId);

    long countByEvent_IdAndStatus(Long eventId, RequestStatus status);

    @Query("""
            select new ru.practicum.request.repository.EventRequestCount(r.event.id, count(r.event.id))
            from ParticipationRequest r
            where r.event.id in :eventIds and r.status = :status
            group by r.event.id
            """)
    List<EventRequestCount> countByEventIdsAndStatus(@Param("eventIds") Collection<Long> eventIds,
                                                    @Param("status") RequestStatus status);

    List<ParticipationRequest> findByEvent_IdAndStatus(Long eventId, RequestStatus status);

    List<ParticipationRequest> findByEvent_IdAndIdIn(Long eventId, Collection<Long> requestIds);
}
