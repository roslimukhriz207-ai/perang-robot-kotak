package io.github.roslimukhriz207ai.blockbattle;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Lets a friend play in a web browser on the same Wi-Fi without the app and without internet: the phone that hosts a game also
 * hands out the game's own files (http://this-phone:47800), and the browser then talks to it over a WebSocket.
 * The browser always gets the same version of the game as the host. Plain Java, so it can be tested off the phone.
 */
final class LanWeb {
    private LanWeb() { }

    /** Opens one of the game's own files, like "index.html" or "icons/icon-192.png"; throws when there is no such file. */
    public interface Files { InputStream open(String path) throws IOException; }

    private static final int MAX_HEAD = 16384;
    private static final Pattern PATH = Pattern.compile("[A-Za-z0-9][A-Za-z0-9._-]*(/[A-Za-z0-9][A-Za-z0-9._-]*)*");
    // only a plain number address: a web site can't point its own name at this phone and pretend to be the game
    private static final Pattern HOST = Pattern.compile("\\d{1,3}(\\.\\d{1,3}){3}(:\\d{1,5})?");
    private static final String WS_GUID = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11";

    /** Answers one browser request. True: it became a WebSocket, so the connection stays open for the game. */
    static boolean answer(InputStream in, OutputStream out, Files files, String startPage, int timeLimitMs) throws IOException {
        long end = System.nanoTime() + timeLimitMs * 1_000_000L;
        StringBuilder head = new StringBuilder();
        while (head.length() < 4 || !head.substring(head.length() - 4).equals("\r\n\r\n")) {
            int c = in.read();
            if (c < 0) return false;
            if (head.length() >= MAX_HEAD || System.nanoTime() > end) return false;
            head.append((char) c);
        }
        String[] lines = head.toString().split("\r\n");
        String[] req = lines[0].split(" ");
        if (req.length != 3 || !(req[0].equals("GET") || req[0].equals("HEAD"))) { reply(out, "405 Method Not Allowed", null, null); return false; }
        Map<String, String> h = new HashMap<>();
        for (int i = 1; i < lines.length; i++) {
            int k = lines[i].indexOf(':');
            if (k > 0) h.put(lines[i].substring(0, k).trim().toLowerCase(Locale.ROOT), lines[i].substring(k + 1).trim());
        }
        String host = h.get("host");
        if (host == null || !HOST.matcher(host).matches()) { reply(out, "403 Forbidden", null, null); return false; }
        String path = req[1];
        int q = path.indexOf('?');
        if (q >= 0) path = path.substring(0, q);
        if (path.equals("/ws")) return webSocket(out, h, host);
        if (path.equals("/")) { reply(out, "302 Found", "Location: /" + startPage + "\r\n", null); return false; }
        path = path.substring(Math.min(1, path.length()));
        InputStream f = null;
        if (files != null && PATH.matcher(path).matches()) try { f = files.open(path); } catch (IOException ignored) { }
        if (f == null) { reply(out, "404 Not Found", null, null); return false; }
        try {
            ByteArrayOutputStream body = new ByteArrayOutputStream();
            byte[] buf = new byte[16384];
            for (int n; (n = f.read(buf)) > 0; ) body.write(buf, 0, n);
            byte[] data = body.toByteArray();
            head(out, "200 OK", "Content-Type: " + type(path) + "\r\n", data.length);
            if (req[0].equals("GET")) out.write(data);
            out.flush();
        } finally { f.close(); }
        return false;
    }

