package org.example;

import java.io.*;
import java.util.*;

public class StudentOperations {

    // Класс, представляющий студента
    static class Student {
        private long num;        // номер зачетки
        private String name;     // имя студента
        private int group;       // номер группы
        private double grade;    // средний балл

        public Student(long num, String name, int group, double grade) {
            this.num = num;
            this.name = name;
            this.group = group;
            this.grade = grade;
        }

        public long getNum() { return num; }
        public String getName() { return name; }
        public int getGroup() { return group; }
        public double getGrade() { return grade; }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            Student student = (Student) obj;
            return num == student.num &&
                    group == student.group &&
                    Double.compare(student.grade, grade) == 0 &&
                    Objects.equals(name, student.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(num, name, group, grade);
        }

        @Override
        public String toString() {
            return String.format("Зачетка: %d, Имя: %-10s, Группа: %d, Средний балл: %.2f",
                    num, name, group, grade);
        }

        // Метод для сохранения в строку в нужном формате
        public String toFormattedString(int index) {
            return String.format("%d. Зачетка: %d, Имя: %s, Группа: %d, Средний балл: %.2f",
                    index, num, name, group, grade);
        }

        // Метод для сохранения в строку (CSV формат)
        public String toCSV() {
            return num + ";" + name + ";" + group + ";" + grade;
        }

        // Метод для создания из строки
        public static Student fromCSV(String csvLine) {
            String[] parts = csvLine.split(";");
            if (parts.length != 4) {
                throw new IllegalArgumentException("Неверный формат строки: " + csvLine);
            }
            long num = Long.parseLong(parts[0]);
            String name = parts[1];
            int group = Integer.parseInt(parts[2]);
            double grade = Double.parseDouble(parts[3]);
            return new Student(num, name, group, grade);
        }
    }

    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            showMainMenu();
            int choice = getIntInput("Выберите операцию: ");

