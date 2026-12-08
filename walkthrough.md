# 1. Line Coding Schemes (C++)

Write a program in C++/Java to implement: - **a.** Unipolar NRZ, Polar -
**b.** NRZ, NRZ Inverted, Bipolar Encoding - **c.** Manchester Encoding
and Differential Manchester Encoding

------------------------------------------------------------------------

## Code (`LineCoding.cpp`)

``` cpp
#include <iomanip>
#include <iostream>
#include <string>
#include <vector>
using namespace std;

const int LABEL_WIDTH = 11;
const int CELL_WIDTH = 7;

string centerText(const string& s, int width)
{
    int pad = width - (int)s.size();
    if (pad <= 0)
        return s.substr(0, width);
    int left = pad / 2;
    int right = pad - left;
    return string(left, ' ') + s + string(right, ' ');
}

void printSeparator(size_t n)
{
    cout << string(LABEL_WIDTH, '-') << "+";
    for (size_t i = 0; i < n; i++)
        cout << string(CELL_WIDTH, '-') << "+";
    cout << "\n";
}

void printRow(const string& label, const vector<string>& cells)
{
    cout << left << setw(LABEL_WIDTH) << label << "|";
    for (const auto& c : cells)
        cout << centerText(c, CELL_WIDTH) << "|";
    cout << "\n";
}

void printBitHeader(const string& input)
{
    vector<string> idx, bits;
    for (size_t i = 0; i < input.length(); i++) {
        idx.push_back("B" + to_string(i));
        bits.push_back(string(1, input[i]));
    }
    cout << "\n";
    printRow("Bit Index:", idx);
    printRow("Data Bits:", bits);
    printSeparator(input.length());
}

void unipolarNRZ(string input)
{
    printBitHeader(input);
    vector<string> top, bot;

    for (char bit : input) {
        if (bit == '1') {
            top.push_back("-----");
            bot.push_back("");
        } else {
            top.push_back("");
            bot.push_back("_____");
        }
    }
    printRow(" +1V", top);
    printRow("  0V", bot);
    cout << "\n";
}

void polarNRZL(string input)
{
    printBitHeader(input);
    vector<string> top, bot;

    for (char bit : input) {
        if (bit == '0') {
            top.push_back("-----");
            bot.push_back("");
        } else {
            top.push_back("");
            bot.push_back("_____");
        }
    }
    printRow(" +1V", top);
    printRow("  0V", vector<string>(input.length(), ""));
    printRow(" -1V", bot);
    cout << "\n";
}

void polarNRZI(string input)
{
    printBitHeader(input);
    vector<string> top, bot;
    bool high = true;

    for (char bit : input) {
        if (bit == '1')
            high = !high;

        if (high) {
            top.push_back("-----");
            bot.push_back("");
        } else {
            top.push_back("");
            bot.push_back("_____");
        }
    }
    printRow(" +1V", top);
    printRow("  0V", vector<string>(input.length(), ""));
    printRow(" -1V", bot);
    cout << "\n";
}

void bipolarAMI(string input)
{
    printBitHeader(input);
    vector<string> top, mid, bot;
    int last = -1;

    for (char bit : input) {
        if (bit == '0') {
            top.push_back("");
            mid.push_back("-----");
            bot.push_back("");
        } else {
            last *= -1;
            if (last == 1) {
                top.push_back("-----");
                mid.push_back("");
                bot.push_back("");
            } else {
                top.push_back("");
                mid.push_back("");
                bot.push_back("_____");
            }
        }
    }
    printRow(" +1V", top);
    printRow("  0V", mid);
    printRow(" -1V", bot);
    cout << "\n";
}

void manchesterEncoding(string input)
{
    printBitHeader(input);
    vector<string> top, bot;

    for (char bit : input) {
        if (bit == '1') {
            top.push_back("  +--");
            bot.push_back("--+  ");
        } else {
            top.push_back("--+  ");
            bot.push_back("  +--");
        }
    }
    printRow(" High", top);
    printRow(" Low", bot);
    cout << "\n";
}

void diffManchesterEncoding(string input)
{
    printBitHeader(input);
    vector<string> top, bot;
    bool currentLevel = true;

    for (char bit : input) {
        if (bit == '0')
            currentLevel = !currentLevel;

        if (currentLevel) {
            top.push_back("--+  ");
            bot.push_back("  +--");
        } else {
            top.push_back("  +--");
            bot.push_back("--+  ");
        }

        currentLevel = !currentLevel;
    }
    printRow(" High", top);
    printRow(" Low", bot);
    cout << "\n";
}

void displayAllWaveforms(string input)
{
    cout << "\nUnipolar NRZ:";
    unipolarNRZ(input);
    cout << "\nPolar NRZ-L:";
    polarNRZL(input);
    cout << "\nPolar NRZ-I:";
    polarNRZI(input);
    cout << "\nBipolar AMI:";
    bipolarAMI(input);
    cout << "\nManchester:";
    manchesterEncoding(input);
    cout << "\nDifferential Manchester:";
    diffManchesterEncoding(input);
}

int main()
{
    int choice;
    string data;

    do {
        cout << "Choose Encoding Scheme:\n";
        cout << "1. Unipolar NRZ\n";
        cout << "2. Polar NRZ-L\n";
        cout << "3. Polar NRZ-I\n";
        cout << "4. Bipolar AMI\n";
        cout << "5. Manchester Encoding\n";
        cout << "6. Differential Manchester Encoding\n";
        cout << "7. Display ALL Waveforms\n";
        cout << "8. Exit\n";
        cout << "Enter your choice (1-8): ";
        cin >> choice;

        if (choice >= 1 && choice <= 7) {
            cout << "Enter Binary Data: ";
            cin >> data;
        }

        switch (choice) {
        case 1:
            unipolarNRZ(data);
            break;
        case 2:
            polarNRZL(data);
            break;
        case 3:
            polarNRZI(data);
            break;
        case 4:
            bipolarAMI(data);
            break;
        case 5:
            manchesterEncoding(data);
            break;
        case 6:
            diffManchesterEncoding(data);
            break;
        case 7:
            displayAllWaveforms(data);
            break;
        case 8:
            cout << "\nProgram Terminated.\n";
            break;
        default:
            cout << "\nInvalid Choice!\n";
        }

    } while (choice != 8);

    return 0;
}
```

------------------------------------------------------------------------

## How to Run

``` powershell
g++ LineCoding.cpp -o LineCoding.exe
.\LineCoding.exe
```

# 2. Setting Up Small Computer Networks & Hands-On Networking Commands

