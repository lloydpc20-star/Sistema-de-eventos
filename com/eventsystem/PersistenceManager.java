package com.eventsystem;

import com.eventsystem.model.Event;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class PersistenceManager {
    private static final String FILE_NAME = "events.data";

    @SuppressWarnings("unchecked")
    public List<Event> loadEvents() {
        List<Event> events = new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            events = (List<Event>) ois.readObject();
        } catch (FileNotFoundException e) {
            System.out.println("Arquivo de eventos não encontrado. Criando um novo.");
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Erro ao carregar eventos: " + e.getMessage());
        }
        return events;
    }

    public void saveEvents(List<Event> events) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(events);
        } catch (IOException e) {
            System.err.println("Erro ao salvar eventos: " + e.getMessage());
        }
    }
}