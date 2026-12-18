package ru.practicum.event.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import ru.practicum.StatsClient;
import ru.practicum.dto.ViewStatsDto;
import ru.practicum.event.dto.EventFullDto;
import ru.practicum.event.dto.EventShortDto;
import ru.practicum.event.mapper.EventMapper;
import ru.practicum.event.model.Event;
import ru.practicum.request.model.RequestStatus;
import ru.practicum.request.repository.ParticipationRequestRepository;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventResponseServiceImpl implements EventResponseService {

    private static final String APP_NAME = "ewm-main-service";
    private static final LocalDateTime STATS_START = LocalDateTime.of(2000, 1, 1, 0, 0);

    private final EventMapper eventMapper;
    private final StatsClient statsClient;
    private final ParticipationRequestRepository requestRepository;

    @Value("${event.stats-batch-size}")
    private int statsBatchSize;

    @Value("${event.request-count-batch-size}")
    private int requestCountBatchSize;

    @PostConstruct
    void validateBatchSizes() {
        Assert.isTrue(statsBatchSize > 0, "STATS_BATCH_SIZE должен быть больше нуля");
        Assert.isTrue(requestCountBatchSize > 0, "REQUEST_COUNT_BATCH_SIZE должен быть больше нуля");
    }

    @Override
    public EventFullDto toFullDto(Event event) {
        long confirmed = requestRepository.countByEvent_IdAndStatus(event.getId(), RequestStatus.CONFIRMED);
        long views = getViews(List.of(event)).getOrDefault(event.getId(), 0L);
        return eventMapper.toFullDto(event, confirmed, views);
    }

    @Override
    public List<EventShortDto> toShortDtos(List<Event> events) {
        return toShortDtos(events, getViews(events));
    }

    @Override
    public List<EventShortDto> toShortDtosByViews(List<Event> events, int from, int size) {
        if (from >= events.size()) {
            return List.of();
        }

        Map<Long, Long> views = getViews(events);
        List<Event> page = events.stream()
                .sorted(Comparator.comparingLong((Event event) -> views.getOrDefault(event.getId(), 0L)).reversed()
                        .thenComparing(Event::getEventDate)
                        .thenComparing(Event::getId))
                .skip(from)
                .limit(size)
                .toList();

        return toShortDtos(page, views);
    }

    private List<EventShortDto> toShortDtos(List<Event> events, Map<Long, Long> views) {
        Map<Long, Long> confirmed = getConfirmedRequests(events);

        return events.stream()
                .map(event -> eventMapper.toShortDto(
                        event,
                        confirmed.getOrDefault(event.getId(), 0L),
                        views.getOrDefault(event.getId(), 0L)
                ))
                .toList();
    }

    private Map<Long, Long> getConfirmedRequests(List<Event> events) {
        List<Long> ids = events.stream()
                .map(Event::getId)
                .toList();

        Map<Long, Long> result = new HashMap<>();

        for (int from = 0; from < ids.size(); from += requestCountBatchSize) {
            int to = Math.min(from + requestCountBatchSize, ids.size());
            requestRepository.countByEventIdsAndStatus(ids.subList(from, to), RequestStatus.CONFIRMED)
                    .forEach(row -> result.put(row.eventId(), row.count()));
        }

        return result;
    }

    private Map<Long, Long> getViews(List<Event> events) {
        Map<String, Long> uriToId = events.stream()
                .collect(Collectors.toMap(
                        event -> "/events/" + event.getId(),
                        Event::getId
                ));

        List<String> uris = List.copyOf(uriToId.keySet());
        LocalDateTime end = LocalDateTime.now();
        Map<Long, Long> views = new HashMap<>();

        for (int from = 0; from < uris.size(); from += statsBatchSize) {
            int to = Math.min(from + statsBatchSize, uris.size());
            List<ViewStatsDto> stats = statsClient.getStats(STATS_START, end, uris.subList(from, to), true);

            for (ViewStatsDto stat : stats) {
                Long eventId = uriToId.get(stat.getUri());
                if (eventId != null && APP_NAME.equals(stat.getApp())) {
                    views.merge(eventId, stat.getHits(), Long::sum);
                }
            }
        }

        return views;
    }

    @Override
    public List<EventFullDto> toFullDtos(List<Event> events) {
        if (events.isEmpty()) {
            return List.of();
        }

        Map<Long, Long> confirmed = getConfirmedRequests(events);
        Map<Long, Long> views = getViews(events);

        return events.stream()
                .map(event -> eventMapper.toFullDto(
                        event,
                        confirmed.getOrDefault(event.getId(), 0L),
                        views.getOrDefault(event.getId(), 0L)
                ))
                .toList();
    }
}
