import java.io.*;
import java.net.*;
import java.nio.ByteBuffer;
import java.util.Locale;
import java.util.Scanner;
import java.util.Set;

/**
 * CLIENT (ClientUDP): sends script, text, audio and video files over UDP.
 *
 * Berkeley socket primitives (Java equivalents):
 *   socket()   ->  new DatagramSocket()
 *   sendto()   ->  socket.send(packet)
 *   recvfrom() ->  socket.receive(packet)   (for ACKs, with a timeout)
 *   close()    ->  try-with-resources
 *
 * Stop-and-wait: every packet is retransmitted (up to 10 times, 1s timeout)
 * until the server's ACK for that sequence number arrives.
 *
 * The file category is chosen from the extension:
 *   script : py sh bat js java c cpp ps1
 *   text   : txt md csv log
 *   audio  : mp3 wav aac flac ogg m4a
 *   video  : mp4 mkv avi mov webm
 *
 * Host is "localhost" and port is 5000. To send to another machine
 * (wired/wireless), pass its IP as the first argument: java ClientUDP 192.168.1.10
 * Packet layout is documented in ServerUDP.java.
 */
public class ClientUDP {
    static final int PORT = 5000;
    static final byte START = 1, DATA = 2, END = 3, ACK = 4, BYE = 5;
    static final int HEADER = 5;
    static final int CHUNK = 1400;      // keeps each datagram under the 1500-byte Ethernet MTU
    static final int TIMEOUT_MS = 1000;
    static final int MAX_TRIES = 10;

    static final Set<String> SCRIPT = Set.of("py", "sh", "bat", "js", "java", "c", "cpp", "ps1");
    static final Set<String> TEXT   = Set.of("txt", "md", "csv", "log");
    static final Set<String> AUDIO  = Set.of("mp3", "wav", "aac", "flac", "ogg", "m4a");
    static final Set<String> VIDEO  = Set.of("mp4", "mkv", "avi", "mov", "webm");

    private static long retransmissions = 0;

    public static void main(String[] args) throws IOException {
        String host = (args.length > 0) ? args[0] : "localhost";
        InetAddress addr = InetAddress.getByName(host);
        Scanner sc = new Scanner(System.in);

        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(TIMEOUT_MS);

            System.out.println("[Client] Sending to " + host + ":" + PORT + " over UDP");
            System.out.println("Script : py sh bat js java c cpp ps1");
            System.out.println("Text   : txt md csv log");
            System.out.println("Audio  : mp3 wav aac flac ogg m4a");
            System.out.println("Video  : mp4 mkv avi mov webm\n");

            while (true) {
                System.out.print("Enter file path (or 'quit'): ");
                String path = sc.nextLine().trim();

                if (path.equalsIgnoreCase("quit")) {
                    try {
                        sendReliable(socket, addr, packet(BYE, 0, null, 0), 0);
                        System.out.println("[Client] Server acknowledged BYE.");
                    } catch (IOException e) {
                        System.out.println("[Client] No ACK for BYE (server may already be closed).");
                    }
                    break;
                }

                File file = new File(path);
                if (!file.isFile()) {
                    System.out.println("[Client] File not found: " + path);
                    continue;
                }

                String category = category(extension(file.getName()));
                if (category == null) {
                    System.out.println("[Client] Unsupported file type '." + extension(file.getName()) + "'.");
                    continue;
                }

                long size = file.length();
                if (size == 0) {
                    System.out.println("[Client] File is empty.");
                    continue;
                }

                try {
                    sendFile(socket, addr, file, category, size);
                } catch (IOException e) {
                    System.out.println("\n[Client] Transfer failed: " + e.getMessage() + "\n");
                }
            }
        }
    }

    private static void sendFile(DatagramSocket socket, InetAddress addr, File file,
                                 String category, long size) throws IOException {
        System.out.println("[Client] Sending " + category.toUpperCase() + " file '" + file.getName()
                + "' (" + humanSize(size) + ") ...");
        retransmissions = 0;
        long startTime = System.nanoTime();

        // START: category, name, size
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(bos);
        dos.writeUTF(category);
        dos.writeUTF(file.getName());
        dos.writeLong(size);
        byte[] meta = bos.toByteArray();
        sendReliable(socket, addr, packet(START, 0, meta, meta.length), 0);

        // DATA: numbered 1, 2, 3, ...
        int seq = 1;
        long sent = 0;
        int lastPct = -1;
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] buf = new byte[CHUNK];
            int n;
            while ((n = fis.readNBytes(buf, 0, CHUNK)) > 0) {
                sendReliable(socket, addr, packet(DATA, seq, buf, n), seq);
                seq++;
                sent += n;

                int pct = (int) (sent * 100 / size);
                if (pct / 10 != lastPct / 10) {
                    System.out.print("\r[Client] Progress: " + pct + "%");
                    lastPct = pct;
                }
            }
        }

        // END
        sendReliable(socket, addr, packet(END, seq, null, 0), seq);

        double secs = (System.nanoTime() - startTime) / 1e9;
        double rate = (size / 1048576.0) / Math.max(secs, 1e-9);
        System.out.println("\r[Client] Progress: 100%");
        System.out.println(String.format(Locale.US,
                "[Client] Sent %s in %.2fs (%.2f MB/s), %d data packets, %d retransmissions\n",
                humanSize(size), secs, rate, seq - 1, retransmissions));
    }

    /** Sends a packet and waits for the ACK with the same sequence number (stop-and-wait). */
    private static void sendReliable(DatagramSocket socket, InetAddress addr,
                                     byte[] data, int seq) throws IOException {
        DatagramPacket out = new DatagramPacket(data, data.length, addr, PORT);
        byte[] ackBuf = new byte[HEADER];

        for (int attempt = 1; attempt <= MAX_TRIES; attempt++) {
            socket.send(out);
            if (attempt > 1) retransmissions++;

            try {
                while (true) {
                    DatagramPacket in = new DatagramPacket(ackBuf, ackBuf.length);
                    socket.receive(in);
                    if (in.getLength() == HEADER) {
                        ByteBuffer bb = ByteBuffer.wrap(in.getData(), 0, HEADER);
                        if (bb.get() == ACK && bb.getInt() == seq) return;
                    }
                    // stale or duplicate ACK: keep waiting for the right one
                }
            } catch (SocketTimeoutException e) {
                // no ACK in time: retransmit
            }
        }
        throw new IOException("No ACK from server after " + MAX_TRIES + " tries (is the server running?)");
    }

    private static byte[] packet(byte type, int seq, byte[] payload, int len) {
        ByteBuffer bb = ByteBuffer.allocate(HEADER + (payload == null ? 0 : len));
        bb.put(type).putInt(seq);
        if (payload != null) bb.put(payload, 0, len);
        return bb.array();
    }

    private static String category(String ext) {
        if (SCRIPT.contains(ext)) return "script";
        if (TEXT.contains(ext))   return "text";
        if (AUDIO.contains(ext))  return "audio";
        if (VIDEO.contains(ext))  return "video";
        return null;
    }

    private static String extension(String name) {
        int dot = name.lastIndexOf('.');
        return (dot < 0) ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private static String humanSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        return String.format(Locale.US, "%.2f MB", bytes / 1048576.0);
    }
}
