package id.adiputera.demo.pbac.service;

import id.adiputera.demo.pbac.dto.EventDTO;
import id.adiputera.demo.pbac.model.EventModel;
import id.adiputera.demo.pbac.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class handling Event operations.
 *
 * @author Yusuf F. Adiputera
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EventService {

    private final EventRepository eventRepository;

    /**
     * Retrieves all events.
     *
     * @return List of EventDTOs.
     */
    @Transactional(readOnly = true)
    public List<EventDTO> getAllEvents() {
        return eventRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves an event by ID.
     *
     * @param id The ID of the event.
     * @return The EventDTO.
     */
    @Transactional(readOnly = true)
    public EventDTO getEventById(Long id) {
        EventModel event = eventRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Event not found with ID: " + id));
        return toDTO(event);
    }

    /**
     * Creates a new event.
     *
     * @param dto The event payload.
     * @return The created EventDTO.
     */
    @Transactional
    public EventDTO createEvent(EventDTO dto) {
        EventModel event = EventModel.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .location(dto.getLocation())
                .eventDate(dto.getEventDate())
                .build();
        return toDTO(eventRepository.save(event));
    }

    /**
     * Updates an existing event.
     *
     * @param id The ID of the event to update.
     * @param dto The updated event payload.
     * @return The updated EventDTO.
     */
    @Transactional
    public EventDTO updateEvent(Long id, EventDTO dto) {
        EventModel event = eventRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Event not found with ID: " + id));
        event.setTitle(dto.getTitle());
        event.setDescription(dto.getDescription());
        event.setLocation(dto.getLocation());
        event.setEventDate(dto.getEventDate());
        return toDTO(eventRepository.save(event));
    }

    /**
     * Deletes an event by ID.
     *
     * @param id The ID of the event.
     */
    @Transactional
    public void deleteEvent(Long id) {
        if (!eventRepository.existsById(id)) {
            throw new IllegalArgumentException("Event not found with ID: " + id);
        }
        eventRepository.deleteById(id);
    }

    /**
     * Converts an EventModel entity to EventDTO.
     *
     * @param model The event entity.
     * @return The converted EventDTO.
     */
    public EventDTO toDTO(EventModel model) {
        return EventDTO.builder()
                .id(model.getId())
                .title(model.getTitle())
                .description(model.getDescription())
                .location(model.getLocation())
                .eventDate(model.getEventDate())
                .build();
    }
}
