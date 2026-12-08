
import java.net.*;
import java.io.*;

public class PacketAnalysis {
    public static void main(String[] args) throws Exception {

        // TCP packet generation
        try {
            Socket tcpSocket =
                new Socket("127.0.0.1", 5000);
            System.out.println("TCP connection successful.");
            tcpSocket.close();
        } catch (IOException e) {
            System.out.println(
                "TCP: Start the TCP server on port 5000 first.");
        }

        // UDP packet generation
        DatagramSocket udpSocket = new DatagramSocket();
        byte[] data = "Hello from UDP".getBytes();

        InetAddress ip = InetAddress.getByName("127.0.0.1");
        DatagramPacket packet = new DatagramPacket(
            data, data.length, ip, 5001);

        udpSocket.send(packet);
        System.out.println("UDP packet sent.");
        udpSocket.close();
    }
}
