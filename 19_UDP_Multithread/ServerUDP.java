import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * MULTITHREADED UDP CHAT SERVER (ServerUDP).
 *
 * Berkeley socket primitives (Java equivalents):
 *   socket() + bind() -> new DatagramSocket(PORT)
 *   recvfrom()        -> socket.receive(packet)   (blocks until a datagram arrives)
 *   sendto()          -> socket.send(packet)
 *   close()           -> try-with-resources
 *
 * UDP has no connections, so there is no accept() and no per-client socket.
 * One socket serves everybody. The main thread only blocks in receive(); each
 * datagram it gets is handed to a worker thread (a thread pool) that works out
 * who sent it and relays it. A client is identified by its IP address and port.
 *
 * Datagrams (one UTF-8 string each, at most 1400 bytes):
 *   Client -> "JOIN <name>"   Server -> "Welcome ..." or "ERROR ..."
 *   Client -> "MSG <text>"    Server -> "<name>: text" to every other client
 *   Client -> "LIST"          Server -> "Online: a, b, c" to that client
 *   Client -> "QUIT"          Server removes the client
 *   Server console text       "Server: text" to every client
 *
 * UDP does not guarantee delivery, so a chat message can be lost on a bad
 * network. The server also cannot tell that a client has vanished unless it
 * sends QUIT.
 */
public class ServerUDP {

    private static final int PORT = 5000;

    private static final Map<String, SocketAddress> byName = new ConcurrentHashMap<>();
    private static final Map<SocketAddress, String> byAddr = new ConcurrentHashMap<>();
    private static DatagramSocket socket;

    public static void main(String[] args) throws IOException {
        socket = new DatagramSocket(PORT);
        ExecutorService workers = Executors.newCachedThreadPool();
        System.out.println("[Server] Listening on UDP port " + PORT + " ...");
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

        // Main thread: waits for datagrams and hands each one to a worker thread
        while (true) {
            byte[] buf = new byte[2048];                       // a new buffer per datagram, because
            DatagramPacket p = new DatagramPacket(buf, buf.length); // a worker thread will read it later
            socket.receive(p);                                 // waits for the next UDP datagram
            String text = new String(p.getData(), 0, p.getLength(), StandardCharsets.UTF_8).trim();
            SocketAddress from = p.getSocketAddress();
            workers.execute(() -> handle(from, text));
        }
    }

    /** Runs in a worker thread, once per datagram. */
    private static void handle(SocketAddress from, String text) {
        if (text.startsWith("JOIN ")) {
            join(from, text.substring(5).trim());
            return;
        }

        String name = byAddr.get(from);
        if (name == null) {
            send(from, "ERROR You have not joined. Restart the client.");
            return;
        }

        if (text.startsWith("MSG ")) {
            String msg = text.substring(4);
            System.out.println("[Server] " + name + ": " + msg);
            broadcast(name, name + ": " + msg);
        } else if (text.equals("LIST")) {
            send(from, "Online: " + onlineList());
        } else if (text.equals("QUIT")) {
            byAddr.remove(from);
            byName.remove(name);
            System.out.println("[Server] " + name + " left");
            broadcast(name, "* " + name + " left the chat");
        }
    }

    /** Registers a client. Synchronized so two clients cannot take the same name together. */
    private static synchronized void join(SocketAddress from, String name) {
        SocketAddress existing = byName.get(name);

        if (from.equals(existing)) {                 // the client repeated JOIN (our reply was lost)
            send(from, "Welcome, " + name + "! Online: " + onlineList());
            return;
        }
        if (name.isEmpty() || name.contains(" ") || name.equalsIgnoreCase("Server")
                || existing != null || byAddr.containsKey(from)) {
            send(from, "ERROR Name is empty, contains spaces, reserved, or already in use");
            return;
        }

        byName.put(name, from);
        byAddr.put(from, name);
        send(from, "Welcome, " + name + "! Online: " + onlineList());
        System.out.println("[Server] " + name + " joined from " + from);
        broadcast(name, "* " + name + " joined the chat");
    }

    /** Sends a message to every client except the sender. */
    private static void broadcast(String from, String text) {
        for (Map.Entry<String, SocketAddress> e : byName.entrySet()) {
            if (!e.getKey().equals(from)) send(e.getValue(), text);
        }
    }

    private static void send(SocketAddress to, String text) {
        byte[] data = text.getBytes(StandardCharsets.UTF_8);
        try {
            socket.send(new DatagramPacket(data, data.length, to));
        } catch (IOException e) {
            System.out.println("[Server] Could not send to " + to + ": " + e.getMessage());
        }
    }

    private static String onlineList() {
        return String.join(", ", byName.keySet());
    }
}