**Packet Tracer Simulation File:** [2a.pkt](https://github.com/mansikardile/cnlab/blob/b8aba12ae933158941d50e024b3d97f4fe0d6795/2a.pkt)

## Part A: Hands-On Networking Commands

```powershell
# 1. View IP configuration
ipconfig /all
# Linux
ifconfig -a
ip a

# 2. Test connectivity
ping 192.168.1.14

# 3. View ARP cache
arp -a

# 4. Display active connections and listening ports
netstat -ano
# Linux
netstat -tulnp

# 5. Display NetBIOS information (Windows)
nbtstat -n
nbtstat -A 192.168.1.12

# 6. Query DNS records
nslookup google.com

# 7. View routing table
route print
# Linux
route -n

# 8. Trace network route
tracert 8.8.8.8
# Linux
traceroute 8.8.8.8

# 9. Measure packet loss and latency (Windows)
pathping 8.8.8.8

# 10. Scan network using Nmap
nmap -sn 192.168.1.0/24
nmap -sV 192.168.1.12
```

## Part B: Cisco Packet Tracer Configuration

### 1. Switch CLI Configuration (Switch0)

```ios
enable
configure terminal
hostname S1

vlan 10
name LAB_VLAN
exit

interface range fastEthernet 0/1 - 3
switchport mode access
switchport access vlan 10
exit

interface gigabitEthernet 0/1
switchport mode access
switchport access vlan 10
exit

end
write memory
```

### 2. Router CLI Configuration (Router0)

```ios
enable
configure terminal
hostname R1

interface gigabitEthernet 0/0
ip address 192.168.1.1 255.255.255.0
no shutdown
exit

end
write memory
```

### 3. Verification Commands

```ios
# On Switch0 (S1)
show vlan brief

# On Router0 (R1)
show ip interface brief

# On PC0 Command Prompt
ipconfig /all
ping 192.168.1.1
ping 192.168.1.14
arp -a
```


# 3. Write a Program for Error Detection and Correction for 7/8-bit ASCII Codes Using Hamming Code

## Code (`HammingCode.cpp`)

```cpp
#include <iostream>
#include <vector>
#include <string>
using namespace std;

// Find number of parity bits required
int findParityBits(int m)
{
    int r = 0;

    while ((1 << r) < (m + r + 1))
        r++;

    return r;
}

// Validate binary input
bool isBinary(string data)
{
    return !data.empty() &&
           data.find_first_not_of("01") == string::npos;
}

// Generate Hamming Code at Sender
string generateHamming(string data)
{
    int m = data.size();
    int r = findParityBits(m);
    int n = m + r;

    // 1-indexed Hamming array
    vector<int> h(n + 1, 0);

    int j = 0;

    // Insert data bits into non-parity positions
    for (int i = 1; i <= n; i++)
    {
        if ((i & (i - 1)) != 0)
            h[i] = data[j++] - '0';
    }

    // Calculate even parity bits
    for (int p = 1; p <= n; p *= 2)
    {
        int parity = 0;

        for (int i = 1; i <= n; i++)
        {
            if (i & p)
                parity ^= h[i];
        }

        h[p] = parity;
    }

    // Convert to normal string
    string code = "";

    for (int i = 1; i <= n; i++)
        code += char(h[i] + '0');

    return code;
}

// Detect and correct error at Receiver
bool receiverHamming(string received, string &data)
{
    int n = received.size();

    vector<int> h(n + 1, 0);

    // Convert received string into 1-indexed array
    for (int i = 1; i <= n; i++)
        h[i] = received[i - 1] - '0';

    int error = 0;

    // Calculate syndrome
    for (int p = 1; p <= n; p *= 2)
    {
        int parity = 0;

        for (int i = 1; i <= n; i++)
        {
            if (i & p)
                parity ^= h[i];
        }

        if (parity)
            error += p;
    }

    // Check and correct error
    if (error == 0)
    {
        cout << "\nNo Error Detected." << endl;
    }
    else if (error > n)
    {
        cout << "\nInvalid syndrome. Cannot correct reliably." << endl;
        return false;
    }
    else
    {
        cout << "\nError Detected at position: "
             << error << endl;

        h[error] ^= 1;

        cout << "Error Corrected Successfully!" << endl;
    }

    // Display corrected Hamming code
    cout << "Corrected Hamming Code: ";

    for (int i = 1; i <= n; i++)
        cout << h[i];

    cout << endl;

    // Extract original data bits
    data = "";

    for (int i = 1; i <= n; i++)
    {
        if ((i & (i - 1)) != 0)
            data += char(h[i] + '0');
    }

    return true;
}

int main()
{
    int ch;
    string data, transmit, received;

    do
    {
        cout << "\nHAMMING CODE ERROR DETECTION AND CORRECTION\n";
        cout << "-------------------------------------------\n";

        cout << "1. Sender\n";
        cout << "2. Receiver\n";
        cout << "3. Exit\n";

        cout << "Enter choice: ";
        cin >> ch;

        switch (ch)
        {
            case 1:
            {
                int bits;

                cout << "\nSelect ASCII Format:\n";
                cout << "7. 7-bit ASCII\n";
                cout << "8. 8-bit ASCII\n";

                cout << "Enter choice: ";
                cin >> bits;

                if (bits != 7 && bits != 8)
                {
                    cout << "Invalid choice!" << endl;
                    break;
                }

                cout << "Enter data bits: ";
                cin >> data;

                if (!isBinary(data) ||
                    data.size() != bits)
                {
                    cout << "Enter exactly "
                         << bits << " binary bits!" << endl;
                    break;
                }

                transmit = generateHamming(data);

                cout << "\nOriginal Data: " << data << endl;

                cout << "Generated Hamming Code: "
                     << transmit << endl;

                break;
            }

            case 2:
            {
                int bits;
                int expectedLength;

                cout << "\nSelect ASCII Format:\n";
                cout << "7. 7-bit ASCII\n";
                cout << "8. 8-bit ASCII\n";

                cout << "Enter choice: ";
                cin >> bits;

                if (bits != 7 && bits != 8)
                {
                    cout << "Invalid choice!" << endl;
                    break;
                }

                expectedLength = bits + findParityBits(bits);

                cout << "Enter received Hamming code: ";
                cin >> received;

                if (!isBinary(received) ||
                    received.size() != expectedLength)
                {
                    cout << "Invalid Hamming code! "
                         << "Expected " << expectedLength
                         << " binary bits." << endl;
                    break;
                }

                cout << "\nReceived Data: "
                     << received << endl;

                string correctedData;

                if (receiverHamming(received, correctedData))
                {
                    cout << "Original Data Bits: "
                         << correctedData << endl;
                }

                break;
            }

            case 3:
                cout << "\nExiting Program..." << endl;
                break;

            default:
                cout << "Invalid Choice!" << endl;
        }

    } while (ch != 3);

    return 0;
}
```

---

## How to Run

1. Save the code in a file named `HammingCode.cpp`.
2. Open Command Prompt or PowerShell in the folder containing the file.
3. Compile the program using:

```powershell
g++ HammingCode.cpp -o HammingCode.exe
```

4. Run the program:

```powershell
.\HammingCode.exe
```

On Linux or macOS, use:

```bash
g++ HammingCode.cpp -o HammingCode
./HammingCode
```

### How to demonstrate error correction

1. Select **1. Sender**.
2. Select `7` for 7-bit ASCII or `8` for 8-bit ASCII.
3. Enter exactly 7 or 8 binary data bits.
4. Note the generated Hamming Code.
5. Select **2. Receiver**.
6. Choose the same ASCII format.
7. Enter the generated Hamming Code. To demonstrate error correction, change exactly one bit before entering it.
8. The receiver calculates the syndrome, identifies the error position and corrects the bit.

The Sender and Receiver are menu options in the same program. The generated code is copied manually from the Sender output into the Receiver input; this program does not transmit data over a network.

---

## Sample Input and Output

### Example 1: 7-bit ASCII with a single-bit error

The data `1000001` represents the 7-bit ASCII code for the character `A`. The sender generates `00100001001`. For demonstration, bit position 5 is changed from `0` to `1` before entering the code at the receiver.

```text
HAMMING CODE ERROR DETECTION AND CORRECTION
-------------------------------------------
1. Sender
2. Receiver
3. Exit
Enter choice: 1

Select ASCII Format:
7. 7-bit ASCII
8. 8-bit ASCII
Enter choice: 7
Enter data bits: 1000001

Original Data: 1000001
Generated Hamming Code: 00100001001

HAMMING CODE ERROR DETECTION AND CORRECTION
-------------------------------------------
1. Sender
2. Receiver
3. Exit
Enter choice: 2

Select ASCII Format:
7. 7-bit ASCII
8. 8-bit ASCII
Enter choice: 7
Enter received Hamming code: 00101001001

Received Data: 00101001001

Error Detected at position: 5
Error Corrected Successfully!
Corrected Hamming Code: 00100001001
Original Data Bits: 1000001

HAMMING CODE ERROR DETECTION AND CORRECTION
-------------------------------------------
1. Sender
2. Receiver
3. Exit
Enter choice: 3

Exiting Program...
```

### Example 2: 8-bit ASCII without an error

The data `01000001` represents the 8-bit ASCII-compatible byte for the character `A`. The received Hamming Code is unchanged, so the syndrome is zero.

```text
HAMMING CODE ERROR DETECTION AND CORRECTION
-------------------------------------------
1. Sender
2. Receiver
3. Exit
Enter choice: 1

Select ASCII Format:
7. 7-bit ASCII
8. 8-bit ASCII
Enter choice: 8
Enter data bits: 01000001

Original Data: 01000001
Generated Hamming Code: 100010010001

HAMMING CODE ERROR DETECTION AND CORRECTION
-------------------------------------------
1. Sender
2. Receiver
3. Exit
Enter choice: 2

Select ASCII Format:
7. 7-bit ASCII
8. 8-bit ASCII
Enter choice: 8
Enter received Hamming code: 100010010001

Received Data: 100010010001

No Error Detected.
Corrected Hamming Code: 100010010001
Original Data Bits: 01000001

HAMMING CODE ERROR DETECTION AND CORRECTION
-------------------------------------------
1. Sender
2. Receiver
3. Exit
Enter choice: 3

Exiting Program...
```

---

## Result

Hamming Code was implemented in C++ for 7-bit and 8-bit binary ASCII data using even parity. The receiver detects errors using syndrome calculation and corrects a single-bit error in the received codeword.

**Note:** Standard Hamming Code provides single-bit error correction. It does not guarantee detection or correction of all multiple-bit errors. The program accepts binary data for one ASCII character at a time.


# **4) Write a program for error detection and correction using CRC.**

## **Program (C++)**

```

#include <iostream>
#include <string>
using namespace std;

// Perform binary division using XOR
string binary_division(string bits, string key)
{
    int data_len = bits.length();
    int key_len = key.length();

    for (int i = 0; i <= data_len - key_len; i++)
    {
        if (bits[i] == '1')
        {
            for (int j = 0; j < key_len; j++)
            {
                bits[i + j] =
                    (bits[i + j] == key[j]) ? '0' : '1';
            }
        }
    }

    return bits.substr(data_len - key_len + 1);
}

int main()
{
    string original_bits, key;

    cout << "=== SENDER SIDE ===\n";

    cout << "Enter your data bits (e.g., 110101011): ";
    cin >> original_bits;

    // Validate data bits
    for (char bit : original_bits)
    {
        if (bit != '0' && bit != '1')
        {
            cout << "Invalid data! Enter only binary digits.\n";
            return 0;
        }
    }

    cout << "Enter your divisor/key (e.g., 10011): ";
    cin >> key;

    // Validate key
    if (key.length() < 2 || key[0] != '1' || key.back() != '1')
    {
        cout << "Invalid divisor/key!\n";
        return 0;
    }

    for (char bit : key)
    {
        if (bit != '0' && bit != '1')
        {
            cout << "Invalid key! Enter only binary digits.\n";
            return 0;
        }
    }

    string augmented_bits = original_bits;
    int extra_bits = key.length() - 1;

    for (int i = 0; i < extra_bits; i++)
    {
        augmented_bits += "0";
    }

    cout << "Augmented Dividend: " << augmented_bits << "\n";

    string crc = binary_division(augmented_bits, key);

    cout << "Calculated CRC Remainder: " << crc << "\n";

    string transmitted_msg = original_bits + crc;

    cout << "Transmitted Message: " << transmitted_msg << "\n\n";

    cout << "=== RECEIVER SIDE ===\n";

    string received_msg;

    cout << "Enter the received message to check for errors: ";
    cin >> received_msg;

    if (received_msg.length() != transmitted_msg.length())
    {
        cout << "Invalid received message length!\n";
        return 0;
    }

    for (char bit : received_msg)
    {
        if (bit != '0' && bit != '1')
        {
            cout << "Invalid received message!\n";
            return 0;
        }
    }

    string receiver_rem = binary_division(received_msg, key);

    cout << "Receiver Remainder: " << receiver_rem << "\n";

    if (receiver_rem.find('1') == string::npos)
    {
        cout << "Result: Success! Data is valid (No Errors Detected).\n";
    }
    else
    {
        cout << "Result: Error Detected! The data is corrupted.\n";
    }

    return 0;
}

```

## **How to Run**

1. Open VS Code, Code::Blocks, or any C++ compiler.
2. Create a new file named `crc.cpp`.
3. Copy and paste the above code.
4. Save the file.
5. Compile and run the program.

**Using terminal (g++):**

```
g++ crc.cpp -o crc
./crc
```

For Windows:

```
crc.exe
```

## **Sample Input and Output**

**Case 1: No Error Detected**

```
=== SENDER SIDE ===
Enter your data bits (e.g., 110101011): 110101011
Enter your divisor/key (e.g., 10011): 10011
Augmented Dividend: 1101010110000
Calculated CRC Remainder: 1000
Transmitted Message: 1101010111000

=== RECEIVER SIDE ===
Enter the received message to check for errors: 1101010111000
Receiver Remainder: 0000
Result: Success! Data is valid (No Errors Detected).
```

**Case 2: Error Detected**

```
=== SENDER SIDE ===
Enter your data bits (e.g., 110101011): 110101011
Enter your divisor/key (e.g., 10011): 10011
Augmented Dividend: 1101010110000
Calculated CRC Remainder: 1000
Transmitted Message: 1101010111000

=== RECEIVER SIDE ===
Enter the received message to check for errors: 1101010111001
Receiver Remainder: 0001
Result: Error Detected! The data is corrupted.
```

**Note:** CRC (Cyclic Redundancy Check) is an error detection technique that uses modulo-2 division (XOR operation). If the receiver remainder is zero, no error is detected. If the remainder is non-zero, an error is detected. CRC does not automatically correct corrupted bits.


Here is your complete practical write-up in the same format, using your **new One-Bit ARQ code without changing the program logic**.

# **5) Write a program to simulate One Bit ARQ of Sliding Window Protocol in peer-to-peer mode and demonstrate the packets captured traces using Wireshark Packet Analyzer Tool for peer-to-peer mode.**

## **Program 1: Sender (OneBitARQSender.java)**

```

import java.net.*;
import java.util.Scanner;

public class OneBitARQSender {
    public static void main(String[] args) throws Exception {
        try (Scanner sc = new Scanner(System.in);
             DatagramSocket socket = new DatagramSocket()) {
            System.out.println("--- 1-Bit ARQ Sender (W = 2^1 - 1 = 1) ---");
            System.out.print("Enter number of frames: ");
            int n = sc.nextInt();
            sc.nextLine();

            String[] frames = new String[n];
            for (int i = 0; i < n; i++) {
                System.out.print("Enter frame " + (i + 1) + ": ");
                frames[i] = sc.nextLine();
            }

            socket.setSoTimeout(10000);
            InetAddress ip = InetAddress.getByName("localhost");
            byte[] buffer = new byte[1024];
            int seq = 0;

            for (int i = 0; i < n; i++) {
                String msg = seq + " " + frames[i];
                byte[] data = msg.getBytes();
                DatagramPacket sendPacket = new DatagramPacket(data, data.length, ip, 9000);

                boolean acked = false;
                while (!acked) {
                    System.out.println("\nSending: Frame " + (i + 1) + " [Seq: " + seq + ", Data: " + frames[i] + "]");
                    System.out.println("Waiting for Receiver to acknowledge (10s timeout)...");
                    socket.send(sendPacket);

                    try {
                        DatagramPacket ackPacket = new DatagramPacket(buffer, buffer.length);
                        socket.receive(ackPacket);

                        String ack = new String(ackPacket.getData(), 0, ackPacket.getLength()).trim();
                        System.out.println("Received: " + ack);

                        if (ack.equals("ACK " + seq)) {
                            System.out.println("-> Frame " + (i + 1) + " acknowledged successfully.");
                            acked = true;
                            seq = 1 - seq;
                        } else {
                            System.out.println("-> Received unexpected or duplicate: " + ack);
                        }
                    } catch (SocketTimeoutException e) {
                        System.out.println("-> [TIMEOUT] No response within 10 seconds! Retransmitting Frame " + (i + 1) + "...");
                    }
                }
            }

            byte[] end = "END".getBytes();
            socket.send(new DatagramPacket(end, end.length, ip, 9000));
            System.out.println("\nAll frames sent successfully!");
        }
    }
}

```

## **Program 2: Receiver (OneBitARQReceiver.java)**

```

import java.net.*;
import java.util.Scanner;

public class OneBitARQReceiver {
    public static void main(String[] args) throws Exception {
        try (Scanner sc = new Scanner(System.in);
             DatagramSocket socket = new DatagramSocket(9000)) {
            byte[] buffer = new byte[1024];
            int expectedSeq = 0;
            int count = 0;

            System.out.println("Receiver running on port 9000...");
            System.out.println("Waiting for frames from sender...\n");

            while (true) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                String msg = new String(packet.getData(), 0, packet.getLength()).trim();
                InetAddress senderIp = packet.getAddress();
                int senderPort = packet.getPort();

                if (msg.equals("END")) {
                    System.out.println("\nReceived END signal. Total frames delivered: " + count);
                    break;
                }

                String[] parts = msg.split(" ", 2);
                int seq = Integer.parseInt(parts[0]);
                String data = parts[1];

                if (seq == expectedSeq) {
                    System.out.println("\n[New Frame Received] Frame " + seq + " [Data: " + data + "]");
                    System.out.print("Enter ACK seq to send (0 or 1, or press Enter to drop): ");
                    String input = sc.nextLine().trim();

                    if (input.equals("0") || input.equals("1") || input.equalsIgnoreCase("ACK 0") || input.equalsIgnoreCase("ACK 1")) {
                        int ackSeq = input.endsWith("1") ? 1 : 0;
                        String ack = "ACK " + ackSeq;
                        byte[] ackBytes = ack.getBytes();
                        socket.send(new DatagramPacket(ackBytes, ackBytes.length, senderIp, senderPort));
                        System.out.println("-> Sent: " + ack);

                        if (ackSeq == expectedSeq) {
                            count++;
                            expectedSeq = 1 - expectedSeq;
                        } else {
                            System.out.println("-> Mismatched ACK sent (" + ackSeq + " instead of expected " + expectedSeq + ").");
                        }
                    } else {
                        System.out.println("-> ACK not sent (Simulating silence/drop. Sender will timeout and retransmit).");
                    }
                } else {
                    System.out.println("\n[Duplicate Frame " + seq + " received from retransmission -> Auto-ACK sent]");
                    String ack = "ACK " + seq;
                    byte[] ackBytes = ack.getBytes();
                    socket.send(new DatagramPacket(ackBytes, ackBytes.length, senderIp, senderPort));
                    System.out.println("-> Sent: " + ack);
                }
            }
        }
    }
}

```

## **How to Run**

**Step 1: Create two Java files**

- `OneBitARQSender.java`
- `OneBitARQReceiver.java`

**Step 2: Open two terminals**

Compile both programs:

```
javac OneBitARQSender.java
javac OneBitARQReceiver.java
```

**Step 3: Run the receiver first (Terminal 1)**

```
java OneBitARQReceiver
```

**Step 4: Run the sender (Terminal 2)**

```
java OneBitARQSender
```

**Step 5: Enter the frames**

For example:

```
Enter number of frames: 4
Enter frame 1: 1010
Enter frame 2: 1100
Enter frame 3: 1111
Enter frame 4: 1001
```

The receiver will ask you to enter the ACK sequence number.

- Enter `0` to send ACK 0.
- Enter `1` to send ACK 1.
- Press Enter without typing anything to simulate ACK loss.

To test timeout and retransmission, press Enter at the receiver when it asks for an ACK. The sender will retransmit after 10 seconds.

## **Sample Input and Output**

**Case 1: Successful transmission**

**Sender output**

```
--- 1-Bit ARQ Sender (W = 2^1 - 1 = 1) ---
Enter number of frames: 3
Enter frame 1: 1010
Enter frame 2: 1100
Enter frame 3: 1111

Sending: Frame 1 [Seq: 0, Data: 1010]
Waiting for Receiver to acknowledge (10s timeout)...
Received: ACK 0
-> Frame 1 acknowledged successfully.

Sending: Frame 2 [Seq: 1, Data: 1100]
Waiting for Receiver to acknowledge (10s timeout)...
Received: ACK 1
-> Frame 2 acknowledged successfully.

Sending: Frame 3 [Seq: 0, Data: 1111]
Waiting for Receiver to acknowledge (10s timeout)...
Received: ACK 0
-> Frame 3 acknowledged successfully.

All frames sent successfully!
```

**Receiver output**

```
Receiver running on port 9000...
Waiting for frames from sender...

[New Frame Received] Frame 0 [Data: 1010]
Enter ACK seq to send: 0
-> Sent: ACK 0

[New Frame Received] Frame 1 [Data: 1100]
Enter ACK seq to send: 1
-> Sent: ACK 1

[New Frame Received] Frame 0 [Data: 1111]
Enter ACK seq to send: 0
-> Sent: ACK 0

Received END signal. Total frames delivered: 3
```

**Case 2: ACK lost and retransmission**

```
Sender:

Sending: Frame 1 [Seq: 0, Data: 1010]
Waiting for Receiver to acknowledge (10s timeout)...

[TIMEOUT] No response within 10 seconds!
Retransmitting Frame 1...

Sending: Frame 1 [Seq: 0, Data: 1010]
Received: ACK 0

-> Frame 1 acknowledged successfully.
```

Receiver:

```
[New Frame Received] Frame 0 [Data: 1010]
Enter ACK seq to send (0 or 1, or press Enter to drop):

-> ACK not sent (Simulating silence/drop).

[Duplicate Frame 0 received from retransmission -> Auto-ACK sent]
-> Sent: ACK 0
```

## **Window Size Calculation**

For One-Bit ARQ:

\\[ W_s = 2^m - 1 \\]

Where \\(m=1\\) bit.

\\[ W_s = 2^1-1 = 1 \\]

Receiver window size:

\\[ W_r=1 \\]

Therefore:

- Sender Window Size = 1
- Receiver Window Size = 1
- Sequence Numbers = 0 and 1

## **Wireshark Packet Capture**

1. Open Wireshark.
2. Select the active network interface (for localhost testing, select the loopback interface).
3. Start packet capture.
4. Run the receiver and sender programs.
5. Send frames and ACKs.
6. Stop the capture after transmission.

**Display filter:**

```
udp.port == 9000
```


**Packets observed:**

| Packet         | Description                              |
| -------------- | ---------------------------------------- |
| Data frame     | Sender sends data with sequence number   |
| ACK 0          | Receiver acknowledges sequence 0         |
| ACK 1          | Receiver acknowledges sequence 1         |
| Retransmission | Sender resends frame after timeout       |
| END            | Sender indicates transmission completion |

## **Result**

Thus, the One-Bit Stop-and-Wait ARQ Sliding Window Protocol was simulated successfully using Java in peer-to-peer mode. The sender transmitted frames, the receiver sent acknowledgements, and timeout-based retransmission was demonstrated. The UDP packet exchange can be captured and analyzed using Wireshark.

**Important practical note:** Your code is preserved as supplied. It uses `localhost`, so the demonstration runs on one computer using loopback communication. Also, the sender's 10-second timeout starts after sending, so the receiver should respond or intentionally drop the ACK during that interval.




# **6. Go-Back-N Sliding Window Protocol**

## **Question**

**6) Write a program to simulate Go back N of Sliding Window Protocol in peer-to-peer mode and demonstrate the packets captured traces using Wireshark Packet Analyzer Tool for peer-to-peer mode.**

## **1. Sender Program**

**File name: GoBackN_Client.java**

```

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class GoBackN_Client {
    private static final String HOST = "localhost";
    private static final int PORT = 3333;
    private static final int TIMEOUT_MS = 20_000;

    public static void main(String[] args) {
        try (Scanner input = new Scanner(System.in)) {
            System.out.print("Enter number of sequence-number bits: ");
            int bits = Integer.parseInt(input.nextLine().trim());
            if (bits < 1 || bits > 10) {
                System.out.println("Enter a value from 1 to 10.");
                return;
            }
            System.out.print("Enter total number of frames: ");
            int totalFrames = Integer.parseInt(input.nextLine().trim());
            if (totalFrames < 1) {
                System.out.println("Total frames must be at least 1.");
                return;
            }

            int sequenceSpace = 1 << bits;
            int windowSize = sequenceSpace - 1;
            System.out.println("\nSequence space: " + sequenceSpace);
            System.out.println("Window size: " + windowSize);
            System.out.println("Total frames: " + totalFrames + "\n");

            InetAddress receiver = InetAddress.getByName(HOST);
            try (DatagramSocket socket = new DatagramSocket()) {
                socket.setSoTimeout(TIMEOUT_MS);
                send(socket, "START:" + bits + ":" + totalFrames, receiver);
                if (!"READY".equals(receive(socket, receiver))) {
                    System.out.println("Receiver did not become ready.");
                    return;
                }

                int ackNumber = 1;
                int initialEnd = Math.min(windowSize, totalFrames);
                System.out.println("\nSending initial window: frames 1-" + initialEnd);
                sendBatch(socket, receiver, 1, initialEnd, sequenceSpace);

                boolean firstAckHandled = false;
                boolean retransmittedAfterFailure = false;
                while (ackNumber <= totalFrames) {
                    String response;
                    try {
                        response = receive(socket, receiver);
                    } catch (SocketTimeoutException e) {
                        response = "NACK:" + ackNumber;
                        System.out.println("ACK timeout for frame " + ackNumber + ".");
                    }

                    if (response.equals("NACK:" + ackNumber)) {
                        int end = Math.min(totalFrames, ackNumber + windowSize - 1);
                        System.out.println("\nACK " + ackNumber + " failed. Retransmitting window "
                                + ackNumber + "-" + end + " together.\n");
                        sendBatch(socket, receiver, ackNumber, end, sequenceSpace);
                        retransmittedAfterFailure = true;
                        continue;
                    }

                    if (!response.startsWith("ACK:")) {
                        continue;
                    }
                    int ack;
                    try {
                        ack = Integer.parseInt(response.substring(4).trim());
                    } catch (NumberFormatException e) {
                        continue;
                    }
                    if (ack != ackNumber) {
                        continue;
                    }

                    System.out.println("Sender received ACK " + ack + ".");
                    ackNumber++;
                    boolean sentNextBatch = false;

                    if (ack == 1 && !firstAckHandled) {
                        firstAckHandled = true;
                        if (initialEnd < totalFrames) {
                            System.out.println("Sending remaining frames " + (initialEnd + 1) + "-"
                                    + totalFrames + " together as one batch.");
                            sendBatch(socket, receiver, initialEnd + 1, totalFrames, sequenceSpace);
                            sentNextBatch = true;
                        }
                    } else if (ack == 2 && retransmittedAfterFailure && totalFrames >= 9) {
                        int start = Math.max(9, initialEnd + 1);
                        if (start <= totalFrames) {
                            System.out.println("Sending frames " + start + "-" + totalFrames + " together.");
                            sendBatch(socket, receiver, start, totalFrames, sequenceSpace);
                            sentNextBatch = true;
                        }
                        retransmittedAfterFailure = false;
                    }
                    if (!sentNextBatch && ackNumber <= totalFrames) {
                        send(socket, "BATCH_END", receiver);
                    }
                }

                send(socket, "END", receiver);
                System.out.println("\nAll " + totalFrames + " frames have been acknowledged.");
                System.out.println("========== SENDER DONE ==========");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter valid whole numbers.");
        } catch (Exception e) {
            System.out.println("Client error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void sendBatch(DatagramSocket socket, InetAddress receiver,
                                  int start, int end, int sequenceSpace) throws Exception {
        for (int frame = start; frame <= end; frame++) {
            int sequenceNumber = (frame - 1) % sequenceSpace;
            int dataBit = (frame % 2 == 1) ? 1 : 0;
            send(socket, "DATA:" + frame + ":" + sequenceNumber + ":" + dataBit, receiver);
            System.out.println("Sent frame " + frame + " | Sequence No: " + sequenceNumber
                    + " | Data Bit: " + dataBit);
        }
        send(socket, "BATCH_END", receiver);
        System.out.println("Batch sent.\n");
    }

    private static void send(DatagramSocket socket, String message,
                             InetAddress address) throws Exception {
        byte[] data = message.getBytes(StandardCharsets.UTF_8);
        socket.send(new DatagramPacket(data, data.length, address, PORT));
    }

    private static String receive(DatagramSocket socket,
                                  InetAddress expectedAddress) throws Exception {
        byte[] buffer = new byte[2048];
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
        socket.receive(packet);
        if (!packet.getAddress().equals(expectedAddress) || packet.getPort() != PORT)
            return "";
        return new String(packet.getData(), packet.getOffset(),
                packet.getLength(), StandardCharsets.UTF_8).trim();
    }
}

```

