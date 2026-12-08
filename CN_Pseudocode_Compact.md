# Computer Networks: Compact Pseudocode

## 1. Line Encoding

```text
UNIPOLAR NRZ: 1 = +V, 0 = 0V
POLAR NRZ-L:  1 = -V, 0 = +V

NRZ-I:
  level = +V
  for each bit:
    if bit == 1: flip level
    output level

BIPOLAR AMI:
  last = -V
  for each bit:
    if bit == 0: output 0
    else: flip last; output last

MANCHESTER:
  1 = (+V, -V)
  0 = (-V, +V)

DIFFERENTIAL MANCHESTER:
  for each bit:
    if bit == 0: flip level at start
    (bit 1 means no flip at start)
    always flip level in the middle

DRAW:
  for rows +V, 0V, -V, print "----" under each bit
  at that level
```

## 2. Small Network with Switch and Router (Packet Tracer)

### Real LAN

- Check the LAN card.
- Make a straight-through cable (T568B) and connect PCs to a switch.
- For wireless, set the SSID and WPA2.
- Give devices static IPs on the same subnet.
- Test with `ping` and run networking commands.

### Packet Tracer

- Place a router, switch, and two PCs.
- Configure the router interface IP and enable it with `no shutdown`.
- Configure switch access ports.
- Configure PC IP, mask, and gateway; verify connectivity.

### Switch configuration

```text
enable
configure terminal
hostname Switch0
interface range fa0/1-2
switchport mode access

! Optional VLAN 10 setup
vlan 10
name SALES
interface fa0/1
switchport access vlan 10
```

### Router configuration

```text
enable
configure terminal
hostname Router1
interface gig0/0
ip address 192.168.10.1 255.255.255.0
no shutdown
```

Verify with:

```text
show ip interface brief
ping
```

Useful commands:

```text
ping
pathping
ipconfig /all
arp -a
netstat -an
nbtstat -n
nslookup
route print
tracert
nmap
```

## 3. Hamming Code (8-bit, r = 4)

Parity bits are at positions 1, 2, 4, and 8.

```text
P1 checks: 1, 3, 5, 7, 9, 11
P2 checks: 2, 3, 6, 7, 10, 11
P4 checks: 4, 5, 6, 7, 12
P8 checks: 8, 9, 10, 11, 12
```

### Sender

```text
1. Read a character and convert it to 8-bit ASCII.
2. Leave positions 1, 2, 4, and 8 for parity.
3. Put data bits in positions 3, 5, 6, 7, 9, 10, 11, and 12.
4. For P1, P2, P4, P8:
     Count 1s in the checked positions.
     Set parity to 1 if odd, otherwise 0.
5. Send the 12-bit codeword.
```

### Receiver

```text
1. Recheck P1, P2, P4, and P8.
2. syndrome = sum of failed check numbers
3. If syndrome == 0: report "No error"
   Else: report "Error at position syndrome"; flip that bit
4. Drop positions 1, 2, 4, and 8 to recover the original character.
```

## 4. CRC

### Modulo-2 division

```text
MOD2_DIVIDE(dividend, G):
  for each position i from left to right:
    if current bit is 1:
      XOR the next len(G) bits with G
  return the last len(G) - 1 bits (remainder)
```

### Sender

```text
Read data and generator G
padded = data + (len(G) - 1) zeros
remainder = MOD2_DIVIDE(padded, G)
frame = data + remainder
send frame
```

### Receiver

```text
remainder = MOD2_DIVIDE(frame, G)
if remainder is all zeros:
  ACCEPT: "no error"
else:
  REJECT: "error detected"
```

Example:

```text
data = 100100
G = 1101
remainder = 001
frame = 100100001
```

## 5. One-Bit ARQ (Stop-and-Wait)

### Sender

```text
seq = 0
for each frame:
  repeat:
    send(seq, frame)
    start timer
    wait for ACK
  until ACK(seq) arrives before timeout
  seq = 1 - seq
```

### Receiver

```text
expected = 0
on receiving (seq, frame):
  if seq == expected:
    accept frame
    expected = 1 - expected
  else:
    discard duplicate
  send ACK(seq)  // ACK duplicates too
```

Loss simulation: if `random() < p`, drop the frame or ACK.

## 6. Go-Back-N

### Sender

Window size: `W = 2^m - 1`.

```text
1. Send frames until the window is full.
2. On ACK: slide the window and send new frames.
3. On timeout: go back to the oldest unacknowledged frame;
   resend it and all frames after it.
4. Repeat until all frames are acknowledged.
```

### Receiver

```text
1. Expect frames in order: 0, 1, 2, 3, ...
2. If the correct frame arrives: keep it and send ACK.
3. If an out-of-order frame arrives: discard it and re-ACK
   the last good frame.
```

## 7. Selective Repeat

Window size: `W = 2^(m-1)`. Use a timer per frame.

### Sender

```text
1. Send frames until the window is full.
2. On ACK for a frame: mark it done.
3. Slide the window past done frames at the front.
4. If one timer expires: resend only that frame.
5. Repeat until all frames are acknowledged.
```

### Receiver

