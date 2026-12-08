
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class PeerToPeer {

    public static void main(String[] args) {

        if (args.length != 1) {
            System.out.println("Usage: java PeerToPeer <port>");
            return;
        }

        final int PORT = Integer.parseInt(args[0]);
        final int peerPort = (PORT == 3333) ? 3334 : 3333;

        try {
            ServerSocket server = new ServerSocket(PORT);

            System.out.println("P2P File Transfer Started");
            System.out.println("Listening on port: " + PORT);

            // Receiver thread
            Thread receiver = new Thread(() -> {
                try {
                    while (true) {
                        Socket socket = server.accept();

                        DataInputStream in =
                            new DataInputStream(socket.getInputStream());

                        String type = in.readUTF();

                        String fileName = in.readUTF();
                        long fileSize = in.readLong();

                        File folder = new File("received/" + type);
                        folder.mkdirs();

                        File file = new File(folder, fileName);

                        FileOutputStream fos =
                            new FileOutputStream(file);

                        byte[] buffer = new byte[8192];
                        long remaining = fileSize;

                        while (remaining > 0) {
                            int count = in.read(
                                buffer, 0,
                                (int)Math.min(buffer.length, remaining)
                            );

                            if (count == -1) {
                                throw new EOFException(
                                    "Transfer interrupted"
                                );
                            }

                            fos.write(buffer, 0, count);
                            remaining -= count;
                        }

                        fos.close();
                        socket.close();

                        System.out.println(
                            "\nReceived " + type +
                            " file: " + fileName
                        );
                    }
                } catch (Exception e) {
                    System.out.println("Receiver error: " + e);
                }
            });

            receiver.setDaemon(true);
            receiver.start();

            // Sender section
            Scanner sc = new Scanner(System.in);

            while (true) {
                System.out.print(
                    "\nEnter peer IP address (or quit): "
                );

                String ip = sc.nextLine();

                if (ip.equalsIgnoreCase("quit")) {
                    break;
                }

                System.out.print("Enter file path: ");
                String path = sc.nextLine();

                File file = new File(path);

                if (!file.exists() || !file.isFile()) {
                    System.out.println("File not found!");
                    continue;
                }

                String name = file.getName().toLowerCase();
                String type;

                if (name.matches(
                    ".*\\.(mp3|wav|aac|flac|ogg|m4a)$"
                )) {
                    type = "audio";
                } else if (name.matches(
                    ".*\\.(mp4|mkv|avi|mov|webm)$"
                )) {
                    type = "video";
                } else {
                    System.out.println("Unsupported file type!");
                    continue;
                }

                try {
                    Socket socket = new Socket(ip, peerPort);

                    DataOutputStream out =
                        new DataOutputStream(socket.getOutputStream());

                    out.writeUTF(type);
                    out.writeUTF(file.getName());
                    out.writeLong(file.length());

                    FileInputStream fis =
                        new FileInputStream(file);

                    byte[] buffer = new byte[8192];
                    int count;

                    while ((count = fis.read(buffer)) != -1) {
                        out.write(buffer, 0, count);
                    }

                    out.flush();
                    fis.close();
                    socket.close();

                    System.out.println(
                        "File sent successfully to peer!"
                    );

                } catch (Exception e) {
                    System.out.println("Sending failed: " + e);
                }
            }

            server.close();
            sc.close();

        } catch (Exception e) {
            System.out.println("Error: " + e);
        }
    }
}
