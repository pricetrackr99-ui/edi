
import java.net.*;

public class UDPReceiver {
    public static void main(String[] args) throws Exception {
        DatagramSocket socket = new DatagramSocket(5001);
        byte[] buffer = new byte[1024];

        DatagramPacket packet =
            new DatagramPacket(buffer, buffer.length);

        System.out.println("UDP Receiver listening on port 5001...");
        socket.receive(packet);

        System.out.println("Received: " +
            new String(packet.getData(), 0, packet.getLength()));

        socket.close();
    }
}
