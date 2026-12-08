import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * MULTITHREADED UDP CHAT CLIENT (ClientUDP).
 *
 * Berkeley socket primitives (Java equivalents):
 *   socket()   -> new DatagramSocket()
 *   sendto()   -> socket.send(packet)
 *   recvfrom() -> socket.receive(packet)
 *   close()    -> try-with-resources
 *
 * There is no connect(): the client just sends datagrams to the server's
 * address. Two threads share the one socket:
 *   main thread     reads the keyboard and sends each line as a datagram
 *   receiver thread blocks in receive() until a datagram arrives from the
 *                   server, then prints it
 *
 * Joining is the only step that is repeated if no reply arrives (up to 5
 * tries, 2 s apart), because UDP may lose the datagram.
 *
 * Host is "localhost" and port is 5000. To chat across machines
 * (wired/wireless), pass the server's IP as the first argument:
 *   java ClientUDP 192.168.1.10
 *
 * Commands: /list shows who is online, /quit leaves the chat.
 */
public class ClientUDP {

    private static final int PORT = 5000;
    private static final int MAX_LEN = 1400;
    private static volatile boolean quitting = false;

    public static void main(String[] args) throws IOException {
        String host = (args.length > 0) ? args[0] : "localhost";
        InetAddress server = InetAddress.getByName(host);
        Scanner sc = new Scanner(System.in);

        try (DatagramSocket socket = new DatagramSocket()) {
            System.out.println("[Client] Sending to " + host + ":" + PORT + " over UDP");
            System.out.print("Enter your name: ");
            String name = sc.nextLine().trim();

            // Join: send JOIN and wait for the server's answer, repeating if it is lost
            String reply = null;
            socket.setSoTimeout(2000);
            for (int attempt = 1; attempt <= 5 && reply == null; attempt++) {
                send(socket, server, "JOIN " + name);
                try {
                    byte[] buf = new byte[2048];
                    DatagramPacket p = new DatagramPacket(buf, buf.length);
                    socket.receive(p);
                    reply = new String(p.getData(), 0, p.getLength(), StandardCharsets.UTF_8);
                } catch (SocketTimeoutException e) {
                    System.out.println("[Client] No reply, retrying (" + attempt + "/5) ...");
                }
            }
            if (reply == null) {
                System.out.println("[Client] Server not responding. Make sure the Server is running first.");
                return;
            }
            if (reply.startsWith("ERROR")) {
                System.out.println("[Client] " + reply);
                return;
            }
            System.out.println(reply);
            System.out.println("Type a message and press Enter. Commands: /list, /quit\n");

            // Receiver thread: waits for datagrams from the server
            socket.setSoTimeout(0);   // wait forever
            Thread receiver = new Thread(() -> {
                byte[] buf = new byte[2048];
                try {
                    while (true) {
                        DatagramPacket p = new DatagramPacket(buf, buf.length);
                        socket.receive(p);   // blocks until a datagram arrives
                        System.out.println(new String(p.getData(), 0, p.getLength(), StandardCharsets.UTF_8));
                    }
                } catch (IOException e) {
                    if (!quitting) System.out.println("[Client] Receive error: " + e.getMessage());
                }
            });
            receiver.setDaemon(true);
            receiver.start();

            // Main thread: send what the user types
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;

                if (line.equalsIgnoreCase("/quit")) {
                    quitting = true;
                    send(socket, server, "QUIT");
                    break;
                } else if (line.equalsIgnoreCase("/list")) {
                    send(socket, server, "LIST");
                } else if (line.getBytes(StandardCharsets.UTF_8).length > MAX_LEN - 4) {
                    System.out.println("[Client] Message too long (maximum " + (MAX_LEN - 4) + " bytes).");
                } else {
                    send(socket, server, "MSG " + line);
                }
            }
            System.out.println("[Client] Left the chat.");
        }
    }

    private static void send(DatagramSocket socket, InetAddress server, String text) throws IOException {
        byte[] data = text.getBytes(StandardCharsets.UTF_8);
        socket.send(new DatagramPacket(data, data.length, server, PORT));
    }
}
