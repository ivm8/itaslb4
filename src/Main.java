import java.sql.*;
import java.util.Scanner;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class Main {
    public static void main(String[] args) throws SQLException {
        Scanner scan = new Scanner(System.in);
        int count = 1;
        student a = new student();
        vivod b = new vivod();
        zapolnenie c = new zapolnenie();
        otkritie d = new otkritie();
        poisk e = new poisk();
        udalenie f = new udalenie();
        tblica g = new tblica();
        excel h = new excel();
        podkl pod = new podkl();
        pod.sozd();
        Scanner scanner = new Scanner(System.in);
        ArrayList<student> students = new ArrayList<>();
        while (true) {
            System.out.println("Выберите действие");
            System.out.println("1.Ввести данные о студентах");
            System.out.println("2.Вывести данные о студентах");
            System.out.println("3.Вывести строки в таблицу");
            System.out.println("4.Вывести таблицу в строки");
            System.out.println("5.Поиск студента по ID");
            System.out.println("6.Удаление студента по ID");
            System.out.println("7.Вывести все таблицы");
            System.out.println("8.Вывести данные в excel");
            System.out.println("0.Завершение работы");
            int vib = scan.nextInt();
            if (vib == 1) {
                System.out.print("Введите количество студентов (минимум 7): ");
                count = scan.nextInt();
                if (count < 7) {
                    System.out.println("Ошибка! Минимальное количество студентов - 7. Установлено 7.");
                    count = 7;
                }
                for (int i = 0; i < count; i++) {
                    student stud = new sortedStudent();
                    stud.vvod();
                    students.add(stud);
                }
                Collections.sort(students, new Comparator<student>() {
                    @Override
                    public int compare(student s1, student s2) {
                        String[] fio1 = s1.getfio().split(" ");
                        String[] fio2 = s2.getfio().split(" ");
                        String surname1 = fio1.length > 0 ? fio1[0] : "";
                        String surname2 = fio2.length > 0 ? fio2[0] : "";
                        return surname1.compareTo(surname2);
                    }
                });
            }
            if (vib == 2) {
                b.viv(students);
            }
            if (vib == 3) {
                c.zap(pod, count, students);
            }
            if (vib == 0) {
                break;
            }
            if (vib == 4) {
                d.otkr(pod, students);
            }
            if (vib == 5) {
                e.poi(students);
            }
            if (vib == 6) {
                f.udal(students);
            }
            if (vib == 7) {
                g.tabli(pod);
            }
            if (vib == 8) {
                h.excel(students, pod);
            }
        }
    }
}

class podkl extends student {
    Scanner scan = new Scanner(System.in);
    String tablename;
    Statement stat;
    Connection conn;

    void sozd() throws SQLException {
        Scanner scan = new Scanner(System.in);
        String postgresssqlurl = "jdbc:postgresql://localhost:5432/postgres";
        System.out.println("Введите название таблицы");
        tablename = scan.nextLine();
        try {
            conn = DriverManager.getConnection(postgresssqlurl, "postgres", "ae123");
            System.out.println("Подключение прошло успешно");
        } catch (SQLException e) {
            System.out.println("Не удалось подключится к базе данных");
            System.out.println(e);
        }
        if (conn == null) {
            System.out.println("Нет подключения к БД");
        }
        stat = conn.createStatement();
    }
}

class student {
    int id;
    String napr;
    String fio;
    String groop;
    Scanner scan = new Scanner(System.in);

    void vvod() {
        System.out.println("Введите ID студента");
        id = scan.nextInt();
        scan.nextLine();
        System.out.println("Введите ФИО студента");
        fio = scan.nextLine();
        System.out.println("Введите направление студента");
        napr = scan.nextLine();
        System.out.println("Введите группу студента");
        groop = scan.nextLine();
    }

    public int getId() { return id; }
    public String getnapr() { return napr; }
    public String getfio() { return fio; }
    public String getGroop() { return groop; }
}

class sortedStudent extends student {
    @Override
    void vvod() {
        super.vvod();
    }
}

class vivod extends student {
    void viv(ArrayList<student> students) {
        System.out.println("\n" + "=".repeat(90));
        System.out.printf("%-5s %-30s %-25s %-15s%n", "ID", "ФИО", "Направление", "Группа");
        System.out.println("=".repeat(90));
        for (student s : students) {
            System.out.printf("%-5d %-30s %-25s %-15s%n",
                    s.getId(), s.getfio(), s.getnapr(), s.getGroop());
        }
        System.out.println("=".repeat(90));
        System.out.println("Всего студентов: " + students.size());
    }
}

