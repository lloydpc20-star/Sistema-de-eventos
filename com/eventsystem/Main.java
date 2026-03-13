package com.eventsystem;

import com.eventsystem.model.Category;
import com.eventsystem.model.Event;
import com.eventsystem.model.User;
import com.eventsystem.service.EventService;
import com.eventsystem.service.UserService;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;
import java.util.Arrays;

public class Main {
    private static UserService userService = new UserService();
    private static EventService eventService = new EventService();
    private static Scanner scanner = new Scanner(System.in);
    private static User loggedInUser = null;

    public static void main(String[] args) {
        System.out.println("Bem-vindo ao Sistema de Eventos da Cidade!");
        showLoginMenu();
    }

    private static void showLoginMenu() {
        int option;
        do {
            System.out.println("\n--- Menu de Login ---");
            System.out.println("1. Login");
            System.out.println("2. Registrar");
            System.out.println("0. Sair");
            System.out.print("Escolha uma opção: ");
            option = getUserChoice();

            switch (option) {
                case 1:
                    login();
                    break;
                case 2:
                    register();
                    break;
                case 0:
                    System.out.println("Saindo do sistema. Até mais!");
                    break;
                default:
                    System.out.println("Opção inválida. Tente novamente.");
            }
        } while (option != 0 && loggedInUser == null);

        if (loggedInUser != null) {
            showMainMenu();
        }
    }

    private static void login() {
        System.out.print("Digite seu nome de usuário: ");
        String username = scanner.nextLine();
        System.out.print("Digite sua senha: ");
        String password = scanner.nextLine();

        loggedInUser = userService.authenticateUser(username, password);
        if (loggedInUser != null) {
            System.out.println("Login bem-sucedido! Bem-vindo, " + loggedInUser.getUsername() + "!");
        } else {
            System.out.println("Nome de usuário ou senha inválidos.");
        }
    }

    private static void register() {
        System.out.print("Digite o nome de usuário desejado: ");
        String username = scanner.nextLine();
        System.out.print("Digite a senha: ");
        String password = scanner.nextLine();
        System.out.print("Digite seu e-mail: ");
        String email = scanner.nextLine();

        User newUser = userService.registerUser(username, password, email);
        if (newUser != null) {
            System.out.println("Registro realizado com sucesso! Faça login para continuar.");
        }
    }

    private static void showMainMenu() {
        int option;
        do {
            System.out.println("\n--- Menu Principal ---");
            System.out.println("1. Cadastrar novo evento");
            System.out.println("2. Visualizar todos os eventos");
            System.out.println("3. Visualizar eventos futuros");
            System.out.println("4. Visualizar eventos ocorrendo agora");
            System.out.println("5. Visualizar eventos passados");
            System.out.println("6. Participar de um evento");
            System.out.println("7. Visualizar meus eventos confirmados");
            System.out.println("8. Cancelar participação em evento");
            System.out.println("0. Logout");
            System.out.print("Escolha uma opção: ");
            option = getUserChoice();

            switch (option) {
                case 1:
                    createEvent();
                    break;
                case 2:
                    displayEvents(eventService.getAllEvents(), "Todos os Eventos");
                    break;
                case 3:
                    displayEvents(eventService.getUpcomingEvents(), "Eventos Futuros");
                    break;
                case 4:
                    displayEvents(eventService.getEventsHappeningNow(), "Eventos Ocorrendo Agora");
                    break;
                case 5:
                    displayEvents(eventService.getPastEvents(), "Eventos Passados");
                    break;
                case 6:
                    participateInEvent();
                    break;
                case 7:
                    displayEvents(eventService.getEventsByParticipant(loggedInUser.getId()), "Meus Eventos Confirmados");
                    break;
                case 8:
                    cancelParticipation();
                    break;
                case 0:
                    loggedInUser = null;
                    System.out.println("Logout realizado com sucesso.");
                    showLoginMenu();
                    break;
                default:
                    System.out.println("Opção inválida. Tente novamente.");
            }
        } while (loggedInUser != null);
    }

    private static void createEvent() {
        System.out.println("\n--- Cadastrar Novo Evento ---");
        System.out.print("Nome do evento: ");
        String name = scanner.nextLine();
        System.out.print("Endereço: ");
        String address = scanner.nextLine();

        String categoryName;
        boolean validCategory = false;
        do {
            System.out.println("Categorias disponíveis: " + Arrays.stream(Category.values()).map(Enum::name).collect(Collectors.joining(", ")));
            System.out.print("Categoria (ex: FESTA): ");
            categoryName = scanner.nextLine();
            String finalCategoryName = categoryName;
            if (Arrays.stream(Category.values()).anyMatch(c -> c.name().equalsIgnoreCase(finalCategoryName))) {
                validCategory = true;
            }
        } while (!validCategory);

        LocalDateTime dateTime = null;
        boolean validDateTime = false;
        while (!validDateTime) {
            System.out.print("Data e Hora (AAAA-MM-DDTHH:MM, ex: 2026-03-15T19:00): ");
            String dateTimeStr = scanner.nextLine();
            try {
                dateTime = LocalDateTime.parse(dateTimeStr);
                validDateTime = true;
            } catch (DateTimeParseException e) {
                System.out.println("Formato de data e hora inválido. Use AAAA-MM-DDTHH:MM.");
            }
        }

        System.out.print("Descrição: ");
        String description = scanner.nextLine();

        eventService.addEvent(name, address, categoryName, dateTime, description);
    }

    private static void displayEvents(List<Event> events, String title) {
        System.out.println("\n--- " + title + " ---");
        if (events.isEmpty()) {
            System.out.println("Nenhum evento encontrado.");
            return;
        }
        for (int i = 0; i < events.size(); i++) {
            Event event = events.get(i);
            System.out.println((i + 1) + ". ID: " + event.getId());
            System.out.println("   Nome: " + event.getName());
            System.out.println("   Endereço: " + event.getAddress());
            System.out.println("   Categoria: " + event.getCategory());
            System.out.println("   Data/Hora: " + event.getDateTime());
            System.out.println("   Descrição: " + event.getDescription());
            System.out.println("   Participantes: " + event.getParticipants().size());
            System.out.println("----------------------------------------");
        }
    }

    private static void participateInEvent() {
        System.out.println("\n--- Participar de Evento ---");
        displayEvents(eventService.getUpcomingEvents(), "Eventos Disponíveis para Participação");
        if (eventService.getUpcomingEvents().isEmpty()) {
            return;
        }
        System.out.print("Digite o ID do evento que deseja participar: ");
        String eventId = scanner.nextLine();
        eventService.participateInEvent(loggedInUser.getId(), eventId);
    }

    private static void cancelParticipation() {
        System.out.println("\n--- Cancelar Participação em Evento ---");
        List<Event> myEvents = eventService.getEventsByParticipant(loggedInUser.getId());
        displayEvents(myEvents, "Meus Eventos Confirmados");
        if (myEvents.isEmpty()) {
            return;
        }
        System.out.print("Digite o ID do evento que deseja cancelar a participação: ");
        String eventId = scanner.nextLine();
        eventService.cancelParticipation(loggedInUser.getId(), eventId);
    }

    private static int getUserChoice() {
        while (!scanner.hasNextInt()) {
            System.out.println("Entrada inválida. Por favor, digite um número.");
            scanner.next(); // consume the invalid input
            System.out.print("Escolha uma opção: ");
        }
        int choice = scanner.nextInt();
        scanner.nextLine(); // consume the rest of the line
        return choice;
    }
}