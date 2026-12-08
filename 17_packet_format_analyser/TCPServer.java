
import java.net.*;
import java.io.*;

public class TCPServer {
    public static void main(String[] args) throws Exception {
        ServerSocket server = new ServerSocket(5000);
        System.out.println("TCP Server listening on port 5000...");

        Socket client = server.accept();
        System.out.println("Client connected!");

        client.close();
        server.close();
    }
}
