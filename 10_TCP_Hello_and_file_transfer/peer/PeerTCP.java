
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class PeerTCP {

    private static final int PORT = 3333;
    private static DataInputStream in;
    private static DataOutputStream out;
    private static Socket socket;

    public static void main(String[] args) throws Exception {

        if (args.length < 1) {
            System.out.println("Usage:");
            System.out.println("PeerTCP listen");
            System.out.println("PeerTCP connect <IP>");
            return;
        }

        // Establish connection
        if (args[0].equalsIgnoreCase("listen")) {

            ServerSocket server = new ServerSocket(PORT);
            System.out.println("Waiting for another peer...");

            socket = server.accept();
            server.close();

        } else if (args[0].equalsIgnoreCase("connect")) {

            if (args.length < 2) {
                System.out.println("Enter peer IP address.");
                return;
            }

            socket = new Socket(args[1], PORT);

        } else {
            System.out.println("Invalid mode.");
            return;
        }

        in = new DataInputStream(socket.getInputStream());
        out = new DataOutputStream(socket.getOutputStream());

        System.out.println("Connected to peer: "
                + socket.getInetAddress());

        // Receive messages and files in background
        Thread receiver = new Thread(() -> receiveData());
        receiver.setDaemon(true);
        receiver.start();

        // Send hello message
        sendMessage(1, "HELLO from "
                + socket.getLocalAddress().getHostAddress());

        Scanner sc = new Scanner(System.in);

        System.out.println("\nCommands:");
        System.out.println("Type a message to chat");
        System.out.println("/file <path> - Send a file");
        System.out.println("/quit - Exit");

        while (!socket.isClosed()) {

            System.out.print("\nYou: ");
            String input = sc.nextLine();

            if (input.equalsIgnoreCase("/quit")) {
                sendMessage(3, "");
                socket.close();
                break;
            }

            else if (input.startsWith("/file ")) {

                String path = input.substring(6).trim();
                File file = new File(path);

                if (!file.isFile()) {
                    System.out.println("File not found!");
                    continue;
                }

                sendFile(file);
            }

            else {
                sendMessage(1, input);
            }
        }

        sc.close();
    }

    // Send chat message
    private static synchronized void sendMessage(
            int type, String message) throws IOException {

        out.writeByte(type);
        out.writeUTF(message);
        out.flush();
    }

    // Send file
    private static synchronized void sendFile(
            File file) throws IOException {

        out.writeByte(2);
        out.writeUTF(file.getName());
        out.writeLong(file.length());

        try (FileInputStream fis = new FileInputStream(file)) {

            byte[] buffer = new byte[4096];
            int n;

            while ((n = fis.read(buffer)) != -1) {
                out.write(buffer, 0, n);
            }
        }

        out.flush();

        System.out.println("File sent: " + file.getName());
    }

    // Receive messages and files
    private static void receiveData() {

        try {
            while (true) {

                int type = in.readUnsignedByte();

                if (type == 1) {
                    System.out.println("\nPeer: " + in.readUTF());
                }

                else if (type == 2) {

                    String name = new File(in.readUTF()).getName();
                    long size = in.readLong();

                    if (size < 0) {
                        throw new IOException("Invalid file size");
                    }

                    File dir = new File("received");
                    dir.mkdirs();

                    File dest = new File(dir, name);

                    try (FileOutputStream fos =
                                 new FileOutputStream(dest)) {

                        byte[] buffer = new byte[4096];
                        long remaining = size;

                        while (remaining > 0) {

                            int n = in.read(buffer, 0,
                                    (int) Math.min(
                                            buffer.length, remaining));

                            if (n == -1) {
                                throw new EOFException(
                                        "File transfer interrupted");
                            }

                            fos.write(buffer, 0, n);
                            remaining -= n;
                        }
                    }

                    System.out.println("\nFile received: "
                            + dest.getPath());
                }

                else if (type == 3) {
                    System.out.println("\nPeer disconnected.");
                    socket.close();
                    break;
                }

                else {
                    throw new IOException("Unknown message type");
                }
            }

        } catch (IOException e) {
            if (!socket.isClosed()) {
                System.out.println("\nConnection closed: "
                        + e.getMessage());

                try {
                    socket.close();
                } catch (IOException ignored) {
                }
            }
        }
    }
}