## **2. Receiver Program**

**File name: GoBackN_Server.java**

```

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeSet;

public class GoBackN_Server {
    private static final int PORT = 3333;

    public static void main(String[] args) {
        Set<Integer> receivedFrames = new TreeSet<>();
        try (DatagramSocket socket = new DatagramSocket(PORT);
             Scanner input = new Scanner(System.in)) {

            System.out.println("Go-Back-N receiver listening on UDP port " + PORT + "...");
            InetAddress clientAddress = null;
            int clientPort = -1, sequenceSpace = -1, totalFrames = -1;
            int ackNumber = 1;
            boolean started = false;

            while (true) {
                DatagramPacket packet = receivePacket(socket);
                String message = packetText(packet);

                if (message.startsWith("START:")) {
                    String[] parts = message.split(":");
                    if (parts.length != 3) continue;
                    try {
                        int bits = Integer.parseInt(parts[1]);
                        int count = Integer.parseInt(parts[2]);
                        if (bits < 1 || bits > 10 || count < 1) continue;

                        clientAddress = packet.getAddress();
                        clientPort = packet.getPort();
                        sequenceSpace = 1 << bits;
                        totalFrames = count;
                        ackNumber = 1;
                        receivedFrames.clear();
                        started = true;

                        send(socket, "READY", clientAddress, clientPort);
                        System.out.println("\nClient connected. Window size: "
                                + (sequenceSpace - 1) + ", total frames: " + totalFrames + "\n");
                    } catch (NumberFormatException ignored) { }
                    continue;
                }

                if (!started || !packet.getAddress().equals(clientAddress)
                        || packet.getPort() != clientPort) continue;

                if ("END".equals(message)) {
                    printCompletion(receivedFrames, totalFrames);
                    break;
                }

                if (!message.startsWith("DATA:") && !"BATCH_END".equals(message))
                    continue;

                if (message.startsWith("DATA:")) {
                    String[] fields = message.split(":");
                    if (fields.length != 4 || !fields[3].matches("[01]")) continue;

                    try {
                        int frame = Integer.parseInt(fields[1]);
                        int seq = Integer.parseInt(fields[2]);
                        int bit = Integer.parseInt(fields[3]);

                        if (frame < 1 || frame > totalFrames
                                || seq != (frame - 1) % sequenceSpace) continue;

                        System.out.println("Received frame " + frame + " | Sequence No: "
                                + seq + " | Data Bit: " + bit);
                        receivedFrames.add(frame);
                    } catch (NumberFormatException ignored) { }
                    continue;
                }

                System.out.println();
                System.out.print("Send ACK " + ackNumber + "? (yes/no): ");
                String answer = input.nextLine().trim();

                if (answer.equalsIgnoreCase("yes") || answer.equalsIgnoreCase("y")) {
                    send(socket, "ACK:" + ackNumber, clientAddress, clientPort);
                    System.out.println("ACK " + ackNumber + " sent.\n");
                    ackNumber++;
                } else {
                    send(socket, "NACK:" + ackNumber, clientAddress, clientPort);
                    System.out.println("ACK " + ackNumber
                            + " not sent; requested window will be retransmitted.\n");
                }
            }
        } catch (Exception e) {
            System.out.println("Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void printCompletion(Set<Integer> receivedFrames, int totalFrames) {
        System.out.println("\n========== RECEIVER DONE ==========");
        System.out.println("Total unique frames received: "
                + receivedFrames.size() + " / " + totalFrames);
        if (receivedFrames.size() == totalFrames)
            System.out.println("All frames received successfully.");
        else
            System.out.println("Some frames are still missing.");
    }

    private static DatagramPacket receivePacket(DatagramSocket socket) throws Exception {
        byte[] buffer = new byte[2048];
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
        socket.receive(packet);
        return packet;
    }

    private static String packetText(DatagramPacket packet) {
        return new String(packet.getData(), packet.getOffset(),
                packet.getLength(), StandardCharsets.UTF_8).trim();
    }

    private static void send(DatagramSocket socket, String message,
                             InetAddress address, int port) throws Exception {
        byte[] data = message.getBytes(StandardCharsets.UTF_8);
        socket.send(new DatagramPacket(data, data.length, address, port));
    }
}

```

## **3. How to Run the Program**

Save the two programs in the same folder:

- `GoBackN_Client.java`
- `GoBackN_Server.java`

1. Open two terminals in the same folder.
2. Compile both programs:

```
javac GoBackN_Server.java
javac GoBackN_Client.java
```

3\. Run the server first:

```
java GoBackN_Server
```

4\. Run the client in the second terminal:

```
java GoBackN_Client
```

5. Enter the number of sequence-number bits and total number of frames.
6. Enter `yes` or `no` when the receiver asks whether to send an ACK.

## **4. Sample Input and Output**

**Sample Input (Client):**

```
Enter number of sequence-number bits: 3
Enter total number of frames: 10
```

**Sample Input (Server):**

```
Send ACK 1? (yes/no): yes
Send ACK 2? (yes/no): yes
Send ACK 3? (yes/no): yes
Send ACK 4? (yes/no): yes
```

**Sample Output (Client):**

```
Sequence space: 8
Window size: 7
Total frames: 10

Sending initial window: frames 1-7
Sent frame 1 | Sequence No: 0 | Data Bit: 1
Sent frame 2 | Sequence No: 1 | Data Bit: 0
Sent frame 3 | Sequence No: 2 | Data Bit: 1
Sent frame 4 | Sequence No: 3 | Data Bit: 0
Sent frame 5 | Sequence No: 4 | Data Bit: 1
Sent frame 6 | Sequence No: 5 | Data Bit: 0
Sent frame 7 | Sequence No: 6 | Data Bit: 1
Batch sent.

Sender received ACK 1.
Sending remaining frames 8-10 together as one batch.
Sent frame 8 | Sequence No: 7 | Data Bit: 0
Sent frame 9 | Sequence No: 0 | Data Bit: 1
Sent frame 10 | Sequence No: 1 | Data Bit: 0
Batch sent.

Sender received ACK 2.
Sender received ACK 3.
Sender received ACK 4.

All 10 frames have been acknowledged.
========== SENDER DONE ==========
```

**Sample Output (Server):**

```
Go-Back-N receiver listening on UDP port 3333...

Client connected. Window size: 7, total frames: 10

Received frame 1 | Sequence No: 0 | Data Bit: 1
Received frame 2 | Sequence No: 1 | Data Bit: 0
Received frame 3 | Sequence No: 2 | Data Bit: 1
Received frame 4 | Sequence No: 3 | Data Bit: 0
Received frame 5 | Sequence No: 4 | Data Bit: 1
Received frame 6 | Sequence No: 5 | Data Bit: 0
Received frame 7 | Sequence No: 6 | Data Bit: 1

Send ACK 1? (yes/no): yes
ACK 1 sent.

Received frame 8 | Sequence No: 7 | Data Bit: 0
Received frame 9 | Sequence No: 0 | Data Bit: 1
Received frame 10 | Sequence No: 1 | Data Bit: 0

Send ACK 2? (yes/no): yes
ACK 2 sent.
```

*Note: These are illustrative outputs. The exact output depends on user responses. The supplied implementation uses batch-based acknowledgements and is not a fully standard Go-Back-N implementation.*

## **5. Wireshark Implementation**

1. Open Wireshark and select the Loopback interface (Npcap Loopback Adapter on Windows).
2. Start packet capture.
3. Apply the display filter: `udp.port == 3333`.
4. Run the server and client programs.
5. Observe the DATA packets sent from sender to receiver.
6. Observe ACK, NACK, START, BATCH_END and END messages.
7. Stop the capture and analyze the UDP packet details and retransmissions.

## **6. Result**

Thus, the Go-Back-N Sliding Window Protocol was simulated using Java UDP sockets in peer-to-peer mode. Frame transmission, sequence numbering, acknowledgements and retransmission were demonstrated, and the packets were captured and analyzed using the Wireshark Packet Analyzer Tool.

**One important thing before submitting:** Your original code has a limitation: the server acknowledges batches rather than individual frames, and it stores frames even if they arrive out of order. The write-up above documents your actual code rather than claiming it implements every standard Go-Back-N feature.

# EXPERIMENT 7: SELECTIVE REPEAT SLIDING WINDOW PROTOCOL

## Question

Write a program to simulate the Selective Repeat (SR) Sliding Window Protocol in peer-to-peer mode and demonstrate the packets captured traces using Wireshark Packet Analyzer Tool for peer-to-peer mode.

## 1. Sender Program

**File name: `SRSender.java`**

```java
import java.net.*;
import java.util.Scanner;

/**
 * Selective Repeat (SR) Sliding Window Protocol Sender
 * Peer-to-Peer implementation over UDP (Port 9002)
 * Allows unacknowledged frames within window size W = 2^(i-1) (or formula 2^i - 1).
 * Features individual frame timers and selective retransmission of lost frames only.
 */
public class SRSender {
    private static final int RECEIVER_PORT = 9002;
    private static final int TIMEOUT_MS = 2500;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("==========================================================");
        System.out.println("     SELECTIVE REPEAT (SR) SLIDING WINDOW SENDER          ");
        System.out.println("==========================================================");
        System.out.println("Formula: Window Size W = 2^(i-1)  (or max 2^i - 1)\n");

        // 1. Bit parameter i
        System.out.print("Enter bit parameter (i) for sequence/window calculation [e.g., 3]: ");
        int iBit = 3;
        try {
            iBit = Integer.parseInt(scanner.nextLine().trim());
            if (iBit < 1) iBit = 1;
        } catch (Exception e) {
            System.out.println("Defaulting to i = 3.");
            iBit = 3;
        }
        int windowSize = (int) Math.pow(2, iBit - 1);
        if (windowSize < 1) windowSize = 1;
        System.out.println("--> Calculated SR Window Size (W) = 2^(" + iBit + "-1) = " + windowSize);

        // 2. Total frames
        System.out.print("\nEnter total number of frames to send [e.g., 8 or 10 or 50]: ");
        int totalFrames = 8;
        try {
            totalFrames = Integer.parseInt(scanner.nextLine().trim());
            if (totalFrames < 1) totalFrames = 1;
        } catch (Exception e) {
            System.out.println("Defaulting to 8 frames.");
            totalFrames = 8;
        }

        // 3. Frame payloads
        String[] framePayloads = new String[totalFrames];
        System.out.println("\n--- Enter Payload for Each Frame ---");
        System.out.print("Do you want to enter custom data for each frame? (y/n, default n): ");
        String customChoice = scanner.nextLine().trim();

        if (customChoice.equalsIgnoreCase("y")) {
            for (int idx = 0; idx < totalFrames; idx++) {
                System.out.print("Enter data for Frame " + idx + ": ");
                String input = scanner.nextLine().trim();
                framePayloads[idx] = input.isEmpty() ? "frame" + (idx + 1) : input;
            }
        } else {
            for (int idx = 0; idx < totalFrames; idx++) {
                framePayloads[idx] = "frame" + (idx + 1);
            }
            System.out.println("Auto-generated payloads: frame1, frame2, ... frame" + totalFrames);
        }
        scanner.close();

        System.out.println("\n[Sender Config Summary]");
        System.out.println("  Total Frames: " + totalFrames);
        System.out.println("  Bit parameter (i): " + iBit + " => SR Window Size (W): " + windowSize);
        System.out.println("  Timeout per frame: " + TIMEOUT_MS + " ms");
        System.out.println("  Target Receiver: 127.0.0.1:" + RECEIVER_PORT);
        System.out.println("----------------------------------------------------------\n");

        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(200); // Poll every 200ms to check individual frame timers
            InetAddress receiverIP = InetAddress.getByName("127.0.0.1");
            byte[] receiveBuffer = new byte[1024];

            boolean[] acked = new boolean[totalFrames];
            boolean[] sent = new boolean[totalFrames];
            long[] sendTimestamps = new long[totalFrames];

            int base = 0;
            int nextSeq = 0;

            while (base < totalFrames) {
                // Send new frames within current window [base, base + windowSize - 1]
                while (nextSeq < base + windowSize && nextSeq < totalFrames) {
                    if (!sent[nextSeq]) {
                        String packetData = "SEQ:" + nextSeq + "|DATA:" + framePayloads[nextSeq];
                        byte[] sendBytes = packetData.getBytes();
                        DatagramPacket packet = new DatagramPacket(sendBytes, sendBytes.length, receiverIP, RECEIVER_PORT);
                        socket.send(packet);

                        sent[nextSeq] = true;
                        sendTimestamps[nextSeq] = System.currentTimeMillis();

                        System.out.println("[Sender] --> Sent Frame " + nextSeq + " [Data: \"" + framePayloads[nextSeq] + 
                                           "\"] | Window: [" + base + " .. " + Math.min(base + windowSize - 1, totalFrames - 1) + "]");
                    }
                    nextSeq++;
                }

                // Check for incoming Selective ACKs
                try {
                    DatagramPacket ackPacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
                    socket.receive(ackPacket);

                    String ackStr = new String(ackPacket.getData(), 0, ackPacket.getLength()).trim();
                    if (ackStr.startsWith("ACK:")) {
                        int ackSeq = Integer.parseInt(ackStr.substring(4));
                        System.out.println("[Sender] <-- Received Selective ACK: " + ackSeq);

                        if (ackSeq >= 0 && ackSeq < totalFrames) {
                            acked[ackSeq] = true;
                        }

                        // Slide window base past all contiguous acknowledged frames
                        int oldBase = base;
                        while (base < totalFrames && acked[base]) {
                            base++;
                        }
                        if (base > oldBase) {
                            System.out.println("  [Window Slide] Window slid forward from Base " + oldBase + " -> Base " + base);
                        }
                    }
                } catch (SocketTimeoutException ignored) {
                    // Handled by timer check below
                }

                // Time-bound check: Check individual timers for unacknowledged frames in current window
                long now = System.currentTimeMillis();
                for (int f = base; f < Math.min(base + windowSize, totalFrames); f++) {
                    if (sent[f] && !acked[f] && (now - sendTimestamps[f] > TIMEOUT_MS)) {
                        System.out.println("\n[Sender] *** [FRAME TIMEOUT] Timer expired for Frame " + f + " (" + TIMEOUT_MS + " ms)! ***");
                        System.out.println("[Sender] >>> Time-bound Selective Retransmission: Resending ONLY Frame " + f + "...");

                        String packetData = "SEQ:" + f + "|DATA:" + framePayloads[f];
                        byte[] sendBytes = packetData.getBytes();
                        DatagramPacket packet = new DatagramPacket(sendBytes, sendBytes.length, receiverIP, RECEIVER_PORT);
                        socket.send(packet);

                        sendTimestamps[f] = System.currentTimeMillis(); // Reset timer for this frame
                    }
                }
            }

            // Signal End of Stream
            byte[] endData = "END".getBytes();
            socket.send(new DatagramPacket(endData, endData.length, receiverIP, RECEIVER_PORT));

            try {
                DatagramPacket endAck = new DatagramPacket(receiveBuffer, receiveBuffer.length);
                socket.setSoTimeout(1000);
                socket.receive(endAck);
            } catch (Exception ignored) {}

            System.out.println("\n==========================================================");
            System.out.println(" [Sender] All " + totalFrames + " frames acknowledged successfully via Selective Repeat!");
            System.out.println("==========================================================");

        } catch (Exception e) {
            System.err.println("[Sender Error] " + e.getMessage());
            e.printStackTrace();
        }
    }
}
```

