package semester1.practice14.homework;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.Map;

enum Priority {
    LOW, MEDIUM, HIGH, CRITICAL
}

public class Task1TaskPriorityBoard {
    private static final String DONE_MARK = "[DONE]";

    public static void addTask(EnumMap<Priority, ArrayList<String>> board, Priority priority, String task) {
        ArrayList<String> tasks = board.get(priority);
        if (tasks == null) {
            tasks = new ArrayList<>();
            board.put(priority, tasks);
        }
        tasks.add(task);
    }

    public static int getTasksCount(EnumMap<Priority, ArrayList<String>> board, Priority priority) {
        return board.getOrDefault(priority, new ArrayList<>()).size();
    }

    public static int getTotalCount(EnumMap<Priority, ArrayList<String>> board) {
        int total = 0;
        for (Priority priority : Priority.values()) {
            total += getTasksCount(board, priority);
        }
        return total;
    }

    public static int removeCompletedTasks(EnumMap<Priority, ArrayList<String>> board) {
        int removed = 0;
        for (Map.Entry<Priority, ArrayList<String>> entry : board.entrySet()) {
            ArrayList<String> tasks = entry.getValue();
            Iterator<String> it = tasks.iterator();
            while (it.hasNext()) {
                String task = it.next();
                if (task.contains(DONE_MARK)) {
                    it.remove();
                    removed++;
                    System.out.println("  🗑️ " + label(entry.getKey()) + " Видалено через Iterator.remove(): " + task);
                }
            }
        }
        return removed;
    }

    private static String label(Priority priority) {
        return String.format("%-10s", "[" + priority + "]");
    }

    private static void printBoard(EnumMap<Priority, ArrayList<String>> board) {
        for (Map.Entry<Priority, ArrayList<String>> entry : board.entrySet()) {
            System.out.println("  " + label(entry.getKey()) + " (" + entry.getValue().size() + " шт.): " + entry.getValue());
        }
    }

    public static void main(String[] args) {
        EnumMap<Priority, ArrayList<String>> board = new EnumMap<>(Priority.class);

        // Додаємо навмисно не в порядку enum — EnumMap все одно виведе LOW -> CRITICAL
        addTask(board, Priority.CRITICAL, "Усунути витік пам'яті на проді");
        addTask(board, Priority.CRITICAL, "Відновити резервну копію БД [DONE]");
        addTask(board, Priority.LOW, "Оновити README проєкту");
        addTask(board, Priority.LOW, "Очистити старі логи [DONE]");
        addTask(board, Priority.HIGH, "Оптимізувати SQL-запит");
        addTask(board, Priority.HIGH, "Виправити баг авторизації [DONE]");
        addTask(board, Priority.MEDIUM, "Додати unit-тести для сервісу");
        addTask(board, Priority.MEDIUM, "Налаштувати GitHub Actions [DONE]");

        System.out.println("================ ДОШКА ПРІОРИТЕТІВ ЗАДАЧ (ENUMMAP + ITERATOR) ================");
        System.out.println("[1. ПОЧАТКОВИЙ СТАН ДОШКИ (ПОРЯДОК ENUM: LOW -> CRITICAL)]:");
        printBoard(board);
        System.out.println("  Загальна кількість задач на дошці: " + getTotalCount(board));

        System.out.println();
        System.out.println("[2. ПЕРЕВІРКА ЗАБОРОНИ NULL-КЛЮЧА В ENUMMAP]:");
        System.out.println("  ❌ Спроба виконати board.put(null, ...):");
        try {
            board.put(null, new ArrayList<>());
        } catch (NullPointerException e) {
            System.out.println("  ⚡ Перехоплено NullPointerException! EnumMap не дозволяє null-ключі (індексація за enum.ordinal()).");
        }

        System.out.println();
        System.out.println("[3. БЕЗПЕЧНЕ ОЧИЩЕННЯ ВИКОНАНИХ ЗАДАЧ ([DONE]) ЧЕРЕЗ ITERATOR.REMOVE()]:");
        int removed = removeCompletedTasks(board);
        System.out.println("  Всього очищено виконаних задач: " + removed);

        System.out.println();
        System.out.println("[4. АКТУАЛЬНИЙ СТАН ДОШКИ ПІСЛЯ ОЧИЩЕННЯ]:");
        printBoard(board);
        System.out.println("  Залишилося активних задач: " + getTotalCount(board));
        System.out.println("===============================================================================");
    }
}
