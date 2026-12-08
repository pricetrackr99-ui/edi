
import java.net.*;
import java.io.*;
import java.util.Scanner;

public class PeerToPeer {

    public static void main(String[] args) throws Exception {

        if (args.length != 2) {
            System.out.println("Usage: java PeerToPeer <ownTCPPort> <peerTCPPort>");
            return;
        }

        final int ownTCP = Integer.parseInt(args[0]);
        final int peerTCP = Integer.parseInt(args[1]);

        final int ownUDP = ownTCP + 1;
        final int peerUDP = peerTCP + 1;

        // TCP receiver
        Thread tcpThread = new Thread(() -> {
            try (ServerSocket server = new ServerSocket(ownTCP)) {
                System.out.println("TCP listening on port " + ownTCP);

                while (true) {
                    try (Socket socket = server.accept()) {
                        BufferedReader in = new BufferedReader(
                            new InputStreamReader(socket.getInputStream()));

                        System.out.println("\nTCP received: " + in.readLine());
                    }
                }
            } catch (Exception e) {
                System.out.println("TCP error: " + e.getMessage());
            }
        });

        // UDP receiver
        Thread udpThread = new Thread(() -> {
            try (DatagramSocket socket = new DatagramSocket(ownUDP)) {
                System.out.println("UDP listening on port " + ownUDP);

                while (true) {
                    byte[] buffer = new byte[1024];
                    DatagramPacket packet =
                        new DatagramPacket(buffer, buffer.length);

                    socket.receive(packet);

                    String message = new String(
                        packet.getData(), 0, packet.getLength());

                    System.out.println("\nUDP received: " + message);
                }
            } catch (Exception e) {
                System.out.println("UDP error: " + e.getMessage());
            }
        });

        tcpThread.setDaemon(true);
        udpThread.setDaemon(true);

        tcpThread.start();
        udpThread.start();

        Scanner sc = new Scanner(System.in);

        System.out.println("Peer started.");
        System.out.println("Commands: tcp <message>, udp <message>, quit");

        while (true) {
            System.out.print("Enter message: ");
            String input = sc.nextLine();

            if (input.equalsIgnoreCase("quit")) {
                break;
            }

            if (input.startsWith("tcp ")) {
                String message = input.substring(4);

                try (Socket socket =
                    new Socket("127.0.0.1", peerTCP)) {

                    PrintWriter out = new PrintWriter(
                        socket.getOutputStream(), true);

                    out.println(message);
                    System.out.println("TCP message sent.");
                }

            } else if (input.startsWith("udp ")) {
                String message = input.substring(4);
                byte[] data = message.getBytes();

                try (DatagramSocket socket = new DatagramSocket()) {
                    DatagramPacket packet = new DatagramPacket(
                        data, data.length,
                        InetAddress.getByName("127.0.0.1"), peerUDP);

                    socket.send(packet);
                    System.out.println("UDP message sent.");
                }

            } else {
                System.out.println("Invalid command.");
            }
        }

        sc.close();
        System.out.println("Peer stopped.");
    }
}
