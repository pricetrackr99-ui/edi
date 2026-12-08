
import java.net.*;
import java.io.*;

public class PacketAnalysis {

    public static void main(String[] args) throws Exception {

        // TCP Server
        Thread tcpServer = new Thread(() -> {
            try {
                ServerSocket server = new ServerSocket(5000);
                System.out.println("TCP Server listening on port 5000...");

                Socket client = server.accept();
                System.out.println("TCP Client connected!");

                client.close();
                server.close();

            } catch (Exception e) {
                System.out.println("TCP Server: " + e.getMessage());
            }
        });

        // UDP Receiver
        Thread udpReceiver = new Thread(() -> {
            try {
                DatagramSocket socket = new DatagramSocket(5001);
                byte[] buffer = new byte[1024];

                DatagramPacket packet =
                    new DatagramPacket(buffer, buffer.length);

                System.out.println("UDP Receiver listening on port 5001...");

                socket.receive(packet);

                System.out.println("UDP Received: " +
                    new String(packet.getData(), 0, packet.getLength()));

                socket.close();

            } catch (Exception e) {
                System.out.println("UDP Receiver: " + e.getMessage());
            }
        });

        tcpServer.start();
        udpReceiver.start();

        Thread.sleep(1000);

        // TCP Client
        try {
            Socket tcpSocket = new Socket("127.0.0.1", 5000);
            System.out.println("TCP connection successful.");
            tcpSocket.close();
        } catch (IOException e) {
            System.out.println("TCP connection failed.");
        }

        // UDP Sender
        DatagramSocket udpSocket = new DatagramSocket();

        byte[] data = "Hello from UDP".getBytes();

        InetAddress ip = InetAddress.getByName("127.0.0.1");

        DatagramPacket udpPacket = new DatagramPacket(
            data, data.length, ip, 5001);

        udpSocket.send(udpPacket);

        System.out.println("UDP packet sent.");

        udpSocket.close();

        tcpServer.join();
        udpReceiver.join();

        System.out.println("Packet transmission completed.");
    }
}
