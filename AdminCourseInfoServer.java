import java.io.*;
import java.net.*;

public class AdminCourseInfoServer {

    public static void main(String[] args) {
        try (ServerSocket server = new ServerSocket(6000)) {

            System.out.println("Admin Course Info Server started...");

            while (true) {
                Socket client = server.accept();

                BufferedReader in = new BufferedReader(
                        new InputStreamReader(client.getInputStream()));
                PrintWriter out = new PrintWriter(
                        client.getOutputStream(), true);

                // 🔹 Read and clean input
                String courseCode = in.readLine();
                courseCode = courseCode.trim();

                // 🔹 Debug print (VERY IMPORTANT)
                System.out.println("Received from client: [" + courseCode + "]");

                String info;

                switch (courseCode) {

                    case "BCA101":
                        info = "Instructor: Prof. Anitha | Duration: 60 hrs | Language: Java";
                        break;

                    case "BCA102":
                        info = "Instructor: Prof. Kumar | Duration: 45 hrs | Language: C";
                        break;

                    case "AI330":
                        info = "Instructor: Dr. Sharma | Duration: 40 hrs | Lab: Yes";
                        break;

                    default:
                        info = "Extra course details will be updated soon";
                }

                // 🔹 Send response to client
                out.println(info);

                client.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
