package ru.practicum.mapper;

import lombok.experimental.UtilityClass;
import ru.practicum.dto.ViewStatsDto;
import ru.practicum.model.ViewStat;

import java.util.List;

@UtilityClass
public class ViewStatsMapper {
    public ViewStatsDto toDto(ViewStat viewStat) {
        return new ViewStatsDto(viewStat.getApp(), viewStat.getUri(), viewStat.getHits());
    }

    public List<ViewStatsDto> toDtoList(List<ViewStat> viewStats) {
        return viewStats.stream()
                .map(ViewStatsMapper::toDto)
                .toList();
    }
}
