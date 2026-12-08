import java.io.*;
import java.net.*;
import java.util.Locale;

/**
 * SERVER (ServerTCP): Calculator for arithmetic and trigonometry.
 *
 * Berkeley socket primitives (Java equivalents):
 *   socket() + bind() + listen()  ->  new ServerSocket(PORT)
 *   accept()                      ->  serverSocket.accept()
 *   recv() / send()               ->  DataInputStream / DataOutputStream
 *   close()                       ->  try-with-resources
 *
 * Protocol (one request, one reply):
 *   Client -> expression text (writeUTF), or "quit"
 *   Server -> "= <result>"  or  "Error: <reason>"  (or "Goodbye" for quit)
 *
 * Arithmetic   : + - * / % ^ and parentheses
 * Trigonometry : sin cos tan asin acos atan (angles in DEGREES)
 * Also         : sqrt abs log (base 10) ln (natural)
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
                        + socket.getInetAddress().getHostAddress() + ":" + socket.getPort() + "\n");

                while (true) {
                    String expr;
                    try {
                        expr = in.readUTF();
                    } catch (EOFException e) {
                        System.out.println("[Server] Client disconnected.");
                        break;
                    }

                    if (expr.trim().equalsIgnoreCase("quit")) {
                        out.writeUTF("Goodbye");
                        out.flush();
                        System.out.println("[Server] Client said quit. Closing.");
                        break;
                    }

                    String kind = isTrig(expr) ? "Trigonometry" : "Arithmetic";
                    String reply;
                    try {
                        reply = "= " + format(new Parser(expr).parse());
                    } catch (RuntimeException ex) {
                        reply = "Error: " + ex.getMessage();
                    }

                    System.out.println("[Server] " + kind + " request: " + expr + "  ->  " + reply);
                    out.writeUTF(reply);
                    out.flush();
                }
            }
        }
    }

    private static boolean isTrig(String expr) {
        String t = expr.toLowerCase();
        return t.contains("sin") || t.contains("cos") || t.contains("tan");
    }

    private static String format(double v) {
        if (Double.isNaN(v) || Double.isInfinite(v)) throw new RuntimeException("Result is undefined");
        String t = String.format(Locale.US, "%.10f", v);
        t = t.replaceAll("0+$", "").replaceAll("\\.$", "");
        return t.equals("-0") ? "0" : t;
    }

    /** Recursive-descent expression parser. */
    static class Parser {
        private final String s;
        private int pos = 0;

        Parser(String s) { this.s = s; }

        double parse() {
            double v = expr();
            skip();
            if (pos < s.length()) throw new RuntimeException("Unexpected '" + s.charAt(pos) + "'");
            return v;
        }

        private void skip() {
            while (pos < s.length() && s.charAt(pos) == ' ') pos++;
        }

        private boolean eat(char c) {
            skip();
            if (pos < s.length() && s.charAt(pos) == c) { pos++; return true; }
            return false;
        }

        private double expr() {
            double x = term();
            while (true) {
                if (eat('+')) x += term();
                else if (eat('-')) x -= term();
                else return x;
            }
        }

        private double term() {
            double x = factor();
            while (true) {
                if (eat('*')) {
                    x *= factor();
                } else if (eat('/')) {
                    double d = factor();
                    if (d == 0) throw new RuntimeException("Division by zero");
                    x /= d;
                } else if (eat('%')) {
                    double d = factor();
                    if (d == 0) throw new RuntimeException("Division by zero");
                    x %= d;
                } else return x;
            }
        }

        private double factor() {
            if (eat('+')) return factor();
            if (eat('-')) return -factor();
            double x = atom();
            if (eat('^')) x = Math.pow(x, factor());
            return x;
        }

        private double atom() {
            skip();
            if (pos >= s.length()) throw new RuntimeException("Unexpected end of expression");
            char c = s.charAt(pos);

            if (c == '(') {
                pos++;
                double x = expr();
                if (!eat(')')) throw new RuntimeException("Missing ')'");
                return x;
            }

            if (Character.isDigit(c) || c == '.') {
                int start = pos;
                while (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) pos++;
                String num = s.substring(start, pos);
                try {
                    return Double.parseDouble(num);
                } catch (NumberFormatException e) {
                    throw new RuntimeException("Bad number '" + num + "'");
                }
            }

            if (Character.isLetter(c)) {
                int start = pos;
                while (pos < s.length() && Character.isLetter(s.charAt(pos))) pos++;
                String f = s.substring(start, pos).toLowerCase();
                if (!eat('(')) throw new RuntimeException("Expected '(' after " + f);
                double x = expr();
                if (!eat(')')) throw new RuntimeException("Missing ')'");
                return apply(f, x);
            }

            throw new RuntimeException("Unexpected '" + c + "'");
        }

        private double apply(String f, double x) {
            switch (f) {
                case "sin":  return Math.sin(Math.toRadians(x));
                case "cos":  return Math.cos(Math.toRadians(x));
                case "tan":
                    if (Math.abs(Math.cos(Math.toRadians(x))) < 1e-12)
                        throw new RuntimeException("tan is undefined at " + x + " degrees");
                    return Math.tan(Math.toRadians(x));
                case "asin": return Math.toDegrees(Math.asin(x));
                case "acos": return Math.toDegrees(Math.acos(x));
                case "atan": return Math.toDegrees(Math.atan(x));
                case "sqrt": return Math.sqrt(x);
                case "abs":  return Math.abs(x);
                case "log":  return Math.log10(x);
                case "ln":   return Math.log(x);
                default: throw new RuntimeException("Unknown function: " + f);
            }
        }
    }
}
