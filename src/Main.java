import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    static ArrayList<Student> students = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        students.add(new Student(1, "Nguyen Van An", 8.5));
        students.add(new Student(2, "Tran Thi Binh", 7.5));
        students.add(new Student(3, "Le Minh Chau", 9.0));
        students.add(new Student(4, "Pham Quoc Dung", 6.5));
        students.add(new Student(5, "Hoang Mai Linh", 8.0));

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/students", Main::showStudents);
        server.createContext("/add-student", Main::addStudent);
        server.start();

        System.out.println("Open: http://localhost:8080/students");
    }

    static void showStudents(HttpExchange exchange) throws IOException {
        String html = "<h1>Danh sach hoc sinh</h1>";
        html += "<a href='/add-student'>Them hoc sinh</a>";
        html += "<table border='1' cellpadding='8'>";
        html += "<tr><th>ID</th><th>Name</th><th>Score</th></tr>";

        for (Student student : students) {
            html += "<tr>";
            html += "<td>" + student.id + "</td>";
            html += "<td>" + student.name + "</td>";
            html += "<td>" + student.score + "</td>";
            html += "</tr>";
        }

        html += "</table>";
        send(exchange, html);
    }

    static void addStudent(HttpExchange exchange) throws IOException {
        if (exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            Scanner scanner = new Scanner(exchange.getRequestBody(), "UTF-8");
            String data = scanner.hasNextLine() ? scanner.nextLine() : "";
            String[] parts = data.split("&");

            String name = URLDecoder.decode(parts[0].split("=")[1], "UTF-8");
            double score = Double.parseDouble(parts[1].split("=")[1]);
            int id = students.size() + 1;

            students.add(new Student(id, name, score));
            exchange.getResponseHeaders().add("Location", "/students");
            exchange.sendResponseHeaders(302, -1);
            return;
        }

        String html = "<h1>Them hoc sinh</h1>";
        html += "<form method='post'>";
        html += "Name: <input name='name'><br><br>";
        html += "Score: <input name='score' type='number' step='0.1'><br><br>";
        html += "<button type='submit'>Them</button>";
        html += "</form>";
        html += "<br><a href='/students'>Quay lai</a>";

        send(exchange, html);
    }

    static void send(HttpExchange exchange, String html) throws IOException {
        html = "<html><head><meta charset='UTF-8'></head><body>" + html + "</body></html>";
        byte[] bytes = html.getBytes("UTF-8");

        exchange.getResponseHeaders().add("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(200, bytes.length);

        OutputStream output = exchange.getResponseBody();
        output.write(bytes);
        output.close();
    }
}
