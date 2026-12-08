import java.io.*;
import java.net.*;

/**
 * TCP SERVER (ServerTCP): Hello exchange + file transfer.
 *
 * Berkeley socket primitives (Java equivalents):
 *   socket() + bind() + listen()  ->  new ServerSocket(PORT)
 *   accept()                      ->  serverSocket.accept()
 *   recv() / send()               ->  DataInputStream / DataOutputStream
 *   close()                       ->  try-with-resources
 *
 * Protocol (DataInput/OutputStream):
 *   Client   -> "HELLO from Client"        Server -> "HELLO from Server"
 *   Client   -> "FILE", name, size(long), <size raw bytes>
 *   Server -> "OK received <size> bytes as <name>"
 *   Client   -> "BYE"                      Server -> "Goodbye"
 *
 * Received files are saved in the "received" folder next to the program.
 */
public class ServerTCP {
    private static final int PORT = 3333;

    public static void main(String[] args) throws IOException {
        try (ServerSocket server = new ServerSocket(PORT)) {
            System.out.println("[Server] Listening on port " + PORT + " ...");

            try (Socket socket = server.accept();
                 DataInputStream in = new DataInputStream(socket.getInputStream());
                 DataOutputStream out = new DataOutputStream(socket.getOutputStream())) {

                System.out.println("[Server] Client connected from "
                        + socket.getInetAddress().getHostAddress() + ":" + socket.getPort());

                // a. Hello exchange
                System.out.println("[Server] Client says: " + in.readUTF());
                out.writeUTF("HELLO from Server");
                out.flush();
                System.out.println("[Server] Said hello back.\n");

                File dir = new File("received");
                dir.mkdirs();

                // b. File transfer (repeat until the Client says BYE)
                while (true) {
                    String cmd;
                    try {
                        cmd = in.readUTF();
                    } catch (EOFException e) {
                        System.out.println("[Server] Client disconnected.");
                        break;
                    }

                    if (cmd.equals("BYE")) {
                        out.writeUTF("Goodbye");
                        out.flush();
                        System.out.println("[Server] Client said BYE. Closing.");
                        break;
                    }

                    if (!cmd.equals("FILE")) {
                        System.out.println("[Server] Unknown command '" + cmd + "' (ignored)");
                        continue;
                    }

                    String name = new File(in.readUTF()).getName(); // strip any path for safety
                    long size = in.readLong();
                    File dest = new File(dir, name);
                    System.out.println("[Server] Receiving '" + name + "' (" + size + " bytes) ...");

                    try (FileOutputStream fos = new FileOutputStream(dest)) {
                        byte[] buf = new byte[4096];
                        long remaining = size;
                        while (remaining > 0) {
                            int n = in.read(buf, 0, (int) Math.min(buf.length, remaining));
                            if (n == -1) throw new EOFException("Connection lost mid-file");
                            fos.write(buf, 0, n);
                            remaining -= n;
                        }
                    }

                    System.out.println("[Server] Saved to " + dest.getPath() + "\n");
                    out.writeUTF("OK received " + size + " bytes as " + name);
                    out.flush();
                }
            }
        }
    }
}
