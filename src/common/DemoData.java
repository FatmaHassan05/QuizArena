package common;

import java.util.ArrayList;
import java.util.List;
import model.Question;

/** Sample content for demo mode. Replace with server data when networking is added. */
public final class DemoData {
    private DemoData() {}

    public static final String[] BOT_NAMES = {"Omar Khaled", "Lina Samir", "Youssef Adel", "Mariam Nabil",
            "Karim Fathy", "Sara Mostafa", "Hassan Ali", "Nour Ibrahim", "Tarek Salem"};
    public static final double[] BOT_SKILL = {0.85, 0.70, 0.60, 0.90, 0.55, 0.75, 0.50, 0.65, 0.80};
    /** Answers after which the simulated participant disconnects (-1 = stays connected). */
    public static final int[] BOT_DROP_AFTER = {-1, -1, 4, -1, -1, -1, -1, -1, -1};

    private static Question q(int id, String text, String a, String b, String c, String d, int correct) {
        return new Question(id, text, new String[] {a, b, c, d}, correct);
    }

    public static List<Question> sampleQuestions() {
        List<Question> l = new ArrayList<>();
        l.add(q(1, "Which transport-layer protocol provides reliable, ordered delivery of data?", "UDP", "TCP", "ICMP", "ARP", 1));
        l.add(q(2, "What is the default port number of HTTPS?", "80", "22", "443", "8080", 2));
        l.add(q(3, "Which Java class represents the client side of a TCP connection?", "ServerSocket", "DatagramSocket", "URLConnection", "Socket", 3));
        l.add(q(4, "Which Java class waits for incoming TCP connection requests?", "ServerSocket", "Socket", "InetAddress", "DatagramPacket", 0));
        l.add(q(5, "What does DNS do?", "Encrypts web traffic", "Translates domain names to IP addresses", "Assigns MAC addresses", "Routes packets between networks", 1));
        l.add(q(6, "Which Java class is used to send and receive UDP packets?", "Socket", "ServerSocket", "DatagramSocket", "SocketChannel", 2));
        l.add(q(7, "At which OSI layer does the IP protocol operate?", "Physical", "Data Link", "Network", "Transport", 2));
        l.add(q(8, "Which ServerSocket method blocks until a client connects?", "bind()", "accept()", "listen()", "connect()", 1));
        l.add(q(9, "Which protocol automatically assigns IP addresses to hosts?", "DHCP", "FTP", "SMTP", "SNMP", 0));
        l.add(q(10, "Which stream class can send serializable Java objects over a socket?", "DataOutputStream", "PrintWriter", "BufferedWriter", "ObjectOutputStream", 3));
        return l;
    }
}