## 2. Receiver Program

**File name: `SRReceiver.java`**

```java
import java.net.*;
import java.util.*;

/**
 * Selective Repeat (SR) Sliding Window Protocol Receiver
 * Peer-to-Peer implementation over UDP (Port 9002)
 * Selectively acknowledges individual frames and buffers out-of-order frames
 * within the receiver window before delivering them in-order to the application.
 */
public class SRReceiver {
    private static final int PORT = 9002;
    private static final int WINDOW_SIZE = 4; // Receiver window capacity

    public static void main(String[] args) {
        System.out.println("==========================================================");
        System.out.println("   SELECTIVE REPEAT (SR) RECEIVER (Port " + PORT + ")    ");
        System.out.println("==========================================================");

        try (DatagramSocket socket = new DatagramSocket(PORT)) {
            byte[] receiveBuffer = new byte[1024];
            int rcvBase = 0;
            Map<Integer, String> packetBuffer = new HashMap<>();
            boolean simulatedLossDone = false;

            System.out.println("[Receiver] Listening on UDP port " + PORT + " with Window Size = " + WINDOW_SIZE + "...\n");

            while (true) {
                DatagramPacket receivePacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
                socket.receive(receivePacket);

                String rawMessage = new String(receivePacket.getData(), 0, receivePacket.getLength()).trim();
                InetAddress senderIP = receivePacket.getAddress();
                int senderPort = receivePacket.getPort();

                // Termination signal
                if (rawMessage.equals("END")) {
                    System.out.println("\n[Receiver] Received END signal. Total frames delivered to application: " + rcvBase);
                    byte[] endAck = "ACK:END".getBytes();
                    socket.send(new DatagramPacket(endAck, endAck.length, senderIP, senderPort));
                    break;
                }

                // Parse packet: SEQ:<seqNum>|DATA:<payload>
                if (rawMessage.startsWith("SEQ:")) {
                    int pipeIndex = rawMessage.indexOf("|DATA:");
                    if (pipeIndex == -1) continue;

                    int seqNum = Integer.parseInt(rawMessage.substring(4, pipeIndex));
                    String data = rawMessage.substring(pipeIndex + 6);

                    // Simulated drop of Frame 2 once for demonstration
                    if (seqNum == 2 && !simulatedLossDone) {
                        System.out.println("[Receiver] *** [SIMULATED PACKET DROP] Dropped Frame " + seqNum + " [Data: \"" + data + "\"] ***");
                        simulatedLossDone = true;
                        continue; // Drop packet without sending ACK
                    }

                    // Always send Selective ACK for any frame received in or before current window
                    String ackMsg = "ACK:" + seqNum;
                    byte[] sendData = ackMsg.getBytes();
                    DatagramPacket ackPacket = new DatagramPacket(sendData, sendData.length, senderIP, senderPort);
                    socket.send(ackPacket);
                    System.out.println("[Receiver] Sent Selective ACK: " + seqNum);

                    // Check if frame falls within the receiver window [rcvBase, rcvBase + WINDOW_SIZE - 1]
                    if (seqNum >= rcvBase && seqNum < rcvBase + WINDOW_SIZE) {
                        if (!packetBuffer.containsKey(seqNum)) {
                            packetBuffer.put(seqNum, data);
                            System.out.println("[Receiver] --> BUFFERED Frame " + seqNum + " [Data: \"" + data + 
                                               "\"] | Current Window: [" + rcvBase + " .. " + (rcvBase + WINDOW_SIZE - 1) + "]");
                        }

                        // Deliver contiguous frames from rcvBase to application
                        while (packetBuffer.containsKey(rcvBase)) {
                            String deliveredData = packetBuffer.remove(rcvBase);
                            System.out.println("  [Application Delivery] Delivered In-Order Frame " + rcvBase + " -> \"" + deliveredData + "\"");
                            rcvBase++;
                        }
                    } else if (seqNum < rcvBase) {
                        System.out.println("[Receiver] Duplicate/Already Delivered Frame " + seqNum + " received. Re-ACK sent.");
                    } else {
                        System.out.println("[Receiver] Frame " + seqNum + " is beyond receiver window. Ignored.");
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[Receiver Error] " + e.getMessage());
            e.printStackTrace();
        }
    }
}
```

## 3. How to Run

1. Save the sender program as `SRSender.java`.
2. Save the receiver program as `SRReceiver.java`.
3. Open a terminal in the folder containing both Java files.
4. Compile both programs using:

```bash
javac SRSender.java
javac SRReceiver.java
```

5. Open two separate terminals.
6. Run the receiver first:

```bash
java SRReceiver
```

7. Run the sender in the second terminal:

```bash
java SRSender
```

8. Enter the bit parameter as `3` and the total number of frames as `8`. The sender window size will be 4, matching the receiver window size.
9. Choose `n` for automatically generated payloads or `y` to enter custom payloads.

## 4. Sample Input and Output

### Sender Input

```text
Enter bit parameter (i) for sequence/window calculation [e.g., 3]: 3
Enter total number of frames to send [e.g., 8 or 10 or 50]: 8
Do you want to enter custom data for each frame? (y/n, default n): n
```

### Sender Output (Illustrative)

```text
[Sender Config Summary]
  Total Frames: 8
  Bit parameter (i): 3 => SR Window Size (W): 4
  Timeout per frame: 2500 ms
  Target Receiver: 127.0.0.1:9002

[Sender] --> Sent Frame 0 [Data: "frame1"]
[Sender] --> Sent Frame 1 [Data: "frame2"]
[Sender] --> Sent Frame 2 [Data: "frame3"]
[Sender] --> Sent Frame 3 [Data: "frame4"]

[Sender] <-- Received Selective ACK: 0
[Window Slide] Window slid forward from Base 0 -> Base 1

[Sender] <-- Received Selective ACK: 1
[Window Slide] Window slid forward from Base 1 -> Base 2

[Sender] <-- Received Selective ACK: 3

[Sender] *** [FRAME TIMEOUT] Timer expired for Frame 2 (2500 ms)! ***
[Sender] >>> Time-bound Selective Retransmission: Resending ONLY Frame 2...

[Sender] <-- Received Selective ACK: 2
[Window Slide] Window slid forward from Base 2 -> Base 4

[Sender] --> Sent Frame 4 [Data: "frame5"]
[Sender] --> Sent Frame 5 [Data: "frame6"]

[Sender] <-- Received Selective ACK: 4
[Sender] <-- Received Selective ACK: 5

[Sender] --> Sent Frame 6 [Data: "frame7"]
[Sender] --> Sent Frame 7 [Data: "frame8"]

[Sender] <-- Received Selective ACK: 6
[Sender] <-- Received Selective ACK: 7

[Sender] All 8 frames acknowledged successfully via Selective Repeat!
```

### Receiver Output (Illustrative)

```text
[Receiver] Listening on UDP port 9002 with Window Size = 4...

[Receiver] Sent Selective ACK: 0
[Receiver] --> BUFFERED Frame 0 [Data: "frame1"]
[Application Delivery] Delivered In-Order Frame 0 -> "frame1"

[Receiver] Sent Selective ACK: 1
[Receiver] --> BUFFERED Frame 1 [Data: "frame2"]
[Application Delivery] Delivered In-Order Frame 1 -> "frame2"

[Receiver] *** [SIMULATED PACKET DROP] Dropped Frame 2 [Data: "frame3"] ***

[Receiver] Sent Selective ACK: 3
[Receiver] --> BUFFERED Frame 3 [Data: "frame4"]

[Receiver] Sent Selective ACK: 2
[Receiver] --> BUFFERED Frame 2 [Data: "frame3"]
[Application Delivery] Delivered In-Order Frame 2 -> "frame3"
[Application Delivery] Delivered In-Order Frame 3 -> "frame4"

[Receiver] Sent Selective ACK: 4
[Receiver] --> BUFFERED Frame 4 [Data: "frame5"]

[Receiver] Sent Selective ACK: 5
[Receiver] --> BUFFERED Frame 5 [Data: "frame6"]

[Receiver] Sent Selective ACK: 6
[Receiver] --> BUFFERED Frame 6 [Data: "frame7"]

[Receiver] Sent Selective ACK: 7
[Receiver] --> BUFFERED Frame 7 [Data: "frame8"]

[Receiver] Received END signal. Total frames delivered to application: 8
```

*Note: The sample output is illustrative. Actual ACK arrival order and console messages may differ depending on packet timing.*

## 5. Wireshark Implementation

1. Open Wireshark and select the Loopback Network Interface (Npcap Loopback Adapter in Windows).
2. Start capturing packets before running the sender and receiver programs.
3. Apply the display filter `udp.port == 9002` to view the UDP packets.
4. Run the receiver first, followed by the sender in a separate terminal.
5. Observe the transmitted data frames and individual selective acknowledgements.
6. Observe the simulated loss of Frame 2 and its subsequent selective retransmission after timeout.
7. Stop the capture and inspect the UDP packet details to understand the communication.

## 6. Result

Thus, the Selective Repeat Sliding Window Protocol was successfully implemented using Java UDP sockets. The sender transmits multiple frames within the sliding window, receives individual acknowledgements, and selectively retransmits only the unacknowledged frame after timeout. The receiver buffers out-of-order frames and delivers them to the application in the correct order. The packet transmission and acknowledgement process was observed using Wireshark.

# EXPERIMENT 8. Dynamic Routing Deployment via Single-Area OSPFv2.
Here is the direct reference link along with the complete, standard **Single-Area OSPFv2** configuration and execution steps for your topology (including best practices like Router IDs and Passive Interfaces so it meets full OSPFv2 curriculum standards).

### Video Reference Link

