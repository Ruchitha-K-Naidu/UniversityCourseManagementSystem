import java.io.*;
import java.net.*;
import java.util.*;

public class CampusClient {

    public static void main(String[] args) {

        try {

            Scanner sc = new Scanner(System.in);

            // -------- InetAddress --------
            InetAddress local = InetAddress.getLocalHost();

            System.out.println("Client System Information");
            System.out.println("Host Name: " + local.getHostName());
            System.out.println("IP Address: " + local.getHostAddress());

            System.out.print("\nEnter another host name (example: localhost): ");
            String host = sc.nextLine();

            InetAddress remote = InetAddress.getByName(host);

            System.out.println("Host IP Address: " + remote.getHostAddress());


            // -------- URLConnection --------
            URL url = new URL("file:info.txt");

            URLConnection con = url.openConnection();

            System.out.println("\nResource Details");
            System.out.println("Content Type: " + con.getContentType());
            System.out.println("Content Length: " + con.getContentLength());

            BufferedReader br =
                    new BufferedReader(
                            new InputStreamReader(con.getInputStream()));

            String line;

            System.out.println("\nResource Content:");

            while ((line = br.readLine()) != null)
                System.out.println(line);

            br.close();


            // -------- UDP Listener --------
            DatagramSocket ds = new DatagramSocket(6000);


            // -------- TCP Client --------
            Socket socket = new Socket("127.0.0.1", 5000);

            BufferedReader in =
                    new BufferedReader(
                            new InputStreamReader(socket.getInputStream()));

            PrintWriter out =
                    new PrintWriter(socket.getOutputStream(), true);


            System.out.println("\nAvailable Services");
            System.out.println("1 Get Student Name");
            System.out.println("2 Get Course");
            System.out.println("3 Get Attendance");
            System.out.println("4 Get Full Student Details");
            System.out.println("5 Get Server Time");

            System.out.print("Enter choice: ");

            int choice = sc.nextInt();

            out.println(choice);

            String response = in.readLine();

            System.out.println("\nServer Result:");
            System.out.println(response);

            socket.close();


            // -------- Receive UDP Notification --------
            byte[] buffer = new byte[1024];

            DatagramPacket packet =
                    new DatagramPacket(buffer, buffer.length);

            ds.receive(packet);

            String msg =
                    new String(packet.getData(), 0, packet.getLength());

            System.out.println("\nUDP Notification: " + msg);

            ds.close();

        }

        catch (Exception e) {
            System.out.println(e);
        }
    }
}