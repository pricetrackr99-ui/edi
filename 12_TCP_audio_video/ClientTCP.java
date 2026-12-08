import java.io.*;
import java.net.*;
import java.util.Locale;
import java.util.Scanner;
import java.util.Set;

/**
 * CLIENT (ClientTCP): sends audio and video files to the server over TCP.
 *
 * Berkeley socket primitives (Java equivalents):
 *   socket() + connect()  ->  new Socket(host, PORT)
 *   send() / recv()       ->  DataOutputStream / DataInputStream
 *   close()               ->  try-with-resources
 *
 * The file type is chosen from the extension:
 *   audio : mp3 wav aac flac ogg m4a
 *   video : mp4 mkv avi mov webm
 *
 * Host is "localhost" and port is 3333. To run against another machine
 * (wired/wireless), pass its IP as the first argument: java ClientTCP 192.168.1.10
 */
public class ClientTCP {
    private static final int PORT = 3333;
    private static final Set<String> AUDIO = Set.of("mp3", "wav", "aac", "flac", "ogg", "m4a");
    private static final Set<String> VIDEO = Set.of("mp4", "mkv", "avi", "mov", "webm");

    public static void main(String[] args) throws IOException {
        String host = (args.length > 0) ? args[0] : "localhost";
        Scanner sc = new Scanner(System.in);

        try (Socket socket = new Socket(host, PORT);
             DataInputStream in = new DataInputStream(socket.getInputStream());
             DataOutputStream out = new DataOutputStream(socket.getOutputStream())) {

            System.out.println("[Client] Connected to " + host + ":" + PORT);
            System.out.println("Audio : mp3 wav aac flac ogg m4a");
            System.out.println("Video : mp4 mkv avi mov webm\n");

            while (true) {
                System.out.print("Enter audio/video file path (or 'quit'): ");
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

                String ext = extension(file.getName());
                String type;
                if (AUDIO.contains(ext))      type = "AUDIO";
                else if (VIDEO.contains(ext)) type = "VIDEO";
                else {
                    System.out.println("[Client] Unsupported file type '." + ext + "'.");
                    continue;
                }

                long size = file.length();
                if (size == 0) {
                    System.out.println("[Client] File is empty.");
                    continue;
                }

                out.writeUTF(type);
                out.writeUTF(file.getName());
                out.writeLong(size);

                System.out.println("[Client] Sending " + type + " file '" + file.getName() + "' ("
                        + humanSize(size) + ") ...");

                try (FileInputStream fis = new FileInputStream(file)) {
                    byte[] buf = new byte[8192];
                    int n;
                    long sent = 0;
                    int lastPct = -1;
                    while ((n = fis.read(buf)) != -1) {
                        out.write(buf, 0, n);
                        sent += n;

                        int pct = (int) (sent * 100 / size);
                        if (pct / 10 != lastPct / 10) {
                            System.out.print("\r[Client] Progress: " + pct + "%");
                            lastPct = pct;
                        }
                    }
                }
                out.flush();

                System.out.println("\r[Client] Progress: 100%");
                System.out.println("[Client] Server says: " + in.readUTF() + "\n");
            }
        } catch (ConnectException e) {
            System.out.println("[Client] Could not connect. Make sure the Server is running first.");
        }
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
