import java.net.*;
import java.io.*;
import java.time.LocalTime;

public class CampusServer {

    public static void main(String[] args) {

        try {

            ServerSocket server = new ServerSocket(5000);
            System.out.println("Campus Server Started...");
            System.out.println("Waiting for client...");

            Socket socket = server.accept();
            System.out.println("Client Connected");

            BufferedReader in =
                    new BufferedReader(
                            new InputStreamReader(socket.getInputStream()));

            PrintWriter out =
                    new PrintWriter(socket.getOutputStream(), true);

            int request = Integer.parseInt(in.readLine());

            String result = "";

            if (request >= 1 && request <= 4) {

                BufferedReader file =
                        new BufferedReader(new FileReader("info.txt"));

                String name = file.readLine();
                String course = file.readLine();
                String attendance = file.readLine();

                file.close();

                if (request == 1)
                    result = name;

                else if (request == 2)
                    result = course;

                else if (request == 3)
                    result = attendance;

                else if (request == 4)
                    result = name + "\n" + course + "\n" + attendance;
            }

            else if (request == 5) {

                result = "Server Time: " + LocalTime.now();
            }

            else {

                result = "Invalid Request";
            }

            out.println(result);


            // -------- UDP Notification --------
            DatagramSocket ds = new DatagramSocket();

            String notify = "Service " + request + " completed by server";

            byte[] data = notify.getBytes();

            DatagramPacket packet =
                    new DatagramPacket(
                            data,
                            data.length,
                            InetAddress.getByName("127.0.0.1"),
                            6000
                    );

            ds.send(packet);
            ds.close();

            socket.close();
            server.close();

        }

        catch (Exception e) {
            System.out.println(e);
        }
    }
}