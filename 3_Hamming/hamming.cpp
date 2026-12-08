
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
        cout << "\nInvalid syndrome. Cannot correct reliably."
             << endl;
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
