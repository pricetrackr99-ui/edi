import java.io.*;
import java.net.*;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicLong;

public class PeerTCP {

    static final int PORT = 3333;
    static final byte REQUEST = 1;
    static final byte RESPONSE = 2;
    static final byte QUIT = 3;

    static DataOutputStream out;
    static AtomicLong requestId = new AtomicLong(1);

    public static void main(String[] args) throws Exception {

        if (args.length < 1) {
            System.out.println("Usage:");
            System.out.println("java PeerTCP listen");
            System.out.println("java PeerTCP connect localhost");
            return;
        }

        Socket socket;

        if (args[0].equalsIgnoreCase("listen")) {
            ServerSocket server = new ServerSocket(PORT);
            System.out.println("Waiting for peer...");
            socket = server.accept();
            server.close();
        } else if (args[0].equalsIgnoreCase("connect")) {
            String host = args.length > 1 ? args[1] : "localhost";
            socket = new Socket(host, PORT);
        } else {
            System.out.println("Use listen or connect mode.");
            return;
        }

        DataInputStream in =
            new DataInputStream(socket.getInputStream());

        out = new DataOutputStream(socket.getOutputStream());

        System.out.println("Connected to peer.");
        System.out.println("Enter expressions or type /quit.");

        // Thread to receive messages from the other peer
        Thread receiver = new Thread(() -> {
            try {
                while (true) {
                    byte type = in.readByte();

                    if (type == REQUEST) {
                        long id = in.readLong();
                        String expression = in.readUTF();

                        String result;
                        try {
                            result = Calculator.evaluate(expression);
                        } catch (Exception e) {
                            result = "Error: " + e.getMessage();
                        }

                        synchronized (out) {
                            out.writeByte(RESPONSE);
                            out.writeLong(id);
                            out.writeUTF(expression);
                            out.writeUTF(result);
                            out.flush();
                        }

                    } else if (type == RESPONSE) {
                        long id = in.readLong();
                        String expression = in.readUTF();
                        String result = in.readUTF();

                        System.out.println(
                            "\nPeer's result for " + expression +
                            " = " + result);
                        System.out.print("Enter expression: ");

                    } else if (type == QUIT) {
                        System.out.println("\nPeer disconnected.");
                        break;
                    }
                }
            } catch (IOException e) {
                System.out.println("\nConnection closed.");
            }
        });

        receiver.setDaemon(true);
        receiver.start();

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.print("Enter expression: ");
            String expression = sc.nextLine();

            if (expression.equalsIgnoreCase("/quit")) {
                synchronized (out) {
                    out.writeByte(QUIT);
                    out.flush();
                }
                socket.close();
                break;
            }

            long id = requestId.getAndIncrement();

            synchronized (out) {
                out.writeByte(REQUEST);
                out.writeLong(id);
                out.writeUTF(expression);
                out.flush();
            }
        }

        sc.close();
    }

    static class Calculator {

        static String evaluate(String expression) {
            Parser parser = new Parser(expression);
            double result = parser.parse();

            if (Double.isNaN(result) || Double.isInfinite(result)) {
                throw new IllegalArgumentException("Invalid mathematical result");
            }

            return Double.toString(result);
        }
    }

    static class Parser {
        String s;
        int pos = 0;

        Parser(String s) {
            this.s = s;
        }

        void skip() {
            while (pos < s.length() &&
                   Character.isWhitespace(s.charAt(pos))) {
                pos++;
            }
        }

        boolean eat(char c) {
            skip();
            if (pos < s.length() && s.charAt(pos) == c) {
                pos++;
                return true;
            }
            return false;
        }

        double parse() {
            double value = expression();
            skip();

            if (pos != s.length()) {
                throw new IllegalArgumentException("Invalid expression");
            }

            return value;
        }

        double expression() {
            double x = term();

            while (true) {
                if (eat('+')) x += term();
                else if (eat('-')) x -= term();
                else return x;
            }
        }

        double term() {
            double x = power();

            while (true) {
                if (eat('*')) x *= power();
                else if (eat('/')) x /= power();
                else if (eat('%')) x %= power();
                else return x;
            }
        }

        double power() {
            double x = unary();
            if (eat('^')) x = Math.pow(x, power());
            return x;
        }

        double unary() {
            if (eat('+')) return unary();
            if (eat('-')) return -unary();
            return primary();
        }

        double primary() {
            skip();

            if (eat('(')) {
                double x = expression();
                if (!eat(')')) {
                    throw new IllegalArgumentException("Missing )");
                }
                return x;
            }

            if (pos < s.length() &&
                Character.isLetter(s.charAt(pos))) {

                int start = pos;
                while (pos < s.length() &&
                       Character.isLetter(s.charAt(pos))) {
                    pos++;
                }

                String name = s.substring(start, pos).toLowerCase();

                if (!eat('(')) {
                    throw new IllegalArgumentException("Expected (");
                }

                double x = expression();

                if (!eat(')')) {
                    throw new IllegalArgumentException("Missing )");
                }

                switch (name) {
                    case "sin": return Math.sin(Math.toRadians(x));
                    case "cos": return Math.cos(Math.toRadians(x));
                    case "tan":
                        if (Math.abs(Math.cos(Math.toRadians(x))) < 1e-12)
                            throw new IllegalArgumentException("Undefined tan");
                        return Math.tan(Math.toRadians(x));
                    case "asin": return Math.toDegrees(Math.asin(x));
                    case "acos": return Math.toDegrees(Math.acos(x));
                    case "atan": return Math.toDegrees(Math.atan(x));
                    case "sqrt": return Math.sqrt(x);
                    case "abs": return Math.abs(x);
                    case "log": return Math.log10(x);
                    case "ln": return Math.log(x);
                    default:
                        throw new IllegalArgumentException("Unknown function");
                }
            }

            int start = pos;
            while (pos < s.length() &&
                   (Character.isDigit(s.charAt(pos)) ||
                    s.charAt(pos) == '.')) {
                pos++;
            }

            if (start == pos) {
                throw new IllegalArgumentException("Number expected");
            }

            return Double.parseDouble(s.substring(start, pos));
        }
    }
}
