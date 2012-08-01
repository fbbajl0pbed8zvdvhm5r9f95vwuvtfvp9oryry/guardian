package net.minecraft.network.packet;

import java.util.HashMap;
import java.util.Map;

public class PacketTracker {
    public static boolean dewit = true;
    private static final Map COUNT = new HashMap();
    private static final Map SIZE = new HashMap();
    private static final Object LOCK = new Object();

    public static void update(int var0, long var1) {
        if (dewit) {
            synchronized (LOCK) {
                if (COUNT.containsKey(var0)) {
                    COUNT.put(var0, (Long)COUNT.get(var0) + 1L);
                    SIZE.put(var0, (Long)SIZE.get(var0) + var1);
                } else {
                    COUNT.put(var0, 1L);
                    SIZE.put(var0, var1);
                }
            }
        }
    }
}

