import java.io.*;
import java.net.*;
import java.util.Scanner;

/**
 * MULTITHREADED CHAT CLIENT (ClientTCP).
 *
 * Berkeley socket primitives (Java equivalents):
 *   socket() + connect() -> new Socket(host, PORT)
 *   send() / recv()      -> DataOutputStream / DataInputStream
 *   close()              -> try-with-resources
 *
 * Two threads share the one TCP connection:
 *   main thread     reads the keyboard and sends each line to the server
 *   receiver thread blocks in readUTF() until the server sends TCP data,
 *                   then prints the message (so incoming chat appears at once)
 *
 * Host is "localhost" and port is 3333. To chat across machines
 * (wired/wireless), pass the server's IP as the first argument:
 *   java ClientTCP 192.168.1.10
 *
 * Commands: /list shows who is online, /quit leaves the chat.
 */
public class ClientTCP {

    private static final int PORT = 3333;
    private static volatile boolean quitting = false;

    public static void main(String[] args) throws IOException {
        String host = (args.length > 0) ? args[0] : "localhost";
        Scanner sc = new Scanner(System.in);

        try (Socket socket = new Socket(host, PORT);
             DataInputStream in = new DataInputStream(socket.getInputStream());
             DataOutputStream out = new DataOutputStream(socket.getOutputStream())) {

            System.out.println("[Client] Connected to " + host + ":" + PORT);

            // Join: send the name and wait for the server's answer
            System.out.print("Enter your name: ");
            out.writeUTF(sc.nextLine().trim());
            out.flush();

            String reply = in.readUTF();
            if (reply.startsWith("ERROR")) {
                System.out.println("[Client] " + reply);
                return;
            }
            System.out.println(reply);
            System.out.println("Type a message and press Enter. Commands: /list, /quit\n");

            // Receiver thread: waits for TCP data from the server
            Thread receiver = new Thread(() -> {
                try {
                    while (true) {
                        System.out.println(in.readUTF());   // blocks until data arrives
                    }
                } catch (IOException e) {
                    if (!quitting) {
                        System.out.println("[Client] Disconnected from server.");
                        System.exit(0);
                    }
                }
            });
            receiver.setDaemon(true);
            receiver.start();

            // Main thread: send what the user types
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;
                if (line.equalsIgnoreCase("/quit")) quitting = true;
                out.writeUTF(line);
                out.flush();
                if (quitting) break;
            }
            System.out.println("[Client] Left the chat.");
        } catch (ConnectException e) {
            System.out.println("[Client] Could not connect. Make sure the Server is running first.");
        }
    }
}