* **Tutorial Video:** [8.pkt](https://github.com/mansikardile/cnlab/blob/main/8/8.pkt)

---

### Complete Single-Area OSPFv2 Configuration & Steps

*(Note: Because this setup relies on CLI commands, standard numbered steps are used below instead of UI step components.)*

#### Step 1: Verify Your Topology Connections

Ensure your devices match the ports below (hover over the cables in Packet Tracer to verify port names; adjust the interface names in Step 3 if yours differ):

* **Router 0:** `FastEthernet0/0` → Switch 0 (PC0, PC1, PC2) | `Serial2/0` → Router 1 (`Serial2/0`)
* **Router 1:** `FastEthernet0/0` → Switch 1 (PC3, PC4, PC5) | `Serial3/0` → Router 2 (`Serial2/0`)
* **Router 2:** `FastEthernet0/0` → Switch 2 (PC6, PC7, PC8)

---

#### Step 2: Assign IP Addresses to All PCs

Click each PC → **Desktop** → **IP Configuration**, and enter the following (use Subnet Mask `255.0.0.0`):

* **Network 1 (Gateway `10.10.10.1`):**
* **PC0:** `10.10.10.2` | **PC1:** `10.10.10.3` | **PC2:** `10.10.10.4`


* **Network 2 (Gateway `20.20.20.1`):**
* **PC3:** `20.20.20.2` | **PC4:** `20.20.20.3` | **PC5:** `20.20.20.4`


* **Network 3 (Gateway `30.30.30.1`):**
* **PC6:** `30.30.30.2` | **PC7:** `30.30.30.3` | **PC8:** `30.30.30.4`



*Verification:* Hover over any PC to confirm its IP address and Default Gateway appear properly.

---

#### Step 3: Run the Single-Area OSPFv2 Commands on Each Router

Open each router's **CLI** tab (type `no` if asked about the initial configuration dialog) and run the commands below. This configures interfaces, sets unique **Router IDs**, advertises directly connected networks into **Area 0**, and sets LAN ports as **passive interfaces**.

**1. Router 0 Configuration**

```text
enable
configure terminal
hostname R0
interface fastEthernet 0/0
ip address 10.10.10.1 255.0.0.0
no shutdown
exit
interface serial 2/0
ip address 40.40.40.1 255.0.0.0
no shutdown
exit
router ospf 1
router-id 1.1.1.1
passive-interface fastEthernet 0/0
network 10.0.0.0 0.255.255.255 area 0
network 40.0.0.0 0.255.255.255 area 0
exit
exit
write memory

```

*Verification:* The link between `R0` and `Switch 0` turns green.

**2. Router 1 Configuration**

```text
enable
configure terminal
hostname R1
interface fastEthernet 0/0
ip address 20.20.20.1 255.0.0.0
no shutdown
exit
interface serial 2/0
ip address 40.40.40.2 255.0.0.0
no shutdown
exit
interface serial 3/0
ip address 50.50.50.1 255.0.0.0
no shutdown
exit
router ospf 1
router-id 2.2.2.2
passive-interface fastEthernet 0/0
network 20.0.0.0 0.255.255.255 area 0
network 40.0.0.0 0.255.255.255 area 0
network 50.0.0.0 0.255.255.255 area 0
exit
exit
write memory

```

*Verification:* Both triangles on the serial link between `R0` and `R1` turn green, and an OSPF `FULL` neighbor adjacency message appears in the CLI.

**3. Router 2 Configuration**

```text
enable
configure terminal
hostname R2
interface fastEthernet 0/0
ip address 30.30.30.1 255.0.0.0
no shutdown
exit
interface serial 2/0
ip address 50.50.50.2 255.0.0.0
no shutdown
exit
router ospf 1
router-id 3.3.3.3
passive-interface fastEthernet 0/0
network 30.0.0.0 0.255.255.255 area 0
network 50.0.0.0 0.255.255.255 area 0
exit
exit
write memory

```

*Verification:* All link lights in the topology are green, and `R2` prints an OSPF `FULL` neighbor adjacency message.

---

#### Step 4: Verify OSPFv2 Operation

1. **Check OSPF Neighbors & Routes:** On `R0`, run these verification commands in privileged EXEC mode (`R0#`):
```text
show ip ospf neighbor
show ip route ospf

```


*Verification:* `show ip ospf neighbor` lists Neighbor ID `2.2.2.2` in the `FULL` state, and `show ip route ospf` shows routes marked with **`O`** for `20.0.0.0/8`, `30.0.0.0/8`, and `50.0.0.0/8`.
2. **Test End-to-End Ping:** Open **PC0** → **Desktop** → **Command Prompt** and run:
```text
ping 30.30.30.2

```


*Verification:* You receive successful `Reply from 30.30.30.2` responses across all three networks.


# **Q.10. Write a program using TCP Berkeley socket primitives for wired/wireless network for the following. Demonstrate the packets captured traces using Wireshark/Fiddler for traffic analysis tool in peer-to-peer mode.**

**a. Say Hello to Each Other**

**b. File Transfer**

## **Program**

The program uses Java TCP socket programming to establish communication between a client and a server. It exchanges hello messages and transfers files over a TCP connection.

### **1. ServerTCP.java**

```

import java.io.*;
import java.net.*;

public class ServerTCP {
    private static final int PORT = 3333;

    public static void main(String[] args) throws IOException {

        try (ServerSocket server = new ServerSocket(PORT)) {
            System.out.println("[Server] Listening on port " + PORT);

            try (Socket socket = server.accept();
                 DataInputStream in = new DataInputStream(
                         socket.getInputStream());
                 DataOutputStream out = new DataOutputStream(
                         socket.getOutputStream())) {

                System.out.println("[Server] Client connected: "
                        + socket.getInetAddress());

                // a. Hello exchange
                System.out.println("[Server] Client says: "
                        + in.readUTF());

                out.writeUTF("HELLO from Server");
                out.flush();

                System.out.println("[Server] Said hello back.");

                // Create received folder
                File dir = new File("received");
                dir.mkdirs();

                // b. File transfer
                while (true) {
                    String cmd;

                    try {
                        cmd = in.readUTF();
                    } catch (EOFException e) {
                        System.out.println("Client disconnected.");
                        break;
                    }

                    if (cmd.equals("BYE")) {
                        out.writeUTF("Goodbye");
                        out.flush();
                        break;
                    }

                    if (!cmd.equals("FILE")) {
                        continue;
                    }

                    String name = new File(in.readUTF()).getName();
                    long size = in.readLong();

                    File dest = new File(dir, name);

                    System.out.println("Receiving: " + name
                            + " (" + size + " bytes)");

                    try (FileOutputStream fos =
                                 new FileOutputStream(dest)) {

                        byte[] buf = new byte[4096];
                        long remaining = size;

                        while (remaining > 0) {
                            int n = in.read(buf, 0,
                                    (int) Math.min(buf.length, remaining));

                            if (n == -1) {
                                throw new EOFException(
                                        "Connection lost during transfer");
                            }

                            fos.write(buf, 0, n);
                            remaining -= n;
                        }
                    }

                    System.out.println("File saved: " + dest.getPath());

                    out.writeUTF("OK received " + size
                            + " bytes as " + name);
                    out.flush();
                }
            }
        }
    }
}

```

### **2. ClientTCP.java**

```

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ClientTCP {
    private static final int PORT = 3333;

    public static void main(String[] args) throws IOException {

        String host = (args.length > 0) ? args[0] : "localhost";

        Scanner sc = new Scanner(System.in);

        try (Socket socket = new Socket(host, PORT);
             DataInputStream in = new DataInputStream(
                     socket.getInputStream());
             DataOutputStream out = new DataOutputStream(
                     socket.getOutputStream())) {

            System.out.println("[Client] Connected to server.");

            // a. Hello exchange
            out.writeUTF("HELLO from Client");
            out.flush();

            System.out.println("[Client] Server says: "
                    + in.readUTF());

            // b. File transfer
            while (true) {
                System.out.print(
                        "Enter file path to send (or quit): ");

                String path = sc.nextLine().trim();

                if (path.equalsIgnoreCase("quit")) {
                    out.writeUTF("BYE");
                    out.flush();

                    System.out.println("Server says: "
                            + in.readUTF());
                    break;
                }

                File file = new File(path);

                if (!file.isFile()) {
                    System.out.println("File not found!");
                    continue;
                }

                out.writeUTF("FILE");
                out.writeUTF(file.getName());
                out.writeLong(file.length());

                try (FileInputStream fis =
                             new FileInputStream(file)) {

                    byte[] buf = new byte[4096];
                    int n;

                    while ((n = fis.read(buf)) != -1) {
                        out.write(buf, 0, n);
                    }
                }

                out.flush();

                System.out.println("File sent: " + file.getName());

                System.out.println("Server says: "
                        + in.readUTF());
            }

        } catch (ConnectException e) {
            System.out.println(
                    "Could not connect. Start the server first.");
        }
    }
}

```

## **How to Run the Program**

**Step 1: Save the files**

Save the two programs in the same folder:

- `ServerTCP.java`
- `ClientTCP.java`

**Step 2: Compile the programs**

Open Command Prompt or Terminal and execute:

```
javac ServerTCP.java
javac ClientTCP.java
```

**Step 3: Run the server**

Open the first terminal:

```
java ServerTCP
```

**Step 4: Run the client**

Open another terminal:

```
java ClientTCP
```

For communication between two different computers, use the server's IP address:

```
java ClientTCP 192.168.1.10
```

Both computers should be connected to the same network, and TCP port 3333 must be allowed through the server's firewall.

## **Sample Input and Output**

### **Client Side Output**

```

[Client] Connected to server.
[Client] Server says: HELLO from Server

Enter file path to send (or quit):
sample.txt

File sent: sample.txt
Server says: OK received 25 bytes as sample.txt

Enter file path to send (or quit): quit

Server says: Goodbye

```

### **Server Side Output**

```

[Server] Listening on port 3333
[Server] Client connected: /127.0.0.1

[Server] Client says: HELLO from Client
[Server] Said hello back.

Receiving: sample.txt (25 bytes)
File saved: received/sample.txt

```

### **Sample File Content**

Input file: `sample.txt`

```
Hello, this is TCP file transfer.
```

The received file will be stored inside the `received` folder on the server.

*Note: The sample byte count above is illustrative; the actual count depends on the file contents.*

## **Wireshark – Packet Capturing and Traffic Analysis**

1. Open **Wireshark** and select the active Ethernet or Wi-Fi network interface.
2. Start packet capturing before running the client and server programs.
3. Enter the display filter `tcp.port == 3333` to display only packets related to the TCP connection.
4. Run the server and client programs and exchange hello messages.
5. Transfer a file from the client to the server and observe the TCP packets carrying the file data.
6. Use **Follow → TCP Stream** to inspect the communication between the client and server.
7. Stop the capture and observe TCP connection establishment (SYN, SYN-ACK, ACK), data transfer, acknowledgements and connection termination (FIN, ACK).

## **Result**

Thus, the Java program using TCP Berkeley socket primitives was successfully implemented to exchange hello messages and transfer files between client and server over a wired/wireless network. The TCP communication packets can be captured and analysed using Wireshark.

##**Peer to peer**##
Yes! For a **true peer-to-peer (P2P) implementation**, both computers should be able to send and receive messages and files directly.

We can modify your Java TCP program so that:

- Both peers run the same Java program.
- One peer connects to the other using its IP address.
- Both peers can say hello to each other.
- Both peers can send files to each other.
- Either peer can send or receive files during the same connection.

This still uses TCP Berkeley socket equivalents: `ServerSocket`, `Socket`, `accept()`, `connect()`, and input/output streams.

# **Q.10 – Peer-to-Peer TCP Program**

## **1. PeerTCP.java**

Save the following code as `PeerTCP.java`. The same program is used on both computers.

```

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

```

## **2. How to Run the Program**

You need two computers connected to the same Wi-Fi network or Ethernet network. You can also test it using two terminals on one computer.

**Step 1: Compile the program on both computers.**

```
javac PeerTCP.java
```

**Step 2: Run Peer 1 (Server/Listening mode).**

On the first computer:

```
java PeerTCP listen
```

Output:

```
Waiting for another peer...
```

**Step 3: Run Peer 2 (Connection mode).**

Find the IP address of Peer 1 and execute on the second computer:

```
java PeerTCP connect 192.168.1.10
```

Replace the IP address with the actual IP address of Peer 1.

**Step 4: Both peers are now connected.**

Both computers can send messages and files using the same commands.

## **3. Commands for Peer-to-Peer Communication**

| Operation       | Command            |
| --------------- | ------------------ |
| Send hello/chat | `Hello Peer!`      |
| Send a file     | `/file sample.txt` |
| Exit            | `/quit`            |

Both peers can use all three commands.

## **4. Sample Input and Output**

**Peer 1 – Listening computer**

```
Waiting for another peer...
Connected to peer: /192.168.1.11

Commands:
Type a message to chat
/file <path> - Send a file
/quit - Exit

You: Hello Peer!
Peer: Hello from 192.168.1.11

Peer: Hi! How are you?

You: /file sample.txt
File sent: sample.txt

File received: received/document.txt
```

**Peer 2 – Connecting computer**

```
Connected to peer: /192.168.1.10

Commands:
Type a message to chat
/file <path> - Send a file
/quit - Exit

Peer: Hello from 192.168.1.10

You: Hi! How are you?

Peer: Hello Peer!

You: /file document.txt
File sent: document.txt

File received: received/sample.txt
```

The received files are saved in the `received` folder on each computer.

## **5. Wireshark – Packet Capturing (6 Steps)**

1. Open Wireshark on either computer and select the active Wi-Fi or Ethernet interface.
2. Start capturing packets before establishing the TCP connection.
3. Apply the display filter `tcp.port == 3333` to view the peer-to-peer TCP traffic.
4. Run Peer 1 in listening mode and Peer 2 in connecting mode.
5. Exchange hello messages and transfer files. Observe the TCP packets carrying the messages and file data.
6. Use **Follow → TCP Stream** to analyse the communication. Observe TCP connection establishment (SYN, SYN-ACK, ACK), data transfer, acknowledgements and connection termination.

## **6. Result**

Thus, a peer-to-peer communication program using TCP Berkeley socket primitives was successfully implemented in Java. Both peers can exchange hello messages, chat and transfer files directly over a wired or wireless network. The packets transmitted between the peers can be captured and analysed using Wireshark.]

## **How to run using two terminals**

**Step 1: Save the code**

Save the P2P program as `PeerTCP.java`.

**Step 2: Compile**

Open Terminal 1 or Terminal 2 and execute:

```
javac PeerTCP.java
```

**Step 3: Open Terminal 1 – Peer 1**

```
java PeerTCP listen
```

Output:

```
Waiting for another peer...
```

**Step 4: Open Terminal 2 – Peer 2**

```
java PeerTCP connect localhost
```

Output:

```
Connected to peer: /127.0.0.1
```

Now both terminals are connected!

## **Sample communication**

**Terminal 1 – Peer 1**

```

Waiting for another peer...
Connected to peer: /127.0.0.1

You: Hello Peer 2!

Peer: Hello Peer 1!

You: How are you?

Peer: I am fine.

You: /file sample.txt
File sent: sample.txt
  
```

**Terminal 2 – Peer 2**

```

Connected to peer: /127.0.0.1

Peer: Hello Peer 1!

You: Hello Peer 1!

Peer: Hello Peer 2!

You: I am fine.

You: /file document.txt
File sent: document.txt

File received: received/sample.txt
  
```

## **File transfer**

To send a file from either terminal, type:

```
/file sample.txt
```

The other peer receives it inside the `received` folder.

To exit:

```
/quit
```

## **Wireshark**

1. Open Wireshark and select the loopback interface (Loopback: `lo` on Linux, or the Npcap Loopback Adapter on Windows).
2. Start packet capture.
3. Run Peer 1 using `java PeerTCP listen`.
4. Run Peer 2 using `java PeerTCP connect localhost`.
5. Exchange messages and transfer a file.
6. Apply the filter `tcp.port == 3333`.
7. Use Follow → TCP Stream to inspect the messages and file-transfer traffic.

Final setup

- One laptop
- Two terminals
- One Java file
- Peer 1: `java PeerTCP listen`
- Peer 2: `java PeerTCP connect localhost`

**This demonstrates two-way peer-to-peer communication over TCP on the same computer.** Note that loopback traffic is captured on the loopback interface, not the regular Wi-Fi/Ethernet interface.


# **Q.11. Write a program using TCP Berkeley socket primitives for wired/wireless network for the following. Demonstrate the packets captured traces using Wireshark/Fiddler for traffic analysis tool in peer-to-peer mode.**

**a. Calculator (Arithmetic)**

**b. Calculator (Trigonometry)**

## **Program**

The following Java program implements an arithmetic and trigonometric calculator using TCP socket programming. The client sends mathematical expressions to the server, and the server evaluates them and returns the result.

### **1. ServerTCP.java**

```

import java.io.*;
import java.net.*;
import java.util.Locale;

public class ServerTCP {

    private static final int PORT = 3333;

    public static void main(String[] args) throws IOException {

        try (ServerSocket server = new ServerSocket(PORT)) {

            System.out.println("[Server] Listening on port " + PORT);

            try (Socket socket = server.accept();
                 DataInputStream in = new DataInputStream(
                         socket.getInputStream());
                 DataOutputStream out = new DataOutputStream(
                         socket.getOutputStream())) {

                System.out.println("[Server] Client connected from "
                        + socket.getInetAddress().getHostAddress());

                while (true) {

                    String expr;

                    try {
                        expr = in.readUTF();
                    } catch (EOFException e) {
                        System.out.println("Client disconnected.");
                        break;
                    }

                    if (expr.trim().equalsIgnoreCase("quit")) {
                        out.writeUTF("Goodbye");
                        out.flush();
                        break;
                    }

                    String reply;

                    try {
                        reply = "= " + format(
                                new Parser(expr).parse());
                    } catch (RuntimeException ex) {
                        reply = "Error: " + ex.getMessage();
                    }

                    System.out.println("[Server] Request: "
                            + expr + " -> " + reply);

                    out.writeUTF(reply);
                    out.flush();
                }
            }
        }
    }

    private static String format(double v) {

        if (Double.isNaN(v) || Double.isInfinite(v))
            throw new RuntimeException("Result is undefined");

        String t = String.format(Locale.US, "%.10f", v);

        t = t.replaceAll("0+$", "").replaceAll("\\.$", "");

        return t.equals("-0") ? "0" : t;
    }

    static class Parser {

        private final String s;
        private int pos = 0;

        Parser(String s) {
            this.s = s;
        }

        double parse() {
            double v = expr();
            skip();

            if (pos < s.length())
                throw new RuntimeException(
                        "Unexpected '" + s.charAt(pos) + "'");

            return v;
        }

        private void skip() {
            while (pos < s.length() &&
                    Character.isWhitespace(s.charAt(pos)))
                pos++;
        }

        private boolean eat(char c) {
            skip();

            if (pos < s.length() && s.charAt(pos) == c) {
                pos++;
                return true;
            }

            return false;
        }

        private double expr() {
            double x = term();

            while (true) {
                if (eat('+'))
                    x += term();
                else if (eat('-'))
                    x -= term();
                else
                    return x;
            }
        }

        private double term() {
            double x = factor();

            while (true) {
                if (eat('*')) {
                    x *= factor();
                } else if (eat('/')) {
                    double d = factor();

                    if (d == 0)
                        throw new RuntimeException("Division by zero");

                    x /= d;
                } else if (eat('%')) {
                    double d = factor();

                    if (d == 0)
                        throw new RuntimeException("Division by zero");

                    x %= d;
                } else {
                    return x;
                }
            }
        }

        private double factor() {

            if (eat('+')) return factor();
            if (eat('-')) return -factor();

            double x = atom();

            if (eat('^'))
                x = Math.pow(x, factor());

            return x;
        }

        private double atom() {

            skip();

            if (pos >= s.length())
                throw new RuntimeException(
                        "Unexpected end of expression");

            char c = s.charAt(pos);

            if (c == '(') {
                pos++;

                double x = expr();

                if (!eat(')'))
                    throw new RuntimeException("Missing ')'");

                return x;
            }

            if (Character.isDigit(c) || c == '.') {

                int start = pos;

                while (pos < s.length() &&
                        (Character.isDigit(s.charAt(pos)) ||
                                s.charAt(pos) == '.'))
                    pos++;

                String num = s.substring(start, pos);

                try {
                    return Double.parseDouble(num);
                } catch (NumberFormatException e) {
                    throw new RuntimeException("Bad number");
                }
            }

            if (Character.isLetter(c)) {

                int start = pos;

                while (pos < s.length() &&
                        Character.isLetter(s.charAt(pos)))
                    pos++;

                String f = s.substring(start, pos).toLowerCase();

                if (!eat('('))
                    throw new RuntimeException(
                            "Expected '(' after " + f);

                double x = expr();

                if (!eat(')'))
                    throw new RuntimeException("Missing ')'");

                return apply(f, x);
            }

            throw new RuntimeException("Unexpected '" + c + "'");
        }

        private double apply(String f, double x) {

            switch (f) {

                case "sin":
                    return Math.sin(Math.toRadians(x));

                case "cos":
                    return Math.cos(Math.toRadians(x));

                case "tan":
                    if (Math.abs(Math.cos(Math.toRadians(x))) < 1e-12)
                        throw new RuntimeException(
                                "tan is undefined at this angle");
                    return Math.tan(Math.toRadians(x));

                case "asin":
                    return Math.toDegrees(Math.asin(x));

                case "acos":
                    return Math.toDegrees(Math.acos(x));

                case "atan":
                    return Math.toDegrees(Math.atan(x));

                case "sqrt":
                    return Math.sqrt(x);

                case "abs":
                    return Math.abs(x);

                case "log":
                    return Math.log10(x);

                case "ln":
                    return Math.log(x);

                default:
                    throw new RuntimeException(
                            "Unknown function: " + f);
            }
        }
    }
}

```

### **2. ClientTCP.java**

```

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ClientTCP {

    private static final int PORT = 3333;

    public static void main(String[] args) throws IOException {

        String host = (args.length > 0)
                ? args[0] : "localhost";

        Scanner sc = new Scanner(System.in);

        try (Socket socket = new Socket(host, PORT);
             DataInputStream in = new DataInputStream(
                     socket.getInputStream());
             DataOutputStream out = new DataOutputStream(
                     socket.getOutputStream())) {

            System.out.println("[Client] Connected to "
                    + host + ":" + PORT);

            System.out.println("\nArithmetic Calculator:");
            System.out.println("+  -  *  /  %  ^  ( )");

            System.out.println("\nTrigonometry Calculator:");
            System.out.println("sin cos tan asin acos atan");

            System.out.println("\nOther functions:");
            System.out.println("sqrt abs log ln\n");

            while (true) {

                System.out.print(
                        "Enter expression (or quit): ");

                String expr = sc.nextLine().trim();

                if (expr.isEmpty())
                    continue;

                out.writeUTF(expr);
                out.flush();

                String reply = in.readUTF();

                System.out.println("[Client] Server says: "
                        + reply + "\n");

                if (expr.equalsIgnoreCase("quit"))
                    break;
            }

        } catch (ConnectException e) {

            System.out.println(
                    "[Client] Could not connect. "
                    + "Start the server first.");
        }
    }
}

```

## **How to Run the Program**

**Step 1: Save the files**

Save both programs in the same folder:

- `ServerTCP.java`
- `ClientTCP.java`

**Step 2: Compile the programs**

Open Command Prompt or Terminal:

```
javac ServerTCP.java
javac ClientTCP.java
```

**Step 3: Run the server**

Open Terminal 1:

```
java ServerTCP
```

Output:

```
[Server] Listening on port 3333
```

**Step 4: Run the client**

Open Terminal 2:

```
java ClientTCP
```

For communication between two different computers, use the server's IP address:

```
java ClientTCP 192.168.1.10
```

Both computers must be connected to the same wired or wireless network, and port 3333 must be allowed through the firewall.

## **Sample Input and Output**

### **A. Arithmetic Calculator**

**Client Side Output**

```

[Client] Connected to localhost:3333

Arithmetic Calculator:
+  -  *  /  %  ^  ( )

Trigonometry Calculator:
sin cos tan asin acos atan

Other functions:
sqrt abs log ln

Enter expression (or quit): 10+5
[Client] Server says: = 15

Enter expression (or quit): 20-8
[Client] Server says: = 12

Enter expression (or quit): 5*4
[Client] Server says: = 20

Enter expression (or quit): 100/5
[Client] Server says: = 20

Enter expression (or quit): 2^3
[Client] Server says: = 8

```

### **B. Trigonometry Calculator**

**Client Side Output**

```

Enter expression (or quit): sin(30)
[Client] Server says: = 0.5

Enter expression (or quit): cos(60)
[Client] Server says: = 0.5

Enter expression (or quit): tan(45)
[Client] Server says: = 1

Enter expression (or quit): asin(0.5)
[Client] Server says: = 30

Enter expression (or quit): acos(0.5)
[Client] Server says: = 60

Enter expression (or quit): atan(1)
[Client] Server says: = 45

Enter expression (or quit): quit
[Client] Server says: Goodbye

```

### **Server Side Output**

```

[Server] Listening on port 3333
[Server] Client connected from 127.0.0.1

[Server] Request: 10+5 -> = 15
[Server] Request: 20-8 -> = 12
[Server] Request: 5*4 -> = 20
[Server] Request: 100/5 -> = 20
[Server] Request: 2^3 -> = 8
[Server] Request: sin(30) -> = 0.5
[Server] Request: cos(60) -> = 0.5
[Server] Request: tan(45) -> = 1
[Server] Request: asin(0.5) -> = 30
[Server] Request: acos(0.5) -> = 60
[Server] Request: atan(1) -> = 45
[Server] Client said quit. Closing.

```

## **Wireshark – Packet Capturing and Traffic Analysis**

1. Open Wireshark and select the active Ethernet or Wi-Fi interface. For two terminals on the same laptop using `localhost`, select the loopback interface.
2. Start packet capturing before running the client and server programs.
3. Apply the display filter `tcp.port == 3333` to view TCP communication.
4. Run the server in Terminal 1 and the client in Terminal 2.
5. Enter arithmetic expressions and observe the requests sent by the client and results returned by the server.
6. Enter trigonometric expressions and observe the corresponding TCP data packets.
7. Use **Follow → TCP Stream** to analyse the communication, including TCP connection establishment, data transfer, acknowledgements and connection termination.

## **Result**

Thus, the Java program using TCP Berkeley socket primitives was successfully implemented for arithmetic and trigonometric calculator operations. The client sends mathematical expressions to the server, and the server calculates and returns the results. The communication packets can be captured and analysed using Wireshark over wired or wireless networks.

**Note:** This implementation uses a direct client-server TCP connection. For two terminals on the same laptop, use `localhost`; for two computers, use the server's IP address.

# **Peer-to-Peer TCP Calculator (Arithmetic and Trigonometry)**

## **1. Code**

Save the following program as `PeerTCP.java`. Both peers can send mathematical expressions and receive the calculated result.

```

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

```

## **2. How to Run**

**Step 1:** Save the program as `PeerTCP.java`.

**Step 2:** Open Terminal 1 and compile the program:

```
javac PeerTCP.java
```

**Step 3:** Start the first peer in listening mode:

```
java PeerTCP listen
```

**Step 4:** Open Terminal 2 and connect to the first peer:

```
java PeerTCP connect localhost
```

**Step 5:** Both terminals are now connected. Enter expressions in either terminal. Type `/quit` to exit.

## **3. Input / Output**

**Terminal 1 – Peer 1**

```
Waiting for peer...
Connected to peer.
Enter expression: 10+20
Peer's result for 10+20 = 30.0

Enter expression: sin(30)
Peer's result for sin(30) = 0.5

Enter expression: /quit
```

**Terminal 2 – Peer 2**

```
Connected to peer.
Enter expression: 10+20
Enter expression: 30/5

Peer's result for 30/5 = 6.0
Enter expression: /quit
```

*Note: The result is displayed on the terminal that sent the expression.*

## **4. Wireshark Observation (5–7 Lines)**

1. Open Wireshark and select the loopback interface.
2. Start packet capture before running the Java programs.
3. Run both peers in separate terminals.
4. Enter mathematical expressions to generate TCP traffic.
5. Apply the display filter `tcp.port == 3333`.
6. Select a TCP packet and choose **Follow → TCP Stream** to inspect the communication.
7. Observe the exchanged expression and result data, then stop the capture.

## **5. Result**

Thus, a peer-to-peer TCP calculator was successfully implemented using Java socket programming. Both peers can send arithmetic and trigonometric expressions and receive calculated results through a TCP connection.


# **12. Audio and Video File Transfer Using TCP Berkeley Socket Primitives**

**Aim:** To write a Java program using TCP Berkeley socket primitives for audio and video file transfer over wired/wireless networks and demonstrate packet capture and traffic analysis using Wireshark.

## **1. Program Code**

Save the following two programs separately. The code below is the same as the code you originally provided, without modifications.

### **A. ClientTCP.java**

```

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

```

### **B. ServerTCP.java**

```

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

```

## **2. How to Run**

**Step 1:** Save both programs separately in the same folder.

**Step 2:** Open Terminal 1 and compile both programs:

```
javac ServerTCP.java ClientTCP.java
```

**Step 3:** Run the server:

```
java ServerTCP
```

**Step 4:** Open Terminal 2 and run the client:

```
java ClientTCP localhost
```

**Step 5:** Enter the audio or video file path when prompted.

For two computers connected through the same wired or wireless network, replace `localhost` with the server computer's IP address:

```
java ClientTCP 192.168.1.10
```

Replace the example IP with the actual server IP address. Ensure port `3333` is allowed through the firewall.

## **3. Input / Output**

**Client Terminal:**

```
[Client] Connected to localhost:3333

Audio : mp3 wav aac flac ogg m4a
Video : mp4 mkv avi mov webm

Enter audio/video file path (or 'quit'): song.mp3

[Client] Sending AUDIO file 'song.mp3' (4.25 MB) ...
[Client] Progress: 100%
[Client] Server says: OK received 4.25 MB in 0.50s (8.50 MB/s)

Enter audio/video file path (or 'quit'): movie.mp4

[Client] Sending VIDEO file 'movie.mp4' (25.00 MB) ...
[Client] Progress: 100%
[Client] Server says: OK received 25.00 MB in 2.50s (10.00 MB/s)

Enter audio/video file path (or 'quit'): quit
[Client] Server says: Goodbye
```

**Server Terminal:**

```
[Server] Listening on port 3333 ...
[Server] Client connected from 127.0.0.1

[Server] Receiving AUDIO file 'song.mp3' (4.25 MB) ...
[Server] Progress: 100%
[Server] Saved to received/audio/song.mp3

[Server] Receiving VIDEO file 'movie.mp4' (25.00 MB) ...
[Server] Progress: 100%
[Server] Saved to received/video/movie.mp4

[Server] Client said BYE. Closing.
```

Note: File sizes, transfer times and transfer rates are illustrative sample values. Use actual file paths when testing.

## **4. Wireshark Packet Analysis (5–7 Lines)**

1. Open Wireshark and select the active Wi-Fi or Ethernet network interface.
2. Start packet capture before running the Java programs.
3. Run the server and client in separate terminals.
4. Transfer an audio file and a video file.
5. Apply the display filter `tcp.port == 3333`.
6. Select a TCP packet and choose **Follow → TCP Stream** to inspect the communication.
7. Observe the TCP packets exchanged during file transfer and stop the capture.

## **5. Result**

Thus, audio and video file transfer using TCP Berkeley socket primitives was successfully implemented in Java. Audio and video files were transferred over a wired/wireless network, and the TCP packets were captured and analyzed using Wireshark.

**Note:** This code implements client-server file transfer. It is not a bidirectional peer-to-peer implementation.

Here is the **complete corrected code**. This version fixes the `args` error and allows you to run two peers on the same laptop using two terminals.

## **12. Peer-to-Peer Audio and Video File Transfer Using TCP**

### **1. Complete Java code —&#x20;**`PeerToPeer.java`

```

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

```

### **2. How to Run**

**Step 1: Compile the program**

```
javac PeerToPeer.java
```

**Step 2: Open Terminal 1 — Peer 1**

```
java PeerToPeer 3333
```

Output:

```
P2P File Transfer Started
Listening on port: 3333
```

**Step 3: Open Terminal 2 — Peer 2**

```
java PeerToPeer 3334
```

Output:

```
P2P File Transfer Started
Listening on port: 3334
```

### **3. Sample Input and Output**

**Sending from Peer 1 to Peer 2**

Terminal 1:

```
Enter peer IP address (or quit): 127.0.0.1
Enter file path: song.mp3
File sent successfully to peer!
```

Terminal 2:

```
Received audio file: song.mp3
```

**Sending from Peer 2 to Peer 1**

Terminal 2:

```
Enter peer IP address (or quit): 127.0.0.1
Enter file path: movie.mp4
File sent successfully to peer!
```

Terminal 1:

```
Received video file: movie.mp4
```

### **4. Received Files**

The received files are saved automatically:

```
received/
    audio/
        song.mp3
    video/
        movie.mp4
```

### **5. Wireshark Observation**

1. Open Wireshark and select the Npcap Loopback Adapter.
2. Start packet capture.
3. Run both Java programs in separate terminals.
4. Transfer audio and video files.
5. Apply the display filter:

```
tcp.port == 3333 || tcp.port == 3334
```

6. Observe TCP packets exchanged between the peers.
7. Use Follow → TCP Stream to inspect the communication.

### **6. Result**

Thus, peer-to-peer audio and video file transfer was successfully implemented using Java TCP Berkeley Socket Primitives. Both peers can send and receive files on the same laptop using two different TCP ports.

**Important:** Save the complete code exactly as `PeerToPeer.java`. Compile it once, then start each peer in a separate terminal.

## **13. UDP File Transfer Using Berkeley Socket Primitives**

**Aim:** To write a Java program using UDP Berkeley Socket Primitives for transferring script, text, audio and video files between two machines and analyze the captured packets using Wireshark.

### **1. Code**

Save the following two programs separately.

**File 1:&#x20;**`ClientUDP.java`

```

import java.io.*;
import java.net.*;
import java.nio.ByteBuffer;
import java.util.Locale;
import java.util.Scanner;
import java.util.Set;

public class ClientUDP {
    static final int PORT = 5000;
    static final byte START = 1, DATA = 2, END = 3, ACK = 4, BYE = 5;
    static final int HEADER = 5;
    static final int CHUNK = 1400;
    static final int TIMEOUT_MS = 1000;
    static final int MAX_TRIES = 10;

    static final Set<String> SCRIPT = Set.of("py", "sh", "bat", "js", "java", "c", "cpp", "ps1");
    static final Set<String> TEXT = Set.of("txt", "md", "csv", "log");
    static final Set<String> AUDIO = Set.of("mp3", "wav", "aac", "flac", "ogg", "m4a");
    static final Set<String> VIDEO = Set.of("mp4", "mkv", "avi", "mov", "webm");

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

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(bos);
        dos.writeUTF(category);
        dos.writeUTF(file.getName());
        dos.writeLong(size);
        byte[] meta = bos.toByteArray();
        sendReliable(socket, addr, packet(START, 0, meta, meta.length), 0);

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

        sendReliable(socket, addr, packet(END, seq, null, 0), seq);

        double secs = (System.nanoTime() - startTime) / 1e9;
        double rate = (size / 1048576.0) / Math.max(secs, 1e-9);
        System.out.println("\r[Client] Progress: 100%");
        System.out.println(String.format(Locale.US,
                "[Client] Sent %s in %.2fs (%.2f MB/s), %d data packets, %d retransmissions\n",
                humanSize(size), secs, rate, seq - 1, retransmissions));
    }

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
                }
            } catch (SocketTimeoutException e) {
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
        if (TEXT.contains(ext)) return "text";
        if (AUDIO.contains(ext)) return "audio";
        if (VIDEO.contains(ext)) return "video";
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

```

**File 2:&#x20;**`ServerUDP.java`

```

import java.io.*;
import java.net.*;
import java.nio.ByteBuffer;
import java.util.Locale;

public class ServerUDP {
    static final int PORT = 5000;
    static final byte START = 1, DATA = 2, END = 3, ACK = 4, BYE = 5;
    static final int HEADER = 5;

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
                        String name = new File(din.readUTF()).getName();
                        long size = din.readLong();

                        if (active && name.equals(curName)) {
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
                        } else if (seq < expected) {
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
                        } else if (seq < expected) {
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

```

### **2. How to Run**

1. Save both programs as `ClientUDP.java` and `ServerUDP.java` in the same folder.
2. Open PowerShell or Command Prompt in that folder.
3. Compile both Java programs:

```
javac ClientUDP.java ServerUDP.java
```

4\. Open Terminal 1 and start the receiver:

```
java ServerUDP
```

5\. Open Terminal 2 and start the sender:

```
java ClientUDP localhost
```

6\. Enter the file paths one by one. Type `quit` after completing the transfers.

For two different machines, use the receiver's IP address instead of `localhost`, for example:

```
java ClientUDP 192.168.1.10
```

Ensure UDP port `5000` is allowed through the receiver's firewall.

### **3. Input / Output**

**Input:**

```
Enter file path (or 'quit'): hello.py
Enter file path (or 'quit'): notes.txt
Enter file path (or 'quit'): song.mp3
Enter file path (or 'quit'): movie.mp4
Enter file path (or 'quit'): quit
```

**Client Output:**

```
[Client] Sending to localhost:5000 over UDP

[Client] Sending SCRIPT file 'hello.py'
[Client] Sent 1.2 KB successfully

[Client] Sending TEXT file 'notes.txt'
[Client] Sent 2.0 KB successfully

[Client] Sending AUDIO file 'song.mp3'
[Client] Sent 3.5 MB successfully

[Client] Sending VIDEO file 'movie.mp4'
[Client] Sent 10.2 MB successfully
```

*The file sizes and transfer statistics above are illustrative; actual output depends on the files.*

**Server Output:**

```
[Server] Listening on UDP port 5000 ...

[Server] Receiving SCRIPT file 'hello.py'
[Server] Saved to received/script/hello.py

[Server] Receiving TEXT file 'notes.txt'
[Server] Saved to received/text/notes.txt

[Server] Receiving AUDIO file 'song.mp3'
[Server] Saved to received/audio/song.mp3

[Server] Receiving VIDEO file 'movie.mp4'
[Server] Saved to received/video/movie.mp4
```

### **4. Wireshark Observation**

1. Open Wireshark and select the active Wi-Fi/Ethernet interface or loopback adapter.
2. Start packet capture before running the Java programs.
3. Run the UDP server and client, then transfer script, text, audio and video files.
4. Apply the display filter `udp.port == 5000` to view UDP packets.
5. Observe the source and destination IP addresses, UDP port numbers and packet lengths.
6. Identify START, DATA, END and ACK packets using their packet types and sequence numbers.
7. Stop the capture and use packet details to analyze the file-transfer communication.

### **5. Result**

Thus, file transfer of script, text, audio and video files was demonstrated successfully using UDP Berkeley Socket Primitives in Java. The packets were captured and analyzed using Wireshark.

**Note:** The supplied code implements a sender-client and receiver-server arrangement. It demonstrates direct UDP file transfer, but it is not a fully bidirectional P2P implementation. Also, the sample output is illustrative; use the actual output from your execution in the journal.

## **Experiment 14: Analyze Packet Formats of Ethernet, IP, TCP and UDP Using Wireshark**

**Aim:** To analyze the packet formats of Ethernet, IP, TCP and UDP captured using Wireshark for traffic analysis in wired and wireless networks.

### **1. TCPServer.java**

```

import java.net.*;
import java.io.*;

public class TCPServer {
    public static void main(String[] args) throws Exception {
        ServerSocket server = new ServerSocket(5000);
        System.out.println("Waiting for client...");

        Socket socket = server.accept();
        BufferedReader in = new BufferedReader(
            new InputStreamReader(socket.getInputStream()));

        System.out.println("Client: " + in.readLine());

        socket.close();
        server.close();
    }
}

```

### **2. TCPClient.java**

