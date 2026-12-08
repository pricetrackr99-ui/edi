import java.io.*;
import java.net.*;
import java.util.Locale;

/**
 * SERVER (ServerTCP): receives audio and video files over TCP.
 *
 * Berkeley socket primitives (Java equivalents):
 *   socket() + bind() + listen()  ->  new ServerSocket(PORT)
 *   accept()                      ->  serverSocket.accept()
 *   recv() / send()               ->  DataInputStream / DataOutputStream
 *   close()                       ->  try-with-resources
 *
 * Protocol (DataInput/OutputStream):
 *   Client -> "AUDIO" or "VIDEO", name (UTF), size (long), <size raw bytes>
 *   Server -> "OK received <size> in <time>s (<rate> MB/s)"
 *   Client -> "BYE"      Server -> "Goodbye"
 *
 * Files are saved in received/audio and received/video.
 */
public class ServerTCP {
    private static final int PORT = 3333;

    public static void main(String[] args) throws IOException {
        File audioDir = new File("received/audio");
        File videoDir = new File("received/video");
        audioDir.mkdirs();
        videoDir.mkdirs();

        try (ServerSocket server = new ServerSocket(PORT)) {
            System.out.println("[Server] Listening on port " + PORT + " ...");

            try (Socket socket = server.accept();
                 DataInputStream in = new DataInputStream(socket.getInputStream());
                 DataOutputStream out = new DataOutputStream(socket.getOutputStream())) {

                System.out.println("[Server] Client connected from "
                        + socket.getInetAddress().getHostAddress() + ":" + socket.getPort() + "\n");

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

                    if (!cmd.equals("AUDIO") && !cmd.equals("VIDEO")) {
                        System.out.println("[Server] Unknown command '" + cmd + "' (ignored)");
                        continue;
                    }

                    String name = new File(in.readUTF()).getName(); // strip any path for safety
                    long size = in.readLong();
                    File dest = new File(cmd.equals("AUDIO") ? audioDir : videoDir, name);
                    System.out.println("[Server] Receiving " + cmd + " file '" + name + "' ("
                            + humanSize(size) + ") ...");

                    long start = System.nanoTime();
                    try (FileOutputStream fos = new FileOutputStream(dest)) {
                        byte[] buf = new byte[8192];
                        long remaining = size;
                        int lastPct = -1;
                        while (remaining > 0) {
                            int n = in.read(buf, 0, (int) Math.min(buf.length, remaining));
                            if (n == -1) throw new EOFException("Connection lost mid-file");
                            fos.write(buf, 0, n);
                            remaining -= n;

                            int pct = (int) ((size - remaining) * 100 / size);
                            if (pct / 10 != lastPct / 10) {
                                System.out.print("\r[Server] Progress: " + pct + "%");
                                lastPct = pct;
                            }
                        }
                    }
                    double secs = (System.nanoTime() - start) / 1e9;
                    double rate = (size / 1048576.0) / Math.max(secs, 1e-9);

                    System.out.println("\r[Server] Progress: 100%");
                    System.out.println("[Server] Saved to " + dest.getPath() + "\n");
                    out.writeUTF(String.format(Locale.US, "OK received %s in %.2fs (%.2f MB/s)",
                            humanSize(size), secs, rate));
                    out.flush();
                }
            }
        }
    }

    private static String humanSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        return String.format(Locale.US, "%.2f MB", bytes / 1048576.0);
    }
}
