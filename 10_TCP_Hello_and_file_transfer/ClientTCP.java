import java.io.*;
import java.net.*;
import java.util.Scanner;

/**
 * TCP CLIENT (ClientTCP): Hello exchange + file transfer.
 *
 * Berkeley socket primitives (Java equivalents):
 *   socket() + connect()  ->  new Socket(HOST, PORT)
 *   send() / recv()       ->  DataOutputStream / DataInputStream
 *   close()               ->  try-with-resources
 *
 * Host is "localhost" and port is 3333. To run against another machine
 * (wired/wireless), pass its IP as the first argument: java ClientTCP 192.168.1.10
 */
public class ClientTCP {
    private static final int PORT = 3333;

    public static void main(String[] args) throws IOException {
        String host = (args.length > 0) ? args[0] : "localhost";
        Scanner sc = new Scanner(System.in);

        try (Socket socket = new Socket(host, PORT);
             DataInputStream in = new DataInputStream(socket.getInputStream());
             DataOutputStream out = new DataOutputStream(socket.getOutputStream())) {

            System.out.println("[Client] Connected to " + host + ":" + PORT);

            // a. Hello exchange
            out.writeUTF("HELLO from Client");
            out.flush();
            System.out.println("[Client] Server says: " + in.readUTF() + "\n");

            // b. File transfer (repeat until 'quit')
            while (true) {
                System.out.print("Enter file path to send (or 'quit'): ");
                String path = sc.nextLine().trim();

                if (path.equalsIgnoreCase("quit")) {
                    out.writeUTF("BYE");
                    out.flush();
                    System.out.println("[Client] Server says: " + in.readUTF());
                    break;
                }

                File file = new File(path);
                if (!file.isFile()) {
                    System.out.println("[Client] File not found: " + path);
                    continue;
                }

                out.writeUTF("FILE");
                out.writeUTF(file.getName());
                out.writeLong(file.length());

                try (FileInputStream fis = new FileInputStream(file)) {
                    byte[] buf = new byte[4096];
                    int n;
                    while ((n = fis.read(buf)) != -1) {
                        out.write(buf, 0, n);
                    }
                }
                out.flush();

                System.out.println("[Client] Sent '" + file.getName() + "' (" + file.length() + " bytes)");
                System.out.println("[Client] Server says: " + in.readUTF() + "\n");
            }
        } catch (ConnectException e) {
            System.out.println("[Client] Could not connect. Make sure the Server is running first.");
        }
    }
}
