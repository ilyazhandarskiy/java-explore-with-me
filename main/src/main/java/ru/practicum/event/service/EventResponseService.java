package ru.practicum.event.service;

import ru.practicum.event.dto.EventFullDto;
import ru.practicum.event.dto.EventShortDto;
import ru.practicum.event.model.Event;

import java.util.List;

public interface EventResponseService {

    EventFullDto toFullDto(Event event);

    List<EventShortDto> toShortDtos(List<Event> events);

    List<EventShortDto> toShortDtosByViews(List<Event> events, int from, int size);

    List<EventFullDto> toFullDtos(List<Event> events);
}