            switch (choice) {
                case 1:
                    showFileCreationMenu();
                    break;
                case 2:
                    performUnion();
                    break;
                case 3:
                    performIntersection();
                    break;
                case 4:
                    performDifference();
                    break;
                case 5:
                    createSampleFiles();
                    break;
                case 6:
                    viewFileContents();
                    break;
                case 0:
                    System.out.println("Выход из программы.");
                    scanner.close();
                    return;
                default:
                    System.out.println("Неверный выбор. Попробуйте снова.");
            }
            System.out.println();
        }
    }

    private static void showMainMenu() {
        System.out.println("=== ОПЕРАЦИИ НАД ФАЙЛАМИ СТУДЕНТОВ ===");
        System.out.println("1. Создать файл студентов");
        System.out.println("2. Объединение (A ∪ B)");
        System.out.println("3. Пересечение (A ∩ B)");
        System.out.println("4. Разность (A - B)");
        System.out.println("5. Создать примеры файлов");
        System.out.println("6. Просмотреть содержимое файла");
        System.out.println("0. Выход");
        System.out.println("--------------------------------------");
    }

    // Меню создания файлов
    private static void showFileCreationMenu() {
        System.out.println("\n=== СОЗДАНИЕ ФАЙЛА СТУДЕНТОВ ===");
        String filename = getStringInput("Введите имя файла: ");

        List<Student> students = new ArrayList<>();

        while (true) {
            System.out.println("\nДобавить нового студента? (да/нет)");
            String answer = scanner.nextLine().toLowerCase();

            if (answer.equals("нет") || answer.equals("н") || answer.equals("no") || answer.equals("n")) {
                break;
            }

            System.out.println("\n--- Ввод данных студента ---");
            long num = getLongInput("Номер зачетки: ");
            String name = getStringInput("Имя студента: ");
            int group = getIntInput("Номер группы: ");
            double grade = getDoubleInput("Средний балл: ");

            Student student = new Student(num, name, group, grade);
            students.add(student);

            System.out.println("Студент добавлен: " + student);
        }

        try {
            writeStudentsToFileFormatted(filename, students);
            System.out.println("\nФайл '" + filename + "' успешно создан!");
            System.out.println("Количество записей: " + students.size());

            // Показать содержимое созданного файла
            System.out.println("\nСодержимое файла:");
            System.out.println("-------------------");
            for (int i = 0; i < students.size(); i++) {
                System.out.println(students.get(i).toFormattedString(i + 1));
            }

        } catch (IOException e) {
            System.out.println("Ошибка при создании файла: " + e.getMessage());
        }
    }

    // Операция объединения
    private static void performUnion() {
        System.out.println("\n=== ОПЕРАЦИЯ ОБЪЕДИНЕНИЯ (A ∪ B) ===");
        String file1 = getStringInput("Введите имя первого файла: ");
        String file2 = getStringInput("Введите имя второго файла: ");
        String outputFile = getStringInput("Введите имя выходного файла: ");

        try {
            List<Student> list1 = readStudentsFromFile(file1);
            List<Student> list2 = readStudentsFromFile(file2);

            Set<Student> unionSet = new HashSet<>();
            unionSet.addAll(list1);
            unionSet.addAll(list2);

            List<Student> result = new ArrayList<>(unionSet);
            writeStudentsToFileFormatted(outputFile, result);

            System.out.println("Операция объединения завершена успешно!");
            System.out.println("Результирующий файл: " + outputFile);
            System.out.println("Количество записей в результате: " + result.size());

            // Показать результат
            System.out.println("\nРезультат операции:");
            for (int i = 0; i < result.size(); i++) {
                System.out.println(result.get(i).toFormattedString(i + 1));
            }

        } catch (IOException e) {
            System.out.println("Ошибка при выполнении операции: " + e.getMessage());
        }
    }

    // Операция пересечения
    private static void performIntersection() {
        System.out.println("\n=== ОПЕРАЦИЯ ПЕРЕСЕЧЕНИЯ (A ∩ B) ===");
        String file1 = getStringInput("Введите имя первого файла: ");
        String file2 = getStringInput("Введите имя второго файла: ");
        String outputFile = getStringInput("Введите имя выходного файла: ");

        try {
            List<Student> list1 = readStudentsFromFile(file1);
            List<Student> list2 = readStudentsFromFile(file2);

            Set<Student> set1 = new HashSet<>(list1);
            List<Student> result = new ArrayList<>();

            for (Student student : list2) {
                if (set1.contains(student)) {
                    result.add(student);
                }
            }

            writeStudentsToFileFormatted(outputFile, result);

            System.out.println("Операция пересечения завершена успешно!");
            System.out.println("Результирующий файл: " + outputFile);
            System.out.println("Количество записей в результате: " + result.size());

            // Показать результат
            if (result.isEmpty()) {
                System.out.println("Нет общих записей между файлами.");
            } else {
                System.out.println("\nОбщие записи:");
                for (int i = 0; i < result.size(); i++) {
                    System.out.println(result.get(i).toFormattedString(i + 1));
                }
            }

        } catch (IOException e) {
            System.out.println("Ошибка при выполнении операции: " + e.getMessage());
        }
    }

    // Операция разности
    private static void performDifference() {
        System.out.println("\n=== ОПЕРАЦИЯ РАЗНОСТИ (A - B) ===");
        String file1 = getStringInput("Введите имя первого файла (A): ");
        String file2 = getStringInput("Введите имя второго файла (B): ");
        String outputFile = getStringInput("Введите имя выходного файла: ");

        try {
            List<Student> list1 = readStudentsFromFile(file1);
            List<Student> list2 = readStudentsFromFile(file2);

            Set<Student> set2 = new HashSet<>(list2);
            List<Student> result = new ArrayList<>();

            for (Student student : list1) {
                if (!set2.contains(student)) {
                    result.add(student);
                }
            }

            writeStudentsToFileFormatted(outputFile, result);

            System.out.println("Операция разности завершена успешно!");
            System.out.println("Результирующий файл: " + outputFile);
            System.out.println("Количество записей в результате: " + result.size());

            // Показать результат
            if (result.isEmpty()) {
                System.out.println("Все записи из первого файла присутствуют во втором файле.");
            } else {
                System.out.println("\nЗаписи из первого файла, отсутствующие во втором:");
                for (int i = 0; i < result.size(); i++) {
                    System.out.println(result.get(i).toFormattedString(i + 1));
                }
            }

        } catch (IOException e) {
            System.out.println("Ошибка при выполнении операции: " + e.getMessage());
        }
    }

    // Создание примеров файлов для тестирования
    private static void createSampleFiles() {
        System.out.println("\n=== СОЗДАНИЕ ПРИМЕРНЫХ ФАЙЛОВ ===");

        // Файл 1
        List<Student> file1Students = Arrays.asList(
                new Student(1001, "Иван", 101, 4.5),
                new Student(1002, "Мария", 101, 4.8),
                new Student(1003, "Петр", 102, 3.9),
                new Student(1004, "Анна", 103, 4.2)
        );

        // Файл 2
        List<Student> file2Students = Arrays.asList(
                new Student(1002, "Мария", 101, 4.8),
                new Student(1004, "Анна", 103, 4.2),
                new Student(1005, "Сергей", 102, 4.1),
                new Student(1006, "Ольга", 104, 4.7)
        );

        try {
            writeStudentsToFileFormatted("students1.txt", file1Students);
            writeStudentsToFileFormatted("students2.txt", file2Students);

            System.out.println("Примеры файлов созданы успешно!");
            System.out.println("students1.txt - содержит 4 записи");
            System.out.println("students2.txt - содержит 4 записи");
            System.out.println("Общие записи: Мария (1002), Анна (1004)");

            System.out.println("\nСодержимое students1.txt:");
            for (int i = 0; i < file1Students.size(); i++) {
                System.out.println(file1Students.get(i).toFormattedString(i + 1));
            }

            System.out.println("\nСодержимое students2.txt:");
            for (int i = 0; i < file2Students.size(); i++) {
                System.out.println(file2Students.get(i).toFormattedString(i + 1));
            }

        } catch (IOException e) {
            System.out.println("Ошибка при создании файлов: " + e.getMessage());
        }
    }

    // Просмотр содержимого файла
    private static void viewFileContents() {
        System.out.println("\n=== ПРОСМОТР СОДЕРЖИМОГО ФАЙЛА ===");
        String filename = getStringInput("Введите имя файла: ");

        try {
            List<Student> students = readStudentsFromFile(filename);
            System.out.println("Содержимое файла '" + filename + "':");
            System.out.println("--------------------------------------");

            if (students.isEmpty()) {
                System.out.println("Файл пуст.");
            } else {
                for (int i = 0; i < students.size(); i++) {
                    System.out.println(students.get(i).toFormattedString(i + 1));
                }
            }
            System.out.println("Всего записей: " + students.size());

        } catch (IOException e) {
            System.out.println("Ошибка при чтении файла: " + e.getMessage());
        }
    }

    // Чтение списка студентов из файла с UTF-8 кодировкой
    private static List<Student> readStudentsFromFile(String filename) throws IOException {
        List<Student> students = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(filename), "UTF-8"))) {

            String line;
            while ((line = reader.readLine()) != null) {
                // Пропускаем строки с номерами (которые начинаются с цифры и точки)
                if (line.matches("^\\d+\\.\\s.*")) {
                    // Это строка в формате "1. Зачетка: ..." - извлекаем данные
                    String data = line.replaceFirst("^\\d+\\.\\s*", "");
                    try {
                        // Парсим строку в формате "Зачетка: X, Имя: Y, Группа: Z, Средний балл: W"
                        Student student = parseFormattedLine(data);
                        if (student != null) {
                            students.add(student);
                        }
                    } catch (Exception e) {
                        System.err.println("Ошибка парсинга строки: " + line);
                    }
                }
                // Также поддерживаем старый CSV формат для обратной совместимости
                else if (!line.startsWith("#") && !line.trim().isEmpty() && line.contains(";")) {
                    try {
                        Student student = Student.fromCSV(line);
                        students.add(student);
                    } catch (Exception e) {
                        System.err.println("Ошибка чтения строки: " + line);
                    }
                }
            }
        } catch (FileNotFoundException e) {
            throw new IOException("Файл не найден: " + filename);
        }
        return students;
    }

    // Парсинг строки в формате "Зачетка: X, Имя: Y, Группа: Z, Средний балл: W"
    private static Student parseFormattedLine(String line) {
        try {
            // Разделяем по запятым, но учитываем, что в имени могут быть запятые
            String[] parts = line.split(",\\s*");

            long num = 0;
            String name = "";
            int group = 0;
            double grade = 0.0;

            for (String part : parts) {
                if (part.startsWith("Зачетка:")) {
                    num = Long.parseLong(part.replace("Зачетка:", "").trim());
                } else if (part.startsWith("Имя:")) {
                    name = part.replace("Имя:", "").trim();
                } else if (part.startsWith("Группа:")) {
                    group = Integer.parseInt(part.replace("Группа:", "").trim());
                } else if (part.startsWith("Средний балл:")) {
                    grade = Double.parseDouble(part.replace("Средний балл:", "").trim());
                }
            }

            return new Student(num, name, group, grade);
        } catch (Exception e) {
            return null;
        }
    }

    // Запись списка студентов в файл в нужном формате
    private static void writeStudentsToFileFormatted(String filename, List<Student> students) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filename), "UTF-8"))) {

            for (int i = 0; i < students.size(); i++) {
                writer.write(students.get(i).toFormattedString(i + 1));
                writer.newLine();
            }
        }
    }

    // Старый метод для обратной совместимости (CSV формат)
    private static void writeStudentsToFile(String filename, List<Student> students) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filename), "UTF-8"))) {

            writer.write("# Файл студентов");
            writer.newLine();
            writer.write("# Формат: номер_зачетки;имя;группа;средний_балл");
            writer.newLine();

            for (Student student : students) {
                writer.write(student.toCSV());
                writer.newLine();
            }
        }
    }

    // Вспомогательные методы для ввода данных
    private static String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    private static int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                int value = Integer.parseInt(scanner.nextLine());
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите целое число.");
            }
        }
    }

    private static long getLongInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Long.parseLong(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите число.");
            }
        }
    }

    private static double getDoubleInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Double.parseDouble(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите число.");
            }
        }
    }
}