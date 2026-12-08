import java.io.*;
import java.net.*;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MULTITHREADED CHAT SERVER (ServerTCP).
 *
 * Berkeley socket primitives (Java equivalents):
 *   socket() + bind() + listen() -> new ServerSocket(PORT)
 *   accept()                     -> serverSocket.accept()   (blocks until a client connects)
 *   recv() / send()              -> DataInputStream / DataOutputStream
 *   close()                      -> try-with-resources
 *
 * The main thread only calls accept(). Every connected client gets its own
 * thread, which blocks in readUTF() until a TCP segment with data arrives, then
 * relays the message to all the other clients.
 *
 * Protocol (DataInput/OutputStream, one UTF string per message):
 *   Client -> name                 Server -> "Welcome ..." or "ERROR ..."
 *   Client -> text                 Server -> "<name>: text" to every other client
 *   Client -> "/list"              Server -> "Online: a, b, c" to that client
 *   Client -> "/quit"              Server closes that connection
 *   Server console text            "Server: text" to every client
 */
public class ServerTCP {

    private static final int PORT = 3333;

    /** All connected clients, by name. Shared by every handler thread. */
    private static final Map<String, Client> clients = new ConcurrentHashMap<>();

    public static void main(String[] args) throws IOException {
        try (ServerSocket server = new ServerSocket(PORT)) {
            System.out.println("[Server] Listening on port " + PORT + " ...");
            System.out.println("[Server] Type a message here to send it to all clients.\n");

            // Console thread: waits for the operator to type, then sends to every client
            Thread console = new Thread(() -> {
                java.util.Scanner sc = new java.util.Scanner(System.in);
                while (sc.hasNextLine()) {
                    String line = sc.nextLine().trim();
                    if (!line.isEmpty()) broadcast("", "Server: " + line);
                }
            });
            console.setDaemon(true);
            console.start();

            while (true) {
                Socket socket = server.accept();   // waits for the next TCP connection
                new Thread(() -> handle(socket)).start();
            }
        }
    }

    /** Runs in its own thread, one per client. */
    private static void handle(Socket socket) {
        String addr = socket.getInetAddress().getHostAddress() + ":" + socket.getPort();
        Client me = null;

        try (socket;
             DataInputStream in = new DataInputStream(socket.getInputStream());
             DataOutputStream out = new DataOutputStream(socket.getOutputStream())) {

            String name = in.readUTF().trim();
            Client candidate = new Client(name, out);

            if (name.isEmpty() || name.contains(" ") || name.equalsIgnoreCase("Server")
                    || clients.putIfAbsent(name, candidate) != null) {
                out.writeUTF("ERROR Name is empty, contains spaces, reserved, or already in use");
                out.flush();
                return;
            }
            me = candidate;

            me.send("Welcome, " + name + "! Online: " + onlineList());
            System.out.println("[Server] " + name + " joined from " + addr);
            broadcast(name, "* " + name + " joined the chat");

            while (true) {
                String msg = in.readUTF();         // waits for TCP data from this client
                if (msg.equalsIgnoreCase("/quit")) break;
                if (msg.equalsIgnoreCase("/list")) {
                    me.send("Online: " + onlineList());
                    continue;
                }
                System.out.println("[Server] " + name + ": " + msg);
                broadcast(name, name + ": " + msg);
            }
        } catch (EOFException e) {
            // the client closed the connection without sending /quit
        } catch (IOException e) {
            System.out.println("[Server] Connection error (" + addr + "): " + e.getMessage());
        } finally {
            if (me != null) {
                clients.remove(me.name);
                System.out.println("[Server] " + me.name + " left");
                broadcast(me.name, "* " + me.name + " left the chat");
            }
        }
    }

    /** Sends a message to every client except the sender. */
    private static void broadcast(String from, String text) {
        for (Client c : clients.values()) {
            if (!c.name.equals(from)) c.send(text);
        }
    }

    private static String onlineList() {
        return String.join(", ", clients.keySet());
    }

    /** A connected client. send() is synchronized because several threads may write to one socket. */
    private static class Client {
        final String name;
        final DataOutputStream out;

        Client(String name, DataOutputStream out) {
            this.name = name;
            this.out = out;
        }

        synchronized void send(String text) {
            try {
                out.writeUTF(text);
                out.flush();
            } catch (IOException e) {
                // the client's own thread notices the broken connection and cleans up
            }
        }
    }
}
