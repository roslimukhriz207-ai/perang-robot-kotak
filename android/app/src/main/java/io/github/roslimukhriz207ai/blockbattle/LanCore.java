package io.github.roslimukhriz207ai.blockbattle;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.InterfaceAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Same-Wi-Fi networking for Perang Robot Kotak (first called Block Battle), in plain Java so it can be tested off the phone.
 * One phone hosts: it listens for friends on a TCP port and shouts "a game is here" on a UDP port once a second.
 * The other phones listen for that shout, then connect. Messages are lines of text (JSON from the game).
 * A web browser can join on the same port too: see {@link LanWeb}.
 */
public class LanCore {
    public interface Listener {
        /** Host: a friend's phone connected (joined = true) or went away (false). */
        void onPeer(int id, boolean joined);
        /** A message arrived. On the host, from = the friend's id; on a joined phone, from = 0 (the host). */
        void onMessage(int from, String line);
        /** Joined phone: the connection to the host closed. */
        void onClosed();
        /** A game was heard on the Wi-Fi. */
        void onFound(String ip, String info);
    }

    public interface Done { void done(String error); }

    public static final int TCP_PORT = 47800;
    public static final int UDP_PORT = 47801;
    // Kept from the game's old name on purpose, so older and newer versions still find each other on the Wi-Fi.
    private static final String BEACON = "BLOCKBATTLE1 ";
    private static final String STOP = "\u0000stop";
    /** The longest message accepted (the map sent when a game starts is well under this). Longer: the connection is dropped. */
    public static final int MAX_LINE = 2_000_000;
    /** Most friends' phones connected at once; more are turned away. */
    public static final int MAX_PEERS = 20;
    /** Messages waiting to go to one phone; a phone that falls this far behind is dropped. */
    public static final int MAX_QUEUE = 2000;

    /** Connections that have not shown yet what they are (a friend's phone or a browser asking for a file). */
    public static final int MAX_GREETING = 40;

    /** The game's own files, for browsers on the Wi-Fi; null: phones with the app only. */
    public volatile LanWeb.Files files;
    private final Listener listener;
    private final Set<Socket> greeting = ConcurrentHashMap.newKeySet();
    private volatile ServerSocket server;
    private final Map<Integer, Conn> peers = new ConcurrentHashMap<>();
    private int nextId = 1;
    private volatile Conn hostConn;
    private volatile String beaconInfo;
    private volatile Thread beaconThread;
    private volatile DatagramSocket discSock;
    /** Extra addresses to send the "game here" shout to (used by tests). */
    public final List<InetAddress> extraBeaconTargets = Collections.synchronizedList(new ArrayList<>());
    public int udpPort = UDP_PORT;
    /** A phone that connects must say something within this time, or it is dropped (ms). */
    public int helloTimeoutMs = 15000;

    public LanCore(Listener listener) { this.listener = listener; }

    /** One connection, with its own reader and writer threads so the game never waits on the network. */
    private class Conn {
        final Socket socket; final int id; final InputStream in;
        /** A browser (WebSocket messages) instead of a phone with the app (lines of text). */
        final boolean web;
        final LinkedBlockingQueue<Object> queue = new LinkedBlockingQueue<>();
        volatile boolean open = true;

        Conn(Socket socket, int id, InputStream in, boolean web) { this.socket = socket; this.id = id; this.in = in; this.web = web; }

        void start() {
            Thread w = new Thread(() -> {
                try (BufferedOutputStream out = new BufferedOutputStream(socket.getOutputStream(), 16384)) {
                    while (open) {
                        Object m = queue.take();
                        if (STOP.equals(m)) break;
                        if (m instanceof byte[]) LanWeb.writeFrame(out, LanWeb.PONG, (byte[]) m);
                        else if (web) LanWeb.writeFrame(out, LanWeb.TEXT, ((String) m).getBytes(StandardCharsets.UTF_8));
                        else { out.write(((String) m).getBytes(StandardCharsets.UTF_8)); out.write('\n'); }
                        if (queue.isEmpty()) out.flush();
                    }
                } catch (Throwable ignored) { // never let a network problem close the app
                } finally { close(); }
            }, "bb-write-" + id);
            w.setDaemon(true); w.start();
            Thread r = new Thread(() -> {
                try {
                    boolean first = true;
                    String line;
                    BufferedReader lines = web ? null : new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
                    StringBuilder sb = new StringBuilder();
                    while (open && (line = web ? LanWeb.readMessage(in, MAX_LINE, this::pong) : readLimited(lines, sb)) != null) {
                        if (first) { first = false; socket.setSoTimeout(0); }
                        if (!line.isEmpty()) listener.onMessage(this == hostConn ? 0 : id, line);
                    }
                } catch (Throwable ignored) { // too long, too slow or broken: drop this phone, never close the app
                } finally { close(); }
            }, "bb-read-" + id);
            r.setDaemon(true); r.start();
        }

