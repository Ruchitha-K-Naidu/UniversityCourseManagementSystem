import java.net.*;

public class CourseMulticastReceiver {

    public static void main(String[] args) {
        try {
            MulticastSocket socket = new MulticastSocket(4446);
            InetAddress group = InetAddress.getByName("230.0.0.0");

            socket.joinGroup(group);
            System.out.println("Joined multicast group");

            byte[] buffer = new byte[1024];
            DatagramPacket packet =
                    new DatagramPacket(buffer, buffer.length);

            socket.receive(packet);

            System.out.println("Notification: " +
                    new String(packet.getData(), 0, packet.getLength()));


            socket.leaveGroup(group);
            socket.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
