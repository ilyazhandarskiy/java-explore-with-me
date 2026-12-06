package ru.practicum.service;

import ru.practicum.dto.EndpointHitDto;
import ru.practicum.dto.ViewStatsDto;

import java.time.LocalDateTime;
import java.util.List;

public interface StatService {
    void createStat(EndpointHitDto endpointHitDto);

    List<ViewStatsDto> findStat(LocalDateTime start, LocalDateTime end, List<String> uris, boolean unique);
}
