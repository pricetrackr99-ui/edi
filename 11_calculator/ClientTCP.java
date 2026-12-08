import java.io.*;
import java.net.*;
import java.util.Scanner;

/**
 * CLIENT (ClientTCP): sends calculator expressions to the server.
 *
 * Berkeley socket primitives (Java equivalents):
 *   socket() + connect()  ->  new Socket(host, PORT)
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
            System.out.println("Arithmetic   : + - * / % ^ ( )        e.g. (5+3)*2^3");
            System.out.println("Trigonometry : sin cos tan asin acos atan (degrees)   e.g. sin(30)");
            System.out.println("Also         : sqrt abs log ln\n");

            while (true) {
                System.out.print("Enter expression (or 'quit'): ");
                String expr = sc.nextLine().trim();
                if (expr.isEmpty()) continue;

                out.writeUTF(expr);
                out.flush();

                String reply = in.readUTF();
                System.out.println("[Client] Server says: " + reply + "\n");

                if (expr.equalsIgnoreCase("quit")) break;
            }
        } catch (ConnectException e) {
            System.out.println("[Client] Could not connect. Make sure the Server is running first.");
        }
    }
}
