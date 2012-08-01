package net.minecraft.util;

import java.util.HashMap;
import java.util.Map;

public class PacketData {
    public static boolean recording = true;
    private static final Map PACKETS_RECEIVED = new HashMap();
    private static final Map BYTES_RECEIVED = new HashMap();
    private static final Object LOCK = new Object();

    public static void registerData(int var0, long var1) {
        if (recording) {
            synchronized (LOCK) {
                if (PACKETS_RECEIVED.containsKey(var0)) {
                    PACKETS_RECEIVED.put(var0, (Long)PACKETS_RECEIVED.get(var0) + 1L);
                    BYTES_RECEIVED.put(var0, (Long)BYTES_RECEIVED.get(var0) + var1);
                } else {
                    PACKETS_RECEIVED.put(var0, 1L);
                    BYTES_RECEIVED.put(var0, var1);
                }
            }
        }
    }
}