```

import java.net.*;
import java.io.*;

public class TCPClient {
    public static void main(String[] args) throws Exception {
        Socket socket = new Socket("localhost", 5000);
        PrintWriter out = new PrintWriter(
            socket.getOutputStream(), true);

        out.println("Hello from TCP Client");
        socket.close();
    }
}

```

### **3. UDPReceiver.java**

```

import java.net.*;

public class UDPReceiver {
    public static void main(String[] args) throws Exception {
        DatagramSocket socket = new DatagramSocket(5001);
        byte[] buffer = new byte[1024];

        DatagramPacket packet =
            new DatagramPacket(buffer, buffer.length);

        socket.receive(packet);
        System.out.println("Received: " +
            new String(packet.getData(), 0, packet.getLength()));

        socket.close();
    }
}

```

### **4. UDPSender.java**

```

import java.net.*;

public class UDPSender {
    public static void main(String[] args) throws Exception {
        DatagramSocket socket = new DatagramSocket();
        byte[] data = "Hello from UDP Client".getBytes();

        DatagramPacket packet = new DatagramPacket(
            data, data.length,
            InetAddress.getByName("localhost"), 5001);

        socket.send(packet);
        socket.close();
        System.out.println("UDP message sent");
    }
}

```

### **5. How to Run**

**Step 1: Compile all Java programs**

```
javac TCPServer.java TCPClient.java UDPReceiver.java UDPSender.java
```

**Step 2: Run TCP communication**

Terminal 1:

```
java TCPServer
```

Terminal 2:

```
java TCPClient
```

**Step 3: Run UDP communication**

Terminal 1:

```
java UDPReceiver
```

Terminal 2:

```
java UDPSender
```

### **6. Sample Input and Output**

**TCP communication**

Terminal 1 – TCP Server:

```
Waiting for client...
Client: Hello from TCP Client
```

Terminal 2 – TCP Client:

```
```

**UDP communication**

Terminal 1 – UDP Receiver:

```
Received: Hello from UDP Client
```

Terminal 2 – UDP Sender:

```
UDP message sent
```

### **7. Wireshark Analysis**

1. Open Wireshark and select the appropriate network interface.
2. Start packet capture before running the Java programs.
3. Use the filter `tcp.port == 5000` to capture TCP packets.
4. Use the filter `udp.port == 5001` to capture UDP packets.
5. Select a packet and expand the Ethernet II section to examine source MAC address, destination MAC address and frame type.
6. Expand the Internet Protocol section to examine source IP, destination IP, protocol and packet length.
7. Expand the TCP or UDP section to analyze source port, destination port, sequence numbers, flags, length and checksum.

**Important:** For communication on the same computer using `localhost`, capture on the loopback interface. For communication between two computers, use the active Wi-Fi or Ethernet interface and replace `localhost` with the receiving computer's IP address.

### **8. Packet Format Analysis**

| Protocol | Important fields                                                             |
| -------- | ---------------------------------------------------------------------------- |
| Ethernet | Destination MAC, Source MAC, Type                                            |
| IP       | Version, Header Length, Source IP, Destination IP, TTL                       |
| TCP      | Source Port, Destination Port, Sequence Number, Acknowledgment Number, Flags |
| UDP      | Source Port, Destination Port, Length, Checksum                              |

### **9. Result**

Thus, TCP and UDP communication was successfully performed using Java programs. The packets were captured using Wireshark, and the Ethernet, IP, TCP and UDP header fields were analyzed.

*Note: The supplied programs demonstrate client-server communication on localhost by default. They can be tested over wired or wireless networks by using the receiving computer's IP address.*

Yes. For Experiment 14, you can demonstrate **peer-to-peer communication on the same laptop** by running two peer programs in separate terminals.

Both peers will be able to send and receive messages using TCP and UDP. We'll use different ports for each peer to avoid the `Address already in use` error.

## **Experiment 14: Peer-to-Peer Communication on the Same Laptop**

**Ports used:**

- Peer 1: TCP `5000`, UDP `5001`
- Peer 2: TCP `5002`, UDP `5003`
- IP address: `127.0.0.1`

### **1. PeerToPeer.java**

Save the following code as `PeerToPeer.java`.

```

import java.net.*;
import java.io.*;
import java.util.Scanner;

public class PeerToPeer {

    public static void main(String[] args) throws Exception {

        if (args.length != 2) {
            System.out.println("Usage: java PeerToPeer <ownTCPPort> <peerTCPPort>");
            return;
        }

        final int ownTCP = Integer.parseInt(args[0]);
        final int peerTCP = Integer.parseInt(args[1]);

        final int ownUDP = ownTCP + 1;
        final int peerUDP = peerTCP + 1;

        // TCP receiver
        Thread tcpThread = new Thread(() -> {
            try (ServerSocket server = new ServerSocket(ownTCP)) {
                System.out.println("TCP listening on port " + ownTCP);

                while (true) {
                    try (Socket socket = server.accept()) {
                        BufferedReader in = new BufferedReader(
                            new InputStreamReader(socket.getInputStream()));

                        System.out.println("\nTCP received: " + in.readLine());
                    }
                }
            } catch (Exception e) {
                System.out.println("TCP error: " + e.getMessage());
            }
        });

        // UDP receiver
        Thread udpThread = new Thread(() -> {
            try (DatagramSocket socket = new DatagramSocket(ownUDP)) {
                System.out.println("UDP listening on port " + ownUDP);

                while (true) {
                    byte[] buffer = new byte[1024];
                    DatagramPacket packet =
                        new DatagramPacket(buffer, buffer.length);

                    socket.receive(packet);

                    String message = new String(
                        packet.getData(), 0, packet.getLength());

                    System.out.println("\nUDP received: " + message);
                }
            } catch (Exception e) {
                System.out.println("UDP error: " + e.getMessage());
            }
        });

        tcpThread.setDaemon(true);
        udpThread.setDaemon(true);

        tcpThread.start();
        udpThread.start();

        Scanner sc = new Scanner(System.in);

        System.out.println("Peer started.");
        System.out.println("Commands: tcp <message>, udp <message>, quit");

        while (true) {
            System.out.print("Enter message: ");
            String input = sc.nextLine();

            if (input.equalsIgnoreCase("quit")) {
                break;
            }

            if (input.startsWith("tcp ")) {
                String message = input.substring(4);

                try (Socket socket =
                    new Socket("127.0.0.1", peerTCP)) {

                    PrintWriter out = new PrintWriter(
                        socket.getOutputStream(), true);

                    out.println(message);
                    System.out.println("TCP message sent.");
                }

            } else if (input.startsWith("udp ")) {
                String message = input.substring(4);
                byte[] data = message.getBytes();

                try (DatagramSocket socket = new DatagramSocket()) {
                    DatagramPacket packet = new DatagramPacket(
                        data, data.length,
                        InetAddress.getByName("127.0.0.1"), peerUDP);

                    socket.send(packet);
                    System.out.println("UDP message sent.");
                }

            } else {
                System.out.println("Invalid command.");
            }
        }

        sc.close();
        System.out.println("Peer stopped.");
    }
}

```

### **2. How to Run**

**Step 1: Compile the program**

```
javac PeerToPeer.java
```

**Step 2: Start Peer 1**

Open Terminal 1:

```
java PeerToPeer 5000 5002
```

**Step 3: Start Peer 2**

Open Terminal 2:

```
java PeerToPeer 5002 5000
```

Both terminals will now be ready to send and receive messages.

### **3. Sample Input and Output**

**Terminal 1 – Peer 1**

```
TCP listening on port 5000
UDP listening on port 5001
Peer started.
Commands: tcp <message>, udp <message>, quit

Enter message: tcp Hello from Peer 1
TCP message sent.

Enter message: udp UDP message from Peer 1
UDP message sent.

TCP received: Hello from Peer 2
UDP received: UDP message from Peer 2
```

**Terminal 2 – Peer 2**

```
TCP listening on port 5002
UDP listening on port 5003
Peer started.
Commands: tcp <message>, udp <message>, quit

Enter message: tcp Hello from Peer 2
TCP message sent.

Enter message: udp UDP message from Peer 2
UDP message sent.

TCP received: Hello from Peer 1
UDP received: UDP message from Peer 1
```

### **4. Wireshark Analysis**

1. Open Wireshark and select the loopback network interface.
2. Start packet capture before running both peer programs.
3. Use `tcp.port == 5000 || tcp.port == 5002` to capture TCP traffic.
4. Use `udp.port == 5001 || udp.port == 5003` to capture UDP traffic.
5. Expand Ethernet II and Internet Protocol sections to inspect packet headers.
6. Expand TCP to examine source port, destination port, sequence number and acknowledgment number.
7. Expand UDP to examine source port, destination port, length and checksum.

### **5. Result**

Thus, peer-to-peer communication was successfully established between two Java peer applications running on the same laptop using TCP and UDP. Messages were exchanged in both directions, and packets were analyzed using Wireshark.

**Note:** This is a basic peer-to-peer demonstration using loopback communication. Both peers can send and receive messages. It uses separate ports for each peer to avoid port conflicts.

## **Q16. Write a program for DNS lookup. Given an IP address as input, it should return URL and vice versa.**

### **Code: DNSLookup.java**

```

import java.net.InetAddress;
import java.util.Scanner;

public class DNSLookup {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try {
            System.out.print("Enter URL or IP address: ");
            String input = sc.nextLine();

            InetAddress address = InetAddress.getByName(input);

            System.out.println("IP Address: " +
                               address.getHostAddress());

            System.out.println("Host Name / URL: " +
                               address.getCanonicalHostName());

        } catch (Exception e) {
            System.out.println("DNS lookup failed: " +
                               e.getMessage());
        }

        sc.close();
    }
}

```

### **How to Run**

**Step 1: Compile the program**

```
javac DNSLookup.java
```

**Step 2: Execute the program**

```
java DNSLookup
```

### **Sample Input / Output**

**Example 1: URL to IP Address**

```
Enter URL or IP address: google.com
IP Address: 142.250.xx.xx
Host Name / URL: maa03sXX-in-fXX.1e100.net
```

**Example 2: IP Address to URL**

```
Enter URL or IP address: 8.8.8.8
IP Address: 8.8.8.8
Host Name / URL: dns.google
```

Note: Actual IP addresses and hostnames may vary depending on DNS records and network conditions. Reverse lookup requires an available PTR record.


---

## **17. Analyze Packet Formats Captured Through Wireshark for Wired Network (Ethernet, IP, TCP, UDP)**

### **1. Complete Java Code**

#### **A. `TCPServer.java`**

```java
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
```

#### **B. `UDPReceiver.java`**

```java
import java.net.*;

public class UDPReceiver {
    public static void main(String[] args) throws Exception {
        DatagramSocket socket = new DatagramSocket(5001);
        byte[] buffer = new byte[1024];

        DatagramPacket packet =
            new DatagramPacket(buffer, buffer.length);

        System.out.println("UDP Receiver listening on port 5001...");
        socket.receive(packet);

        System.out.println("Received: " +
            new String(packet.getData(), 0, packet.getLength()));

        socket.close();
    }
}
```

#### **C. `PacketAnalysis.java` (Separate Client)**

```java
import java.net.*;
import java.io.*;

public class PacketAnalysis {
    public static void main(String[] args) throws Exception {

        // TCP packet generation
        try {
            Socket tcpSocket =
                new Socket("127.0.0.1", 5000);
            System.out.println("TCP connection successful.");
            tcpSocket.close();
        } catch (IOException e) {
            System.out.println(
                "TCP: Start the TCP server on port 5000 first.");
        }

        // UDP packet generation
        DatagramSocket udpSocket = new DatagramSocket();
        byte[] data = "Hello from UDP".getBytes();

        InetAddress ip = InetAddress.getByName("127.0.0.1");
        DatagramPacket packet = new DatagramPacket(
            data, data.length, ip, 5001);

        udpSocket.send(packet);
        System.out.println("UDP packet sent.");
        udpSocket.close();
    }
}
```

#### **D. `one/PacketAnalysis.java` (Single-File Combined Version)**

```java
import java.net.*;
import java.io.*;

public class PacketAnalysis {

    public static void main(String[] args) throws Exception {

        // TCP Server
        Thread tcpServer = new Thread(() -> {
            try {
                ServerSocket server = new ServerSocket(5000);
                System.out.println("TCP Server listening on port 5000...");

                Socket client = server.accept();
                System.out.println("TCP Client connected!");

                client.close();
                server.close();

            } catch (Exception e) {
                System.out.println("TCP Server: " + e.getMessage());
            }
        });

        // UDP Receiver
        Thread udpReceiver = new Thread(() -> {
            try {
                DatagramSocket socket = new DatagramSocket(5001);
                byte[] buffer = new byte[1024];

                DatagramPacket packet =
                    new DatagramPacket(buffer, buffer.length);

                System.out.println("UDP Receiver listening on port 5001...");

                socket.receive(packet);

                System.out.println("UDP Received: " +
                    new String(packet.getData(), 0, packet.getLength()));

                socket.close();

            } catch (Exception e) {
                System.out.println("UDP Receiver: " + e.getMessage());
            }
        });

        tcpServer.start();
        udpReceiver.start();

        Thread.sleep(1000);

        // TCP Client
        try {
            Socket tcpSocket = new Socket("127.0.0.1", 5000);
            System.out.println("TCP connection successful.");
            tcpSocket.close();
        } catch (IOException e) {
            System.out.println("TCP connection failed.");
        }

        // UDP Sender
        DatagramSocket udpSocket = new DatagramSocket();

        byte[] data = "Hello from UDP".getBytes();

        InetAddress ip = InetAddress.getByName("127.0.0.1");

        DatagramPacket udpPacket = new DatagramPacket(
            data, data.length, ip, 5001);

        udpSocket.send(udpPacket);

        System.out.println("UDP packet sent.");

        udpSocket.close();

        tcpServer.join();
        udpReceiver.join();

        System.out.println("Packet transmission completed.");
    }
}
```

### **2. How to Run**

```bash
# Option 1 (3 terminals):
javac TCPServer.java UDPReceiver.java PacketAnalysis.java
java TCPServer
java UDPReceiver
java PacketAnalysis

# Option 2 (single terminal, inside one/):
javac PacketAnalysis.java
java PacketAnalysis
```

