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
