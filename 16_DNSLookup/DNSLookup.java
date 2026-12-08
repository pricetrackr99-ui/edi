
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DNSLookup {
    private static void lookupReverse(String ip) throws Exception {
        Process process = new ProcessBuilder("nslookup", "-type=PTR", ip)
                .redirectErrorStream(true)
                .start();

        String hostName = null;
        Pattern namePattern = Pattern.compile(
                "^\\s*Name:\\s*(\\S+)\\s*$", Pattern.CASE_INSENSITIVE);
        Pattern ptrPattern = Pattern.compile(
                "^\\s*\\S+\\s+(?:name|domain name pointer)\\s*=\\s*(\\S+)\\s*$",
                Pattern.CASE_INSENSITIVE);

        System.out.println("nslookup -type=PTR " + ip);
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);

                Matcher nameMatcher = namePattern.matcher(line);
                Matcher ptrMatcher = ptrPattern.matcher(line);
                if (nameMatcher.matches()) {
                    hostName = nameMatcher.group(1);
                } else if (ptrMatcher.matches()) {
                    hostName = ptrMatcher.group(1);
                }
            }
        }

        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new IllegalStateException("nslookup exited with code " + exitCode);
        }

        if (hostName == null) {
            System.out.println("Host Name: No reverse DNS (PTR) record found.");
            System.out.println("URL: Cannot be determined from this IP address.");
        } else {
            hostName = hostName.replaceFirst("\\.$", "");
            System.out.println("Host Name: " + hostName);
            System.out.println("URL (from reverse DNS): https://" + hostName);
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try {
            System.out.print("Enter URL or IP address: ");
            String input = sc.nextLine().trim();

            String host = input;
            host = host.replaceFirst("(?i)^https?://", "");
            host = host.split("[/?#]", 2)[0];

            if (host.startsWith("[")) {
                int closingBracket = host.indexOf(']');
                if (closingBracket < 0) {
                    throw new IllegalArgumentException("Invalid bracketed IP address.");
                }
                host = host.substring(1, closingBracket);
            } else if (host.indexOf(':') == host.lastIndexOf(':')) {
                host = host.replaceFirst(":\\d+$", "");
            }

            if (host.isEmpty()) {
                throw new IllegalArgumentException("Please enter a valid URL or IP address.");
            }

            boolean isIpAddress = host.matches("\\d{1,3}(\\.\\d{1,3}){3}") ||
                                  host.indexOf(':') >= 0;

            if (isIpAddress) {
                lookupReverse(host);
            } else {
                InetAddress[] addresses = InetAddress.getAllByName(host);
                System.out.println("Host Name: " + host);
                System.out.println("URL: https://" + host);
                System.out.println("IP Address(es):");
                for (InetAddress address : addresses) {
                    System.out.println("  " + address.getHostAddress());
                }
            }

        } catch (Exception e) {
            System.out.println("DNS lookup failed: " +
                               e.getMessage());
        }

        sc.close();
    }
}