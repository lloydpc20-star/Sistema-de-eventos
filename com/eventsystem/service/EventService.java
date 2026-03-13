package com.eventsystem.service;

import com.eventsystem.model.Event;
import com.eventsystem.PersistenceManager;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class EventService {
    private List<Event> events;
    private PersistenceManager persistenceManager;

    public EventService() {
        this.persistenceManager = new PersistenceManager();
        this.events = persistenceManager.loadEvents();
    }

    public Event addEvent(String name, String address, String categoryName, LocalDateTime dateTime, String description) {
        try {
            com.eventsystem.model.Category category = com.eventsystem.model.Category.valueOf(categoryName.toUpperCase());
            String id = UUID.randomUUID().toString();
            Event newEvent = new Event(id, name, address, category, dateTime, description);
            this.events.add(newEvent);
            persistenceManager.saveEvents(this.events);
            System.out.println("Evento " + name + " adicionado com sucesso!");
            return newEvent;
        } catch (IllegalArgumentException e) {
            System.err.println("Categoria inválida: " + categoryName + ". Por favor, use uma das seguintes: FESTA, ESPORTE, SHOW, CULTURA, EDUCACAO, OUTROS.");
            return null;
        }
    }

    public List<Event> getAllEvents() {
        return new ArrayList<>(events);
    }

    public List<Event> getUpcomingEvents() {
        LocalDateTime now = LocalDateTime.now();
        return events.stream()
                .filter(event -> event.getDateTime().isAfter(now))
                .sorted(Comparator.comparing(Event::getDateTime))
                .collect(Collectors.toList());
    }

    public List<Event> getPastEvents() {
        LocalDateTime now = LocalDateTime.now();
        return events.stream()
                .filter(event -> event.getDateTime().isBefore(now))
                .sorted(Comparator.comparing(Event::getDateTime).reversed()) // Ordenar do mais recente para o mais antigo
                .collect(Collectors.toList());
    }

    public List<Event> getEventsHappeningNow() {
        LocalDateTime now = LocalDateTime.now();
        // Considera um evento como 'acontecendo agora' se ele começou há no máximo 2 horas e ainda não terminou
        // (assumindo uma duração padrão de 2 horas para simplificação, ou pode ser ajustado)
        return events.stream()
                .filter(event -> event.getDateTime().isBefore(now.plusHours(2)) && event.getDateTime().isAfter(now.minusHours(2)))
                .collect(Collectors.toList());
    }

    public Event getEventById(String eventId) {
        return events.stream()
                .filter(event -> event.getId().equals(eventId))
                .findFirst()
                .orElse(null);
    }

    public boolean participateInEvent(String userId, String eventId) {
        Event event = getEventById(eventId);
        if (event != null) {
            if (!event.getParticipants().contains(userId)) {
                event.addParticipant(userId);
                persistenceManager.saveEvents(this.events);
                System.out.println("Usuário " + userId + " confirmado no evento " + event.getName() + ".");
                return true;
            } else {
                System.out.println("Usuário " + userId + " já está participando do evento " + event.getName() + ".");
            }
        } else {
            System.out.println("Evento com ID " + eventId + " não encontrado.");
        }
        return false;
    }

    public boolean cancelParticipation(String userId, String eventId) {
        Event event = getEventById(eventId);
        if (event != null) {
            if (event.getParticipants().contains(userId)) {
                event.removeParticipant(userId);
                persistenceManager.saveEvents(this.events);
                System.out.println("Participação do usuário " + userId + " cancelada no evento " + event.getName() + ".");
                return true;
            } else {
                System.out.println("Usuário " + userId + " não está participando do evento " + event.getName() + ".");
            }
        } else {
            System.out.println("Evento com ID " + eventId + " não encontrado.");
        }
        return false;
    }

    public List<Event> getEventsByParticipant(String userId) {
        return events.stream()
                .filter(event -> event.getParticipants().contains(userId))
                .collect(Collectors.toList());
    }
}