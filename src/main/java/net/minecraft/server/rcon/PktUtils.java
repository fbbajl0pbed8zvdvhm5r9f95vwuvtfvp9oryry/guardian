package net.minecraft.server.rcon;

import java.nio.charset.StandardCharsets;

public class PktUtils {
    public static final int MAX_PACKET_SIZE = 1460;
    public static final char[] HEX_CHAR = new char[]{'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'};

    /**
     * Read a null-terminated string from the given byte array
     */
    public static String stringFromByteArray(byte[] bs, int i, int j) {
        int k = j - 1;
        int l = i > k ? k : i;

        while (0 != bs[l] && l < k) {
            l++;
        }

        return new String(bs, i, l - i, StandardCharsets.UTF_8);
    }

    /**
     * Read 4 bytes from the
     */
    public static int intFromByteArray(byte[] bs, int i) {
        return intFromByteArray(bs, i, bs.length);
    }

    /**
     * Read 4 bytes from the given array in little-endian format and return them as an int
     */
    public static int intFromByteArray(byte[] bs, int i, int j) {
        return 0 > j - i - 4 ? 0 : bs[i + 3] << 24 | (bs[i + 2] & 0xFF) << 16 | (bs[i + 1] & 0xFF) << 8 | bs[i] & 0xFF;
    }

    /**
     * Read 4 bytes from the given array in big-endian format and return them as an int
     */
    public static int intFromNetworkByteArray(byte[] bs, int i, int j) {
        return 0 > j - i - 4 ? 0 : bs[i] << 24 | (bs[i + 1] & 0xFF) << 16 | (bs[i + 2] & 0xFF) << 8 | bs[i + 3] & 0xFF;
    }

    /**
     * Returns a String representation of the byte in hexadecimal format
     */
    public static String toHexString(byte input) {
        return "" + HEX_CHAR[(input & 240) >>> 4] + HEX_CHAR[input & 15];
    }
}

