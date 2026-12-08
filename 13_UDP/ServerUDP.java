import java.io.*;
import java.net.*;
import java.nio.ByteBuffer;
import java.util.Locale;

/**
 * SERVER (ServerUDP): receives script, text, audio and video files over UDP.
 *
 * Berkeley socket primitives (Java equivalents):
 *   socket() + bind()   ->  new DatagramSocket(PORT)
 *   recvfrom()          ->  socket.receive(packet)
 *   sendto()            ->  socket.send(packet)
 *   close()             ->  try-with-resources
 *
 * UDP does not guarantee delivery, so a small stop-and-wait scheme is used:
 * every client packet carries a sequence number and is acknowledged.
 *
 * Packet layout (big-endian):
 *   START : [1][seq int][category UTF][name UTF][size long]
 *   DATA  : [2][seq int][up to 1400 bytes of file data]
 *   END   : [3][seq int]
 *   ACK   : [4][seq int]            (server -> client)
 *   BYE   : [5][seq int]
 *
 * Files are saved in received/<category>/ (script, text, audio, video).
 */
public class ServerUDP {
    static final int PORT = 5000;
    static final byte START = 1, DATA = 2, END = 3, ACK = 4, BYE = 5;
    static final int HEADER = 5; // type (1) + seq (4)

    public static void main(String[] args) throws IOException {
        try (DatagramSocket socket = new DatagramSocket(PORT)) {
            socket.setReceiveBufferSize(1 << 20);
            System.out.println("[Server] Listening on UDP port " + PORT + " ...\n");

            byte[] buf = new byte[2048];

            FileOutputStream fos = null;
            String curName = null;
            File curDest = null;
            long curSize = 0, written = 0;
            int expected = 0;
            boolean active = false;
            long startTime = 0;
            int lastPct = -1;
            boolean running = true;

            while (running) {
                DatagramPacket p = new DatagramPacket(buf, buf.length);
                socket.receive(p);
                if (p.getLength() < HEADER) continue;

                ByteBuffer bb = ByteBuffer.wrap(p.getData(), 0, p.getLength());
                byte type = bb.get();
                int seq = bb.getInt();

                switch (type) {
                    case START: {
                        DataInputStream din = new DataInputStream(
                                new ByteArrayInputStream(p.getData(), HEADER, p.getLength() - HEADER));
                        String category = din.readUTF();
                        String name = new File(din.readUTF()).getName(); // strip any path for safety
                        long size = din.readLong();

                        if (active && name.equals(curName)) { // duplicate START (our ACK was lost)
                            sendAck(socket, p, seq);
                            break;
                        }
                        if (active && fos != null) {
                            fos.close();
                            System.out.println("[Server] WARNING: previous transfer was incomplete.");
                        }

                        File dir = new File("received/" + category);
                        dir.mkdirs();
                        curDest = new File(dir, name);
                        fos = new FileOutputStream(curDest);
                        curName = name;
                        curSize = size;
                        written = 0;
                        expected = 1;
                        active = true;
                        lastPct = -1;
                        startTime = System.nanoTime();

                        System.out.println("[Server] Receiving " + category.toUpperCase() + " file '" + name
                                + "' (" + humanSize(size) + ") from "
                                + p.getAddress().getHostAddress() + ":" + p.getPort());
                        sendAck(socket, p, seq);
                        break;
                    }

                    case DATA: {
                        if (!active) break;
                        if (seq == expected) {
                            int n = p.getLength() - HEADER;
                            fos.write(p.getData(), HEADER, n);
                            written += n;
                            expected++;

                            int pct = (int) (written * 100 / curSize);
                            if (pct / 10 != lastPct / 10) {
                                System.out.print("\r[Server] Progress: " + pct + "%");
                                lastPct = pct;
                            }
                            sendAck(socket, p, seq);
                        } else if (seq < expected) { // duplicate DATA, re-ACK
                            sendAck(socket, p, seq);
                        }
                        break;
                    }

                    case END: {
                        if (active && seq == expected) {
                            fos.close();
                            fos = null;
                            active = false;
                            expected++;
                            double secs = (System.nanoTime() - startTime) / 1e9;
                            System.out.println("\r[Server] Progress: 100%");
                            System.out.println("[Server] Saved to " + curDest.getPath() + " (" + humanSize(written)
                                    + (written == curSize ? ", size OK" : ", SIZE MISMATCH: expected " + curSize)
                                    + ") in " + String.format(Locale.US, "%.2f", secs) + "s\n");
                            sendAck(socket, p, seq);
                        } else if (seq < expected) { // duplicate END, re-ACK
                            sendAck(socket, p, seq);
                        }
                        break;
                    }

                    case BYE: {
                        sendAck(socket, p, seq);
                        System.out.println("[Server] Client said BYE. Closing.");
                        running = false;
                        break;
                    }

                    default:
                        System.out.println("[Server] Unknown packet type " + type + " (ignored)");
                }
            }

            if (fos != null) fos.close();
        }
    }

    private static void sendAck(DatagramSocket socket, DatagramPacket from, int seq) throws IOException {
        ByteBuffer bb = ByteBuffer.allocate(HEADER);
        bb.put(ACK).putInt(seq);
        socket.send(new DatagramPacket(bb.array(), HEADER, from.getAddress(), from.getPort()));
    }

    private static String humanSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        return String.format(Locale.US, "%.2f MB", bytes / 1048576.0);
    }
}