    private static boolean webSocket(OutputStream out, Map<String, String> h, String host) throws IOException {
        String key = h.get("sec-websocket-key"), up = h.get("upgrade"), origin = h.get("origin");
        if (key == null || up == null || !up.equalsIgnoreCase("websocket")) { reply(out, "400 Bad Request", null, null); return false; }
        if (!("http://" + host).equals(origin)) { reply(out, "403 Forbidden", null, null); return false; } // another web site
        String accept;
        try { accept = Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-1").digest((key + WS_GUID).getBytes(StandardCharsets.ISO_8859_1))); }
        catch (java.security.NoSuchAlgorithmException e) { throw new IOException(e); }
        out.write(("HTTP/1.1 101 Switching Protocols\r\nUpgrade: websocket\r\nConnection: Upgrade\r\nSec-WebSocket-Accept: " + accept + "\r\n\r\n").getBytes(StandardCharsets.ISO_8859_1));
        out.flush();
        return true;
    }

    private static void head(OutputStream out, String status, String extra, int length) throws IOException {
        out.write(("HTTP/1.1 " + status + "\r\n" + (extra == null ? "" : extra) + "Content-Length: " + length
            + "\r\nCache-Control: no-store\r\nX-Content-Type-Options: nosniff\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.ISO_8859_1));
    }

    private static void reply(OutputStream out, String status, String extra, String body) throws IOException {
        byte[] data = (body == null ? status : body).getBytes(StandardCharsets.UTF_8);
        head(out, status, (extra == null ? "" : extra) + "Content-Type: text/plain; charset=utf-8\r\n", data.length);
        out.write(data); out.flush();
    }

    private static String type(String path) {
        String e = path.substring(path.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        switch (e) {
            case "html": return "text/html; charset=utf-8";
            case "js": return "text/javascript; charset=utf-8";
            case "webmanifest": return "application/manifest+json";
            case "json": return "application/json";
            case "png": return "image/png";
            case "woff2": return "font/woff2";
            case "css": return "text/css; charset=utf-8";
            case "txt": return "text/plain; charset=utf-8";
            default: return "application/octet-stream";
        }
    }

    // ---------- WebSocket messages ----------

    static final int TEXT = 1, CLOSE = 8, PING = 9, PONG = 10;

    static void writeFrame(OutputStream out, int kind, byte[] data) throws IOException {
        out.write(0x80 | kind);
        int n = data.length;
        if (n < 126) out.write(n);
        else if (n < 65536) { out.write(126); out.write(n >> 8); out.write(n); }
        else { out.write(127); for (int s = 56; s >= 0; s -= 8) out.write((int) ((long) n >> s)); }
        out.write(data);
    }

    /** Gets a ping's contents, so the answer can go out through the connection's own writer. */
    interface Ping { void got(byte[] data); }

    /** The next whole message from a browser, or null when it closed the connection. Too long or wrong: IOException. */
    static String readMessage(InputStream in, int max, Ping ping) throws IOException {
        ByteArrayOutputStream msg = new ByteArrayOutputStream();
        boolean started = false;
        while (true) {
            int b0 = in.read();
            if (b0 < 0) return null;
            int b1 = need(in), kind = b0 & 15;
            if ((b0 & 0x70) != 0 || (b1 & 0x80) == 0) throw new IOException("bad frame"); // browsers always mask what they send
            long n = b1 & 0x7f;
            if (n == 126) n = (need(in) << 8) | need(in);
            else if (n == 127) { n = 0; for (int i = 0; i < 8; i++) n = (n << 8) | need(in); }
            if (n < 0 || n > max - msg.size() || (kind >= 8 && n > 125)) throw new IOException("message too long");
            byte[] mask = { (byte) need(in), (byte) need(in), (byte) need(in), (byte) need(in) };
            byte[] data = new byte[(int) n];
            for (int got = 0; got < data.length; ) { int r = in.read(data, got, data.length - got); if (r < 0) throw new IOException("cut off"); got += r; }
            for (int i = 0; i < data.length; i++) data[i] ^= mask[i & 3];
            if (kind == CLOSE) return null;
            if (kind == PING) { ping.got(data); continue; }
            if (kind == PONG) continue;
            if (kind == TEXT ? started : (kind != 0 || !started)) throw new IOException("bad frame");
            started = true; msg.write(data, 0, data.length);
            if ((b0 & 0x80) != 0) return new String(msg.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private static int need(InputStream in) throws IOException { int c = in.read(); if (c < 0) throw new IOException("cut off"); return c; }
}
