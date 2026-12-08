#include <iostream>
#include <string>
using namespace std;

// Perform modulo-2 division
string modulo2Division(string data, string generator)
{
    int n = generator.length();

    for (int i = 0; i <= (int)data.length() - n; i++)
    {
        if (data[i] == '1')
        {
            for (int j = 0; j < n; j++)
            {
                data[i + j] =
                    (data[i + j] == generator[j]) ? '0' : '1';
            }
        }
    }

    return data.substr(data.length() - n + 1);
}

// Generate CRC code
string generateCRC(string data, string generator)
{
    int r = generator.length() - 1;

    string appendedData = data + string(r, '0');

    string remainder = modulo2Division(appendedData, generator);

    return data + remainder;
}

// Check received CRC code
bool checkCRC(string received, string generator)
{
    string remainder = modulo2Division(received, generator);

    for (char bit : remainder)
    {
        if (bit == '1')
            return false;
    }

    return true;
}

int main()
{
    string data, generator, transmitted, received;

    cout << "CRC Error Detection\n";

    cout << "\nEnter 7-bit or 8-bit ASCII code: ";
    cin >> data;

    if (data.length() != 7 && data.length() != 8)
    {
        cout << "Invalid input! Enter exactly 7 or 8 bits.\n";
        return 0;
    }

    for (char bit : data)
    {
        if (bit != '0' && bit != '1')
        {
            cout << "Invalid binary input!\n";
            return 0;
        }
    }

    cout << "Enter generator polynomial in binary: ";
    cin >> generator;

    if (generator.length() < 2 ||
        generator[0] != '1' ||
        generator.back() != '1')
    {
        cout << "Invalid generator polynomial!\n";
        return 0;
    }

    for (char bit : generator)
    {
        if (bit != '0' && bit != '1')
        {
            cout << "Invalid generator polynomial!\n";
            return 0;
        }
    }

    transmitted = generateCRC(data, generator);

    cout << "\nOriginal Data: " << data << endl;
    cout << "Generator: " << generator << endl;
    cout << "Transmitted CRC Code: " << transmitted << endl;

    cout << "\nEnter received CRC code: ";
    cin >> received;

    if (received.length() != transmitted.length())
    {
        cout << "\nInvalid received code length!\n";
        return 0;
    }

    for (char bit : received)
    {
        if (bit != '0' && bit != '1')
        {
            cout << "\nInvalid received code!\n";
            return 0;
        }
    }

    if (checkCRC(received, generator))
    {
        cout << "\nNo Error Detected.\n";
    }
    else
    {
        cout << "\nError Detected!\n";
    }

    return 0;
}