```text
1. Accept any frame inside the receive window.
2. Send an ACK for each frame received.
3. Buffer out-of-order frames.
4. When a gap is filled, deliver buffered frames in order.
```

## 8. OSPFv2 Single Area (Packet Tracer)

### Example topology

```text
PC0 -- R0 == 10.0.0.0/30 == R1 -- PC1
       LAN: 192.168.10.0/24   LAN: 192.168.20.0/24
```

### R0

```text
interface gig0/0
ip address 192.168.10.1 255.255.255.0
no shutdown
interface gig0/1
ip address 10.0.0.1 255.255.255.252
no shutdown
router ospf 1
router-id 1.1.1.1
network 192.168.10.0 0.0.0.255 area 0
network 10.0.0.0 0.0.0.3 area 0
```

Configure R1 with its own interface addresses and networks. Configure the PCs with their IP, mask, and gateway.

Verify:

```text
show ip ospf neighbor
show ip route
ping PC0 -> PC1
```

### Dijkstra shortest-path pseudocode

Cost formula: `cost = max(1, 1e8 / bandwidth)`.

```text
dist[all] = INF
dist[src] = 0
repeat n times:
  u = unvisited node with smallest dist
  mark u visited
  for each neighbor v of u:
    if dist[u] + cost(u, v) < dist[v]:
      dist[v] = dist[u] + cost(u, v)
      prev[v] = u
print distances and paths (follow prev)
```

## 9. RIP (Packet Tracer)

Use the same topology as Experiment 8.

### R0

```text
router rip
version 2
no auto-summary
network 192.168.10.0
network 10.0.0.0
```

Verify:

```text
show ip route
show ip protocols
ping PC0 -> PC1
```

RIP routes appear with administrative distance `120` (for example, `R [120/1]`).

### Bellman-Ford pseudocode (hop count)

```text
dist[all] = 16
dist[src] = 0
repeat n - 1 times:
  for each link (u, v), in both directions:
    if dist[u] + 1 < dist[v] and dist[u] < 15:
      dist[v] = dist[u] + 1
      nexthop[v] = first hop
print distances
if distance == 16: report "Unreachable"
```

For RIP/OSPF redistribution, configure the ASBR:

```text
router ospf 1
redistribute rip subnets
router rip
redistribute ospf 1 metric 2
```

## 10. TCP: Hello and File Transfer

### Server

```text
s = socket(TCP)
bind(port)
listen()
conn = accept()
msg = recv(conn)
print(msg)
send(conn, "Hello server")
name = recv(conn)
size = recv(conn)
open "received_" + name
while received < size:
  data = recv(conn)
  write data
close file
send(conn, "File received")
close(conn)
```

### Client

```text
s = socket(TCP)
connect(ip, port)
send(s, "Hello client")
print(recv(s))
send file name and size
while file is not finished:
  read chunk
  send chunk
print(recv(s))
close(s)
```

Wireshark display filter: `tcp.port == PORT`.

## 11. TCP Calculator

### Server

```text
socket
bind
listen
accept
loop:
  req = recv()  // e.g. "+ 5 3" or "sin 30"
  if req == "exit": break
  split req into op, a, b
  if op in +, -, *, /, %, ^:
    if op == "/" and b == 0:
      result = "divide by zero"
    else:
      result = a op b
  if op in sin, cos, tan:
    result = op(a * PI / 180)  // degrees to radians
  send(result)
close
```

### Client

```text
socket
connect
loop:
  read question
  send question
  if question == "exit": break
  print(recv())
close
```

`tan(90)` is undefined; return an error.

## 12. TCP Audio and Video File Transfer

### Client

```text
socket
connect(ip, port)
for file in (audio.mp3, video.mp4):
  send file name and size
  open file in binary mode ("rb")
  while not EOF:
    chunk = read 4096 bytes
    send chunk
  wait for "OK"
close
```

### Server

```text
socket
bind
listen
accept
repeat for each file:
  name = recv()
  size = recv()
  open "received_" + name in binary write mode ("wb")
  while received < size:
    write recv(4096)
  close file
  send "OK"
close
```

Check: compare file size or MD5 on both sides.

## 13. UDP Script, Text, Audio, and Video Transfer

### Sender

```text
s = socket(UDP)
set timeout
for file in (script, text, audio, video):
  send "START" + filename
  wait for ACK
  seq = 0
  while file has data:
    chunk = read 1024 bytes
    repeat:
      send(seq, chunk)
    until ACK(seq) received (resend on timeout)
    seq++
  send "END"
  wait for ACK
```

### Receiver

```text
s = socket(UDP)
bind
expected = 0
loop:
  packet, addr = recvfrom()
  if packet is START:
    open new file
    expected = 0
  if packet is DATA(seq):
    if seq == expected:
      write chunk
      expected++
    send ACK(seq)  // re-ACK duplicates
  if packet is END:
    close file
    send ACK to addr
```

## 14. Wireshark Packet Formats