        void send(String line) { put(line); }
        private void pong(byte[] data) { put(data); }

        private void put(Object m) {
            if (!open) return;
            if (queue.size() >= MAX_QUEUE) { close(); return; } // this phone stopped reading
            queue.offer(m);
        }

        void close() {
            synchronized (this) { if (!open) return; open = false; }
            queue.offer(STOP);
            try { socket.close(); } catch (IOException ignored) { }
            if (this == hostConn) { hostConn = null; listener.onClosed(); }
            else if (peers.remove(id) != null) listener.onPeer(id, false);
        }
    }

    /** Reads one line, like readLine, but gives up on a line longer than MAX_LINE instead of filling the memory. */
    static String readLimited(BufferedReader in, StringBuilder sb) throws IOException {
        sb.setLength(0);
        int c;
        while ((c = in.read()) != -1) {
            if (c == '\n') break;
            if (c == '\r') continue;
            if (sb.length() >= MAX_LINE) throw new IOException("message too long");
            sb.append((char) c);
        }
        if (c == -1 && sb.length() == 0) return null;
        return sb.toString();
    }

    // ---------- hosting ----------

    public synchronized void startHost(int port) throws IOException {
        if (server != null && !server.isClosed()) return;
        ServerSocket ss = new ServerSocket();
        ss.setReuseAddress(true);
        ss.bind(new InetSocketAddress(port));
        server = ss;
        Thread t = new Thread(() -> {
            while (!ss.isClosed()) {
                try {
                    Socket s = ss.accept();
                    if (ss.isClosed()) { try { s.close(); } catch (IOException ignored) { } break; } // came in just as the host stopped
                    if (peers.size() >= MAX_PEERS || greeting.size() >= MAX_GREETING) { try { s.close(); } catch (IOException ignored) { } continue; }
                    greet(ss, s);
                } catch (Throwable e) {
                    if (ss.isClosed()) break;
                }
            }
        }, "bb-accept");
        t.setDaemon(true); t.start();
    }

    /** Finds out who is calling: the app's messages start with "{", a browser's requests with "GET". Anything else is hung up on. */
    private void greet(ServerSocket ss, Socket s) {
        greeting.add(s);
        Thread t = new Thread(() -> {
            Conn c = null;
            try {
                s.setTcpNoDelay(true);
                s.setKeepAlive(true);
                s.setSoTimeout(helloTimeoutMs);
                BufferedInputStream in = new BufferedInputStream(s.getInputStream(), 16384);
                in.mark(1);
                int b = in.read();
                in.reset();
                boolean web = b == 'G' || b == 'H';
                String info = beaconInfo;
                String page = info != null && info.contains("\"k\":\"sorok\"") ? "sorok.html?wifi=1" : "index.html?wifi=1"; // the game that is being hosted
                if (b == '{' || (web && LanWeb.answer(in, s.getOutputStream(), files, page, helloTimeoutMs))) c = addPeer(ss, s, in, web);
            } catch (Throwable ignored) { // never let a stranger's connection close the app
            } finally {
                greeting.remove(s);
                if (c == null) try { s.close(); } catch (IOException ignored) { }
            }
            if (c != null) { listener.onPeer(c.id, true); c.start(); }
        }, "bb-greet");
        t.setDaemon(true); t.start();
    }

    private synchronized Conn addPeer(ServerSocket ss, Socket s, InputStream in, boolean web) {
        if (server != ss || ss.isClosed() || peers.size() >= MAX_PEERS) return null;
        Conn c = new Conn(s, nextId++, in, web);
        peers.put(c.id, c);
        return c;
    }

    /** Start (or update) the once-a-second "a game is here" shout. Null stops it. */
    public synchronized void setBeacon(String info) {
        beaconInfo = info;
        if (info == null || beaconThread != null) return;
        Thread t = new Thread(() -> {
            try (DatagramSocket ds = new DatagramSocket()) {
                ds.setBroadcast(true);
                while (beaconInfo != null && server != null && !server.isClosed()) {
                    byte[] data = (BEACON + beaconInfo).getBytes(StandardCharsets.UTF_8);
                    for (InetAddress a : beaconTargets()) {
                        try { ds.send(new DatagramPacket(data, data.length, a, udpPort)); } catch (IOException ignored) { }
                    }
                    Thread.sleep(1000);
                }
            } catch (Exception ignored) {
            } finally { synchronized (LanCore.this) { beaconThread = null; } }
        }, "bb-beacon");
        t.setDaemon(true);
        beaconThread = t;
        t.start();
    }

