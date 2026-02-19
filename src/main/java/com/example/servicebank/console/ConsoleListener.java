package com.example.servicebank.console;

import com.example.servicebank.command.OperationCommand;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;


@Component
public class ConsoleListener implements CommandLineRunner {
    @Override
    public void run(String... args) throws Exception {

        start();
    }

    private final Scanner scanner = new Scanner(System.in);

    private final Map<OperationCommand.ConsoleOperationType, OperationCommand> commandsMap;

    public ConsoleListener(List<OperationCommand> commands) {
        this.commandsMap = new HashMap<>();
        commands.forEach(command -> commandsMap.put(command.getOperationType(), command));
    }

    public void start() {

        boolean running = true;

        System.out.println("=== Банковская система ===");

        while (running) {
            printMenu();
            System.out.print("Выберите операцию: ");
            String input = scanner.nextLine();

            OperationCommand.ConsoleOperationType operationType = getOperationByInput(input);

            if (operationType == OperationCommand.ConsoleOperationType.EXIT) {
                System.out.println("Выход из системы");
                scanner.close();
                System.exit(0);
            }

            if (operationType != null && commandsMap.containsKey(operationType)) {
                commandsMap.get(operationType).execute();
            } else {
                System.out.println("Введите цифру (1-8)");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n=== Меню ===");
        int i = 1;
        for (OperationCommand.ConsoleOperationType type : OperationCommand.ConsoleOperationType.values()) {
            System.out.println(i++ + ". " + type.name().replace("_", " "));
        }
        System.out.println("=============");
    }

    private OperationCommand.ConsoleOperationType getOperationByInput(String input) {
        try {
            int index = Integer.parseInt(input) - 1;
            OperationCommand.ConsoleOperationType[] values = OperationCommand.ConsoleOperationType.values();
            if (index >= 0 && index < values.length) {
                return values[index];
            }
        } catch (NumberFormatException e) {

        }
        return null;
    }
}