```text
1. Open Wireshark and select an interface:
     Ethernet = wired, Wi-Fi = wireless
2. Start capture.
3. Generate traffic:
     ping (ICMP), visit a website (TCP), run nslookup (UDP/DNS)
4. Stop capture and filter:
     tcp / udp / icmp / ip.addr == x
5. Select a packet, expand each layer, and note fields.
6. Repeat on another interface and compare.
```

Common header sizes and fields:

- **Ethernet (14 bytes):** destination MAC, source MAC, type.
- **IPv4 (20 bytes):** version, IHL, length, ID, flags, TTL, protocol (6 TCP, 17 UDP), checksum, source, destination.
- **TCP (20 bytes):** ports, sequence, acknowledgment, flags, window.
- **UDP (8 bytes):** ports, length, checksum.

## 15. Subnetting (Packet Tracer)

Example: split `192.168.10.0/24` into 4 subnets.

```text
Borrow 2 bits
New prefix: /26
Mask: 255.255.255.192
Block size: 64
Subnets: .0, .64, .128, .192
Usable hosts per subnet: 62
```

### Router interfaces

```text
interface gig0/0
ip address 192.168.10.1 255.255.255.192
no shutdown
interface gig0/1
ip address 192.168.10.65 255.255.255.192
no shutdown
```

PC0: `192.168.10.2`, gateway `.1`; PC1: `192.168.10.66`, gateway `.65`. Ping PC0 to PC1.

### Subnet calculator pseudocode

```text
read network, prefix, k
bits = ceil(log2(k))
newPrefix = prefix + bits
size = 2^(32 - newPrefix)
for i = 0 .. k - 1:
  net = base + i * size
  print net, net + 1, net + size - 2, net + size - 1
```

VLAN: use router-on-a-stick with subinterfaces, `encapsulation dot1Q`, and configure the switch uplink as a trunk.

## 16. DNS Lookup

```text
loop:
  display menu: 1 Name -> IP, 2 IP -> Name, 3 Exit

  if choice == 1:
    read hostname
    list = getaddrinfo(hostname)
    if lookup fails:
      print "Host not found"
    else:
      print every IP

  if choice == 2:
    read IP
    name = getnameinfo(IP)
    if lookup fails:
      print "No hostname found"
    else:
      print name

  if choice == 3:
    exit
```

Wireshark display filter: `dns` (UDP port 53).

## 17. Packet Format Analyser

```text
1. Open captured packets (.pcap) or capture from a raw socket.
2. For each packet:
   a. Read Ethernet header; print destination MAC, source MAC, type.
   b. If type is IPv4:
        Read IP header; print source IP, destination IP, TTL, protocol.
        Use IHL to find the end of the IP header.
   c. If protocol == 6:
        Read TCP header; print ports, sequence, ACK, flags.
      If protocol == 17:
        Read UDP header; print ports and length.
3. Print each layer in a Wireshark-like format.
```

```text
[Ethernet 14B | [IP 20B | [TCP 20B / UDP 8B | DATA]] | FCS]
```

## 18. Multithread Chat: TCP

### Server

```text
s = socket(TCP)
bind
listen
loop:
  conn = accept()
  add conn to clients (under lock)
  start thread HANDLE(conn)

HANDLE(conn):
  loop:
    msg = recv(conn)
    if msg is empty or "exit":
      remove conn from clients
      close conn
      stop
    lock
    for each other client c:
      send(c, msg)
    unlock
```

### Client

```text
connect
start RECEIVE thread:
  loop:
    print recv()
main:
  read keyboard
  send message
  if message == "exit": break
```

### Three-client turn order

```text
turn = 1
on message from id:
  lock
  if id != turn:
    send "Wait: client turn"
  else:
    store message
    turn = (id mod 3) + 1
    if all 3 messages are stored:
      broadcast round
      clear messages
      turn = 1
  unlock
```

## 19. Multithread Chat: UDP

```text
PEER(myPort, peerIP, peerPort):
  s = socket(UDP)
  bind(s, myPort)
  running = true

  start RECEIVER thread:
    while running:
      data, addr = recvfrom(s)
      print "Peer: " + data

  main sender loop:
    line = read keyboard
    if line == "exit":
      running = false
      break
    sendto(s, line, (peerIP, peerPort))
  close(s)
```

Run:

```text
Peer A: myPort=5001, peerPort=5002
Peer B: myPort=5002, peerPort=5001
```

Wireshark display filter:

```text
udp.port == 5001 || udp.port == 5002
```

## Extra. HTTP Server Versions

### Server

```text
socket(TCP)
bind(8080)
listen
for each connection:
  start thread HANDLE(conn)

HANDLE(conn):
  loop:
    read request until blank line
    if HTTP/2 preface:
      send SETTINGS
      close
    split request line into method, path, version
    if version is not HTTP/1.0 or HTTP/1.1:
      send 505
      close
    if version is HTTP/1.1 and Host header is missing:
      send 400
      close
    if method is not GET or HEAD:
      send 405 or 501
    else if file not found:
      send 404
    else:
      send 200, headers, and file
    if version is HTTP/1.0:
      close
      stop
```

### Demo

```text
Browser: http://localhost:8080
curl --http1.0 -v
telnet: GET / HTTP/1.2  (expect 505)
curl --http2-prior-knowledge
```
