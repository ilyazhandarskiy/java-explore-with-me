package ru.practicum.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.dto.EndpointHitDto;
import ru.practicum.dto.ViewStatsDto;
import ru.practicum.exception.ValidationException;
import ru.practicum.mapper.StatMapper;
import ru.practicum.mapper.ViewStatsMapper;
import ru.practicum.model.Stat;
import ru.practicum.repository.StatsRepository;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatServiceImpl implements StatService {
    private final StatsRepository statsRepository;

    @Transactional
    @Override
    public void createStat(EndpointHitDto endpointHitDto) {
        log.info("createStat was invoked");
        Stat stat = StatMapper.toEntity(endpointHitDto);
        statsRepository.save(stat);
        log.info("createStat - stat saved successfully - {}", stat);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ViewStatsDto> findStat(LocalDateTime start, LocalDateTime end, List<String> uris, boolean unique) {
        log.info("findStat was invoked");

        if (uris == null) {
            uris = List.of();
        }

        if (start.isAfter(end)) {
            log.error("Error occurred: The start date cannot be later than the end date");
            throw new ValidationException("The start date cannot be later than the end date");
        }

        if (uris.isEmpty()) {
            log.info("findStat, uris is empty");

            if (unique) {
                log.info("findStat, uris is empty, unique = true");
                return ViewStatsMapper.toDtoList(statsRepository
                        .findAllByTimestampBetweenStartAndEndWithUniqueIp(start, end));
            } else {
                log.info("findStat, uris is empty, unique = false");
                return ViewStatsMapper.toDtoList(statsRepository
                        .findAllByTimestampBetweenStartAndEndWhereIpNotUnique(start, end));
            }
        } else {
            if (unique) {
                log.info("findStat, uris is not empty, unique = true");
                return ViewStatsMapper.toDtoList(statsRepository
                        .findAllByTimestampBetweenStartAndEndWithUrisUniqueIp(start, end, uris));
            } else {
                log.info("findStat, uris is not empty, unique = false");
                return ViewStatsMapper.toDtoList(statsRepository
                        .findAllByTimestampBetweenStartAndEndWithUrisIpNotUnique(start, end, uris));
            }
        }
    }
}