class zapolnenie extends student {
    void zap(podkl x1, int x2, ArrayList<student> studs) throws SQLException {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS " + x1.tablename + " (" +
                "tt1 INT, " +
                "tt2 VARCHAR(50)," +
                "tt3 VARCHAR(50)," +
                "tt4 VARCHAR(50))";
        x1.stat.executeUpdate(createTableSQL);
        System.out.println("Таблица '" + x1.tablename + "' создана");
        String clearTableSQL = "DELETE FROM " + x1.tablename;
        x1.stat.executeUpdate(clearTableSQL);
        String insertSQL = "INSERT INTO " + x1.tablename + " (tt1, tt2, tt3, tt4) VALUES (?, ?, ?, ?)";
        PreparedStatement pstmt = x1.conn.prepareStatement(insertSQL);

        for (int i = 0; i < x2 && i < studs.size(); i++) {
            student currentStudent = studs.get(i);
            int tt1 = currentStudent.getId();
            String tt2 = currentStudent.getnapr();
            String tt3 = currentStudent.getfio();
            String tt4 = currentStudent.getGroop();
            pstmt.setInt(1, tt1);
            pstmt.setString(2, tt2);
            pstmt.setString(3, tt3);
            pstmt.setString(4, tt4);
            pstmt.executeUpdate();
        }

        System.out.println("\nТаблица заполнена " + x2 + " строками данных!");
        pstmt.close();
    }
}

class otkritie extends student {
    void otkr(podkl x1, ArrayList<student> studs) throws SQLException {
        if (x1.stat == null) {
            throw new SQLException("Statement не инициализирован");
        }
        studs.clear();
        String selectSQL = "SELECT tt1, tt2, tt3, tt4 FROM " + x1.tablename;
        ResultSet rs = x1.stat.executeQuery(selectSQL);

        int rowCount = 0;
        while (rs.next()) {
            sortedStudent stud = new sortedStudent();
            int id = rs.getInt("tt1");
            String napr = rs.getString("tt2");
            String fio = rs.getString("tt3");
            String groop = rs.getString("tt4");

            stud.id = id;
            stud.napr = napr;
            stud.fio = fio;
            stud.groop = groop;
            studs.add(stud);
            rowCount++;
        }

        Collections.sort(studs, new Comparator<student>() {
            @Override
            public int compare(student s1, student s2) {
                String[] fio1 = s1.getfio().split(" ");
                String[] fio2 = s2.getfio().split(" ");
                String surname1 = fio1.length > 0 ? fio1[0] : "";
                String surname2 = fio2.length > 0 ? fio2[0] : "";
                return surname1.compareTo(surname2);
            }
        });

        if (rowCount == 0) {
            System.out.println("Таблица пуста! Ни одной записи не загружено.");
        } else {
            System.out.println("Успешно загружено " + rowCount + " записей из таблицы '" + x1.tablename + "' в массив");
        }

        rs.close();
    }
}

class poisk extends student {
    Scanner scan = new Scanner(System.in);

    void poi(ArrayList<student> studs) {
        int prov = 0;
        System.out.println("Введите id студента");
        int ide = scan.nextInt();
        System.out.println("\n" + "=".repeat(90));
        System.out.printf("%-5s %-30s %-25s %-15s%n", "ID", "ФИО", "Направление", "Группа");
        System.out.println("=".repeat(90));
        for (int i = 0; i < studs.size(); i++) {
            if (studs.get(i).id == ide) {
                prov = 1;
                System.out.printf("%-5d %-30s %-25s %-15s%n",
                        studs.get(i).id, studs.get(i).fio, studs.get(i).napr, studs.get(i).groop);
            }
        }
        if (prov == 0) {
            System.out.println("Студент не найден");
        }
        System.out.println("=".repeat(90));
    }
}

class udalenie extends student {
    void udal(ArrayList<student> studs) {
        int prov = 0;
        System.out.println("Введите id студента");
        int ide = scan.nextInt();
        for (int i = 0; i < studs.size(); i++) {
            if (studs.get(i).id == ide) {
                prov = 1;
                studs.remove(i);
                System.out.println("Студент успешно удален");
                break;
            }
        }
        if (prov == 0) {
            System.out.println("Студент не найден");
        }
    }
}

class tblica extends student {
    void tabli(podkl x1) throws SQLException {
        if (x1.stat == null) {
            throw new SQLException("Statement не инициализирован");
        }

        String query = "SELECT table_name " +
                "FROM information_schema.tables " +
                "WHERE table_schema = 'public' " +
                "AND table_type = 'BASE TABLE' " +
                "ORDER BY table_name";

        ResultSet rs = x1.stat.executeQuery(query);

        System.out.println("\n=== Список всех таблиц в базе данных ===");
        int count = 0;
        while (rs.next()) {
            count++;
            String tableName = rs.getString("table_name");
            System.out.println(count + ". " + tableName);
        }

        if (count == 0) {
            System.out.println("Таблиц в базе данных не найдено");
        } else {
            System.out.println("Всего таблиц: " + count);
        }

        rs.close();
    }
}

class excel extends student {
    void excel(ArrayList<student> students, podkl x1) throws SQLException {
        if (x1.stat == null) {
            throw new SQLException("Statement не инициализирован");
        }

        String selectSQL = "SELECT tt1, tt2, tt3, tt4 FROM " + x1.tablename;
        ResultSet rs = x1.stat.executeQuery(selectSQL);

        String filePath = System.getProperty("user.home") + "/Desktop/students_" + x1.tablename + ".csv";

        try (java.io.FileOutputStream fos = new java.io.FileOutputStream(filePath);
             java.io.OutputStreamWriter writer = new java.io.OutputStreamWriter(fos, "UTF-8")) {
            writer.write('\ufeff');
            writer.write("ID\tНаправление\tФИО\tГруппа\n");
            while (rs.next()) {
                int id = rs.getInt("tt1");
                String napr = rs.getString("tt2");
                String fio = rs.getString("tt3");
                String groop = rs.getString("tt4");
                writer.write(id + "\t" + napr + "\t" + fio + "\t" + groop + "\n");
            }
            System.out.println("\nТаблица успешно экспортирована!");
            System.out.println("Файл: " + filePath);
        } catch (java.io.IOException e) {
            System.out.println("Ошибка: " + e.getMessage());
        } finally {
            rs.close();
        }
    }
}