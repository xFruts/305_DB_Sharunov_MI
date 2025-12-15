package ru.maxow;

import java.sql.*;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final String DB_URL = "jdbc:sqlite:C:\\Users\\keksi\\IdeaProjects\\305_DB_Sharunov_MI\\Task07\\university";

    static class Student {
        String groupNumber;
        String direction;
        String fullName;
        String gender;
        String birthDate;
        String studentId;


        public Student(String groupNumber, String direction, String fullName,
                       String gender, String birthDate, String studentId) {
            this.groupNumber = groupNumber;
            this.direction = direction;
            this.fullName = fullName;
            this.gender = gender;
            this.birthDate = birthDate;
            this.studentId = studentId;
        }
    }

    static class Group {
        String groupNumber;
        int graduationYear;

        public Group(String groupNumber, int graduationYear) {
            this.groupNumber = groupNumber;
            this.graduationYear = graduationYear;
        }
    }


    public static void main(String[] args) {
        try {
            Class.forName("org.sqlite.JDBC");

            try (Connection conn = DriverManager.getConnection(DB_URL)) {
                System.out.println("Список студентов");

                List<Group> activeGroups = getActiveGroups(conn);

                if (activeGroups.isEmpty()) {
                    System.out.println("Группы не найдены");
                    return;
                }

                System.out.println("Доступные номера групп");
                List<String> groupNumbers = activeGroups.stream()
                    .map(g -> g.groupNumber)
                    .sorted()
                    .toList();

                for (int i = 0; i < groupNumbers.size(); i++) {
                    System.out.printf("%d. %s\n", i + 1, groupNumbers.get(i));
                }

                String selectedGroup = getUserInputGroup(groupNumbers);

                List<Student> students = getStudents(conn, selectedGroup);

                if (students.isEmpty()) {
                    System.out.println("Студенты не найдены");
                    return;
                }

                printStudentsTable(students);

            } catch (SQLException e) {
                System.err.println("Не удалось подключиться к базе данных");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite драйвер не найден.");
            System.err.println(e);
        }
    }

    private static void printStudentsTable(List<Student> students) {
        int maxGroupLen = Math.max(12, students.stream().mapToInt(s -> s.groupNumber.length()).max().orElse(12));
        int maxDirectionLen = Math.max(20, students.stream().mapToInt(s -> s.direction.length()).max().orElse(20));
        int maxNameLen = Math.max(25, students.stream().mapToInt(s -> s.fullName.length()).max().orElse(25));
        int maxGenderLen = Math.max(4, students.stream().mapToInt(s -> s.gender.length()).max().orElse(4));
        int maxBirthLen = Math.max(10, students.stream().mapToInt(s -> s.birthDate.length()).max().orElse(10));
        int maxStudentIdLen = Math.max(15, students.stream().mapToInt(s -> s.studentId.length()).max().orElse(15));

        System.out.println("\nСПИСОК СТУДЕНТОВ");

        System.out.print("┌");
        printLine(maxGroupLen + 2);
        System.out.print("┬");
        printLine(maxDirectionLen + 2);
        System.out.print("┬");
        printLine(maxNameLen + 2);
        System.out.print("┬");
        printLine(maxGenderLen + 2);
        System.out.print("┬");
        printLine(maxBirthLen + 2);
        System.out.print("┬");
        printLine(maxStudentIdLen + 2);
        System.out.println("┐");

        String format = "│ %-" + maxGroupLen + "s │ %-" +
            maxDirectionLen + "s │ %-" + maxNameLen + "s │ %-" +
            maxGenderLen + "s │ %-" + maxBirthLen + "s │ %-" +
            maxStudentIdLen + "s │\n";
        System.out.printf(format,
            "Номер группы", "Направление", "ФИО", "Пол", "Дата рожд.", "Студ. билет");

        System.out.print("├");
        printLine(maxGroupLen + 2);
        System.out.print("┼");
        printLine(maxDirectionLen + 2);
        System.out.print("┼");
        printLine(maxNameLen + 2);
        System.out.print("┼");
        printLine(maxGenderLen + 2);
        System.out.print("┼");
        printLine(maxBirthLen + 2);
        System.out.print("┼");
        printLine(maxStudentIdLen + 2);
        System.out.println("┤");

        for (Student student : students) {
            System.out.printf(format,
                student.groupNumber,
                student.direction,
                student.fullName,
                student.gender,
                student.birthDate,
                student.studentId);
        }

        System.out.print("└");
        printLine(maxGroupLen + 2);
        System.out.print("┴");
        printLine(maxDirectionLen + 2);
        System.out.print("┴");
        printLine(maxNameLen + 2);
        System.out.print("┴");
        printLine(maxGenderLen + 2);
        System.out.print("┴");
        printLine(maxBirthLen + 2);
        System.out.print("┴");
        printLine(maxStudentIdLen + 2);
        System.out.println("┘");

        System.out.println("\nВсего студентов: " + students.size());
    }

    private static void printLine(int length) {
        for (int i = 0; i < length; i++) {
            System.out.print("─");
        }
    }

    private static List<Student> getStudents(Connection conn, String groupNumber) {
        List<Student> students = new ArrayList<>();
        int currentYear = Year.now().getValue();

        String sql = """
        SELECT s.full_name, s.gender,
        s.birth_date, s.student_id, g.group_number, g.direction
        FROM students s
        JOIN "groups" g ON s.group_id = g.id
        WHERE g.graduation_year >= ?
        """;

        if (groupNumber != null && !groupNumber.isEmpty()) {
            sql += "AND g.group_number = ? ";
        }

        sql += "ORDER BY g.group_number, s.full_name";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, currentYear);
            if (groupNumber != null && !groupNumber.isEmpty()) {
                stmt.setString(2, groupNumber);
            }

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String fullName = rs.getString("full_name");

                Student student = new Student(
                    rs.getString("group_number"),
                    rs.getString("direction"),
                    fullName,
                    rs.getString("gender"),
                    rs.getString("birth_date"),
                    rs.getString("student_id")
                );
                students.add(student);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return students;
    }

    private static String getUserInputGroup(List<String> availableGroups) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("\nВведите номер группы (Enter для выбора всех групп): ");
            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                return null;
            }

            if (availableGroups.contains(input)) {
                return input;
            }

            System.out.println("Ошибка: такой группы нет в списке доступных групп.");
            System.out.println("Доступные группы: " + String.join(", ", availableGroups));
        }
    }

    private static List<Group> getActiveGroups(Connection conn) {
        List<Group> groups = new ArrayList<>();
        int currentYear = Year.now().getValue();

        String sql = """
        SELECT DISTINCT group_number, graduation_year
        FROM "groups"
        WHERE graduation_year >= ?
        ORDER BY group_number
        """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, currentYear);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String groupNumber = rs.getString("group_number");
                int graduationYear = rs.getInt("graduation_year");
                groups.add(new Group(groupNumber, graduationYear));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return groups;
    }
}