    private List<InetAddress> beaconTargets() {
        Set<InetAddress> out = new LinkedHashSet<>();
        try {
            for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!ni.isUp() || ni.isLoopback()) continue;
                for (InterfaceAddress ia : ni.getInterfaceAddresses()) if (ia.getBroadcast() != null) out.add(ia.getBroadcast());
            }
        } catch (Exception ignored) { }
        try { out.add(InetAddress.getByName("255.255.255.255")); } catch (Exception ignored) { }
        synchronized (extraBeaconTargets) { out.addAll(extraBeaconTargets); }
        return new ArrayList<>(out);
    }

    public int peerCount() { return peers.size(); }

    // ---------- finding games ----------

    public synchronized void startDiscovery() {
        if (discSock != null) return;
        try {
            DatagramSocket ds = new DatagramSocket(null);
            ds.setReuseAddress(true);
            ds.setBroadcast(true);
            ds.bind(new InetSocketAddress(udpPort));
            discSock = ds;
            Thread t = new Thread(() -> {
                byte[] buf = new byte[2048];
                while (!ds.isClosed()) {
                    try {
                        DatagramPacket p = new DatagramPacket(buf, buf.length);
                        ds.receive(p);
                        String msg = new String(p.getData(), 0, p.getLength(), StandardCharsets.UTF_8);
                        if (msg.startsWith(BEACON)) listener.onFound(p.getAddress().getHostAddress(), msg.substring(BEACON.length()));
                    } catch (Throwable e) {
                        if (ds.isClosed()) break;
                    }
                }
            }, "bb-discover");
            t.setDaemon(true); t.start();
        } catch (IOException ignored) { }
    }

    public synchronized void stopDiscovery() {
        if (discSock != null) { discSock.close(); discSock = null; }
    }

    // ---------- joining ----------

    public void join(String ip, int port, Done done) {
        Thread t = new Thread(() -> {
            try {
                Conn old = hostConn;
                if (old != null) old.close();
                Socket s = new Socket();
                s.connect(new InetSocketAddress(ip, port), 5000);
                s.setTcpNoDelay(true);
                s.setKeepAlive(true);
                Conn c = new Conn(s, 0, new BufferedInputStream(s.getInputStream(), 16384), false);
                hostConn = c;
                c.start();
                done.done(null);
            } catch (Exception e) {
                done.done(e.getMessage() == null ? "could not connect" : e.getMessage());
            }
        }, "bb-join");
        t.setDaemon(true); t.start();
    }

    // ---------- sending ----------

    /** to = -1: every friend (host); 0: the host (joined phone); other: one friend. */
    public void send(int to, String line) {
        if (line == null || line.indexOf('\n') >= 0) return;
        if (to == 0) { Conn h = hostConn; if (h != null) h.send(line); return; }
        if (to == -1) { for (Conn c : peers.values()) c.send(line); return; }
        Conn c = peers.get(to);
        if (c != null) c.send(line);
    }

    public void kick(int id) { Conn c = peers.get(id); if (c != null) c.close(); }

    /** Close everything: stop hosting, leave the game, stop listening. */
    public synchronized void stopAll() {
        beaconInfo = null;
        stopDiscovery();
        ServerSocket ss = server; server = null;
        if (ss != null) try { ss.close(); } catch (IOException ignored) { }
        for (Socket s : greeting) try { s.close(); } catch (IOException ignored) { }
        for (Conn c : new ArrayList<>(peers.values())) c.close();
        peers.clear();
        Conn h = hostConn;
        if (h != null) { hostConn = null; h.open = false; h.queue.offer(STOP); try { h.socket.close(); } catch (IOException ignored) { } }
    }

    /** This phone's Wi-Fi addresses, to show on the host's screen: Wi-Fi and hotspot first, never the mobile-data ones. */
    public static List<String> localIps() {
        List<String> wifi = new ArrayList<>(), other = new ArrayList<>();
        try {
            for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!ni.isUp() || ni.isLoopback()) continue;
                String name = ni.getName();
                if (!isLocalNetwork(name)) continue;
                for (InetAddress a : Collections.list(ni.getInetAddresses())) {
                    if (a instanceof Inet4Address && a.isSiteLocalAddress()) (name.matches("(s?wlan|ap|softap|swlan).*") ? wifi : other).add(a.getHostAddress());
                }
            }
        } catch (Exception ignored) { }
        wifi.addAll(other);
        return wifi;
    }

    /** False for mobile data and VPN links: friends at home can't reach this phone through those. */
    static boolean isLocalNetwork(String name) { return name != null && !name.matches("(v4-)?(rmnet|ccmni|pdp|ppp|tun|clat|dummy|seth|cc2mni).*"); }
}