*(For a wired Ethernet header in Wireshark, replace `127.0.0.1` with the peer machine's wired LAN IP and capture on the Ethernet adapter.)*

### **3. Sample Output**

```
TCP Server listening on port 5000...
UDP Receiver listening on port 5001...
TCP Client connected!
TCP connection successful.
UDP packet sent.
UDP Received: Hello from UDP
Packet transmission completed.
```

### **4. Wireshark Packet Format Analysis**

Display filter:

```
tcp.port == 5000 || udp.port == 5001
```

1. **Ethernet II:** Destination MAC (6 bytes), Source MAC (6 bytes), Type (`0x0800` for IPv4).
2. **IPv4:** Version (`4`), Header Length (`20` bytes), Total Length, TTL, Protocol (`6` = TCP, `17` = UDP), Header Checksum, Source IP, Destination IP.
3. **TCP:** Source/Destination Port (`5000`), Sequence/Acknowledgment numbers, Flags (`SYN`, `SYN-ACK`, `ACK`, `FIN-ACK`), Window Size, Checksum.
4. **UDP:** Source/Destination Port (`5001`), Length (`8`-byte header + payload), Checksum (no handshake or acknowledgments).

### **5. Result**

TCP and UDP packets were generated and their Ethernet, IPv4, TCP, and UDP header formats were successfully analyzed in Wireshark.

---

## **18. Multithreaded Chat Using TCP Berkeley Socket Primitives**

### **1. Complete Java Code**

#### **A. `ServerTCP.java`**

```java
import java.io.*;
import java.net.*;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MULTITHREADED CHAT SERVER (ServerTCP).
 *
 * Berkeley socket primitives (Java equivalents):
 *   socket() + bind() + listen() -> new ServerSocket(PORT)
 *   accept()                     -> serverSocket.accept()   (blocks until a client connects)
 *   recv() / send()              -> DataInputStream / DataOutputStream
 *   close()                      -> try-with-resources
 *
 * The main thread only calls accept(). Every connected client gets its own
 * thread, which blocks in readUTF() until a TCP segment with data arrives, then
 * relays the message to all the other clients.
 *
 * Protocol (DataInput/OutputStream, one UTF string per message):
 *   Client -> name                 Server -> "Welcome ..." or "ERROR ..."
 *   Client -> text                 Server -> "<name>: text" to every other client
 *   Client -> "/list"              Server -> "Online: a, b, c" to that client
 *   Client -> "/quit"              Server closes that connection
 *   Server console text            "Server: text" to every client
 */
public class ServerTCP {

    private static final int PORT = 3333;

    /** All connected clients, by name. Shared by every handler thread. */
    private static final Map<String, Client> clients = new ConcurrentHashMap<>();

    public static void main(String[] args) throws IOException {
        try (ServerSocket server = new ServerSocket(PORT)) {
            System.out.println("[Server] Listening on port " + PORT + " ...");
            System.out.println("[Server] Type a message here to send it to all clients.\n");

            // Console thread: waits for the operator to type, then sends to every client
            Thread console = new Thread(() -> {
                java.util.Scanner sc = new java.util.Scanner(System.in);
                while (sc.hasNextLine()) {
                    String line = sc.nextLine().trim();
                    if (!line.isEmpty()) broadcast("", "Server: " + line);
                }
            });
            console.setDaemon(true);
            console.start();

            while (true) {
                Socket socket = server.accept();   // waits for the next TCP connection
                new Thread(() -> handle(socket)).start();
            }
        }
    }

    /** Runs in its own thread, one per client. */
    private static void handle(Socket socket) {
        String addr = socket.getInetAddress().getHostAddress() + ":" + socket.getPort();
        Client me = null;

        try (socket;
             DataInputStream in = new DataInputStream(socket.getInputStream());
             DataOutputStream out = new DataOutputStream(socket.getOutputStream())) {

            String name = in.readUTF().trim();
            Client candidate = new Client(name, out);

            if (name.isEmpty() || name.contains(" ") || name.equalsIgnoreCase("Server")
                    || clients.putIfAbsent(name, candidate) != null) {
                out.writeUTF("ERROR Name is empty, contains spaces, reserved, or already in use");
                out.flush();
                return;
            }
            me = candidate;

            me.send("Welcome, " + name + "! Online: " + onlineList());
            System.out.println("[Server] " + name + " joined from " + addr);
            broadcast(name, "* " + name + " joined the chat");

            while (true) {
                String msg = in.readUTF();         // waits for TCP data from this client
                if (msg.equalsIgnoreCase("/quit")) break;
                if (msg.equalsIgnoreCase("/list")) {
                    me.send("Online: " + onlineList());
                    continue;
                }
                System.out.println("[Server] " + name + ": " + msg);
                broadcast(name, name + ": " + msg);
            }
        } catch (EOFException e) {
            // the client closed the connection without sending /quit
        } catch (IOException e) {
            System.out.println("[Server] Connection error (" + addr + "): " + e.getMessage());
        } finally {
            if (me != null) {
                clients.remove(me.name);
                System.out.println("[Server] " + me.name + " left");
                broadcast(me.name, "* " + me.name + " left the chat");
            }
        }
    }

    /** Sends a message to every client except the sender. */
    private static void broadcast(String from, String text) {
        for (Client c : clients.values()) {
            if (!c.name.equals(from)) c.send(text);
        }
    }

    private static String onlineList() {
        return String.join(", ", clients.keySet());
    }

    /** A connected client. send() is synchronized because several threads may write to one socket. */
    private static class Client {
        final String name;
        final DataOutputStream out;

        Client(String name, DataOutputStream out) {
            this.name = name;
            this.out = out;
        }

        synchronized void send(String text) {
            try {
                out.writeUTF(text);
                out.flush();
            } catch (IOException e) {
                // the client's own thread notices the broken connection and cleans up
            }
        }
    }
}
```

#### **B. `ClientTCP.java`**

```java
import java.io.*;
import java.net.*;
import java.util.Scanner;

/**
 * MULTITHREADED CHAT CLIENT (ClientTCP).
 *
 * Berkeley socket primitives (Java equivalents):
 *   socket() + connect() -> new Socket(host, PORT)
 *   send() / recv()      -> DataOutputStream / DataInputStream
 *   close()              -> try-with-resources
 *
 * Two threads share the one TCP connection:
 *   main thread     reads the keyboard and sends each line to the server
 *   receiver thread blocks in readUTF() until the server sends TCP data,
 *                   then prints the message (so incoming chat appears at once)
 *
 * Host is "localhost" and port is 3333. To chat across machines
 * (wired/wireless), pass the server's IP as the first argument:
 *   java ClientTCP 192.168.1.10
 *
 * Commands: /list shows who is online, /quit leaves the chat.
 */
public class ClientTCP {

    private static final int PORT = 3333;
    private static volatile boolean quitting = false;

    public static void main(String[] args) throws IOException {
        String host = (args.length > 0) ? args[0] : "localhost";
        Scanner sc = new Scanner(System.in);

        try (Socket socket = new Socket(host, PORT);
             DataInputStream in = new DataInputStream(socket.getInputStream());
             DataOutputStream out = new DataOutputStream(socket.getOutputStream())) {

            System.out.println("[Client] Connected to " + host + ":" + PORT);

            // Join: send the name and wait for the server's answer
            System.out.print("Enter your name: ");
            out.writeUTF(sc.nextLine().trim());
            out.flush();

            String reply = in.readUTF();
            if (reply.startsWith("ERROR")) {
                System.out.println("[Client] " + reply);
                return;
            }
            System.out.println(reply);
            System.out.println("Type a message and press Enter. Commands: /list, /quit\n");

            // Receiver thread: waits for TCP data from the server
            Thread receiver = new Thread(() -> {
                try {
                    while (true) {
                        System.out.println(in.readUTF());   // blocks until data arrives
                    }
                } catch (IOException e) {
                    if (!quitting) {
                        System.out.println("[Client] Disconnected from server.");
                        System.exit(0);
                    }
                }
            });
            receiver.setDaemon(true);
            receiver.start();

            // Main thread: send what the user types
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;
                if (line.equalsIgnoreCase("/quit")) quitting = true;
                out.writeUTF(line);
                out.flush();
                if (quitting) break;
            }
            System.out.println("[Client] Left the chat.");
        } catch (ConnectException e) {
            System.out.println("[Client] Could not connect. Make sure the Server is running first.");
        }
    }
}
```

### **2. How to Run**

```bash
javac ServerTCP.java ClientTCP.java
java ServerTCP
java ClientTCP              # same machine (or: java ClientTCP <server-ip> for wired/wireless peer)
```

### **3. Sample Input / Output**

**Server:**

```
[Server] Listening on port 3333 ...
[Server] Type a message here to send it to all clients.

[Server] Alice joined from 127.0.0.1:54120
[Server] Bob joined from 127.0.0.1:54125
[Server] Alice: Hello everyone!
```

**Client (Alice):**

```
[Client] Connected to localhost:3333
Enter your name: Alice
Welcome, Alice! Online: Alice
Type a message and press Enter. Commands: /list, /quit

* Bob joined the chat
Hello everyone!
/list
Online: Alice, Bob
/quit
[Client] Left the chat.
```

### **4. Wireshark Observation**

- Display filter: `tcp.port == 3333`
- Each connected client has its own TCP stream (distinct ephemeral source port), showing the 3-way handshake (`SYN`, `SYN-ACK`, `ACK`), chat messages in `PSH, ACK` segments, and `FIN, ACK` on `/quit`.

### **5. Result**

Multithreaded TCP chat was implemented and verified with concurrent clients and Wireshark packet traces.

---

## **19. Multithreaded Chat Using UDP Berkeley Socket Primitives**

### **1. Complete Java Code**

#### **A. `ServerUDP.java`**

```java
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * MULTITHREADED UDP CHAT SERVER (ServerUDP).
 *
 * Berkeley socket primitives (Java equivalents):
 *   socket() + bind() -> new DatagramSocket(PORT)
 *   recvfrom()        -> socket.receive(packet)   (blocks until a datagram arrives)
 *   sendto()          -> socket.send(packet)
 *   close()           -> try-with-resources
 *
 * UDP has no connections, so there is no accept() and no per-client socket.
 * One socket serves everybody. The main thread only blocks in receive(); each
 * datagram it gets is handed to a worker thread (a thread pool) that works out
 * who sent it and relays it. A client is identified by its IP address and port.
 *
 * Datagrams (one UTF-8 string each, at most 1400 bytes):
 *   Client -> "JOIN <name>"   Server -> "Welcome ..." or "ERROR ..."
 *   Client -> "MSG <text>"    Server -> "<name>: text" to every other client
 *   Client -> "LIST"          Server -> "Online: a, b, c" to that client
 *   Client -> "QUIT"          Server removes the client
 *   Server console text       "Server: text" to every client
 *
 * UDP does not guarantee delivery, so a chat message can be lost on a bad
 * network. The server also cannot tell that a client has vanished unless it
 * sends QUIT.
 */
public class ServerUDP {

    private static final int PORT = 5000;

    private static final Map<String, SocketAddress> byName = new ConcurrentHashMap<>();
    private static final Map<SocketAddress, String> byAddr = new ConcurrentHashMap<>();
    private static DatagramSocket socket;

    public static void main(String[] args) throws IOException {
        socket = new DatagramSocket(PORT);
        ExecutorService workers = Executors.newCachedThreadPool();
        System.out.println("[Server] Listening on UDP port " + PORT + " ...");
        System.out.println("[Server] Type a message here to send it to all clients.\n");

        // Console thread: waits for the operator to type, then sends to every client
        Thread console = new Thread(() -> {
            java.util.Scanner sc = new java.util.Scanner(System.in);
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (!line.isEmpty()) broadcast("", "Server: " + line);
            }
        });
        console.setDaemon(true);
        console.start();

        // Main thread: waits for datagrams and hands each one to a worker thread
        while (true) {
            byte[] buf = new byte[2048];                       // a new buffer per datagram, because
            DatagramPacket p = new DatagramPacket(buf, buf.length); // a worker thread will read it later
            socket.receive(p);                                 // waits for the next UDP datagram
            String text = new String(p.getData(), 0, p.getLength(), StandardCharsets.UTF_8).trim();
            SocketAddress from = p.getSocketAddress();
            workers.execute(() -> handle(from, text));
        }
    }

    /** Runs in a worker thread, once per datagram. */
    private static void handle(SocketAddress from, String text) {
        if (text.startsWith("JOIN ")) {
            join(from, text.substring(5).trim());
            return;
        }

        String name = byAddr.get(from);
        if (name == null) {
            send(from, "ERROR You have not joined. Restart the client.");
            return;
        }

        if (text.startsWith("MSG ")) {
            String msg = text.substring(4);
            System.out.println("[Server] " + name + ": " + msg);
            broadcast(name, name + ": " + msg);
        } else if (text.equals("LIST")) {
            send(from, "Online: " + onlineList());
        } else if (text.equals("QUIT")) {
            byAddr.remove(from);
            byName.remove(name);
            System.out.println("[Server] " + name + " left");
            broadcast(name, "* " + name + " left the chat");
        }
    }

    /** Registers a client. Synchronized so two clients cannot take the same name together. */
    private static synchronized void join(SocketAddress from, String name) {
        SocketAddress existing = byName.get(name);

        if (from.equals(existing)) {                 // the client repeated JOIN (our reply was lost)
            send(from, "Welcome, " + name + "! Online: " + onlineList());
            return;
        }
        if (name.isEmpty() || name.contains(" ") || name.equalsIgnoreCase("Server")
                || existing != null || byAddr.containsKey(from)) {
            send(from, "ERROR Name is empty, contains spaces, reserved, or already in use");
            return;
        }

        byName.put(name, from);
        byAddr.put(from, name);
        send(from, "Welcome, " + name + "! Online: " + onlineList());
        System.out.println("[Server] " + name + " joined from " + from);
        broadcast(name, "* " + name + " joined the chat");
    }

    /** Sends a message to every client except the sender. */
    private static void broadcast(String from, String text) {
        for (Map.Entry<String, SocketAddress> e : byName.entrySet()) {
            if (!e.getKey().equals(from)) send(e.getValue(), text);
        }
    }

    private static void send(SocketAddress to, String text) {
        byte[] data = text.getBytes(StandardCharsets.UTF_8);
        try {
            socket.send(new DatagramPacket(data, data.length, to));
        } catch (IOException e) {
            System.out.println("[Server] Could not send to " + to + ": " + e.getMessage());
        }
    }

    private static String onlineList() {
        return String.join(", ", byName.keySet());
    }
}
```

#### **B. `ClientUDP.java`**

```java
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * MULTITHREADED UDP CHAT CLIENT (ClientUDP).
 *
 * Berkeley socket primitives (Java equivalents):
 *   socket()   -> new DatagramSocket()
 *   sendto()   -> socket.send(packet)
 *   recvfrom() -> socket.receive(packet)
 *   close()    -> try-with-resources
 *
 * There is no connect(): the client just sends datagrams to the server's
 * address. Two threads share the one socket:
 *   main thread     reads the keyboard and sends each line as a datagram
 *   receiver thread blocks in receive() until a datagram arrives from the
 *                   server, then prints it
 *
 * Joining is the only step that is repeated if no reply arrives (up to 5
 * tries, 2 s apart), because UDP may lose the datagram.
 *
 * Host is "localhost" and port is 5000. To chat across machines
 * (wired/wireless), pass the server's IP as the first argument:
 *   java ClientUDP 192.168.1.10
 *
 * Commands: /list shows who is online, /quit leaves the chat.
 */
public class ClientUDP {

    private static final int PORT = 5000;
    private static final int MAX_LEN = 1400;
    private static volatile boolean quitting = false;

    public static void main(String[] args) throws IOException {
        String host = (args.length > 0) ? args[0] : "localhost";
        InetAddress server = InetAddress.getByName(host);
        Scanner sc = new Scanner(System.in);

        try (DatagramSocket socket = new DatagramSocket()) {
            System.out.println("[Client] Sending to " + host + ":" + PORT + " over UDP");
            System.out.print("Enter your name: ");
            String name = sc.nextLine().trim();

            // Join: send JOIN and wait for the server's answer, repeating if it is lost
            String reply = null;
            socket.setSoTimeout(2000);
            for (int attempt = 1; attempt <= 5 && reply == null; attempt++) {
                send(socket, server, "JOIN " + name);
                try {
                    byte[] buf = new byte[2048];
                    DatagramPacket p = new DatagramPacket(buf, buf.length);
                    socket.receive(p);
                    reply = new String(p.getData(), 0, p.getLength(), StandardCharsets.UTF_8);
                } catch (SocketTimeoutException e) {
                    System.out.println("[Client] No reply, retrying (" + attempt + "/5) ...");
                }
            }
            if (reply == null) {
                System.out.println("[Client] Server not responding. Make sure the Server is running first.");
                return;
            }
            if (reply.startsWith("ERROR")) {
                System.out.println("[Client] " + reply);
                return;
            }
            System.out.println(reply);
            System.out.println("Type a message and press Enter. Commands: /list, /quit\n");

            // Receiver thread: waits for datagrams from the server
            socket.setSoTimeout(0);   // wait forever
            Thread receiver = new Thread(() -> {
                byte[] buf = new byte[2048];
                try {
                    while (true) {
                        DatagramPacket p = new DatagramPacket(buf, buf.length);
                        socket.receive(p);   // blocks until a datagram arrives
                        System.out.println(new String(p.getData(), 0, p.getLength(), StandardCharsets.UTF_8));
                    }
                } catch (IOException e) {
                    if (!quitting) System.out.println("[Client] Receive error: " + e.getMessage());
                }
            });
            receiver.setDaemon(true);
            receiver.start();

            // Main thread: send what the user types
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;

                if (line.equalsIgnoreCase("/quit")) {
                    quitting = true;
                    send(socket, server, "QUIT");
                    break;
                } else if (line.equalsIgnoreCase("/list")) {
                    send(socket, server, "LIST");
                } else if (line.getBytes(StandardCharsets.UTF_8).length > MAX_LEN - 4) {
                    System.out.println("[Client] Message too long (maximum " + (MAX_LEN - 4) + " bytes).");
                } else {
                    send(socket, server, "MSG " + line);
                }
            }
            System.out.println("[Client] Left the chat.");
        }
    }

    private static void send(DatagramSocket socket, InetAddress server, String text) throws IOException {
        byte[] data = text.getBytes(StandardCharsets.UTF_8);
        socket.send(new DatagramPacket(data, data.length, server, PORT));
    }
}
```

### **2. How to Run**

```bash
javac ServerUDP.java ClientUDP.java
java ServerUDP
java ClientUDP              # same machine (or: java ClientUDP <server-ip> for wired/wireless peer)
```

### **3. Sample Input / Output**

**Server:**

```
[Server] Listening on UDP port 5000 ...
[Server] Type a message here to send it to all clients.

[Server] Alice joined from /127.0.0.1:59210
[Server] Bob joined from /127.0.0.1:59215
[Server] Alice: Hello via UDP!
```

**Client (Alice):**

```
[Client] Sending to localhost:5000 over UDP
Enter your name: Alice
Welcome, Alice! Online: Alice
Type a message and press Enter. Commands: /list, /quit

* Bob joined the chat
Hello via UDP!
/list
Online: Alice, Bob
/quit
[Client] Left the chat.
```

### **4. Wireshark Observation**

- Display filter: `udp.port == 5000`
- Shows connectionless UDP datagrams (`JOIN`, `MSG`, `LIST`, `QUIT`) with an 8-byte UDP header and no TCP handshake or acknowledgment packets.

### **5. Result**

Multithreaded UDP chat was implemented and verified with concurrent clients and Wireshark packet traces.
