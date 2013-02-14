package net.minecraft.network.packet;

import java.util.HashMap;
import java.util.Map;

public class PacketTracker {
    public static boolean dewit = true;
    private static final Map<Integer, Long> COUNT = new HashMap<>();
    private static final Map<Integer, Long> SIZE = new HashMap<>();
    private static final Object LOCK = new Object();

    public static void update(int var0, long var1) {
        if (dewit) {
            synchronized (LOCK) {
                if (COUNT.containsKey(var0)) {
                    COUNT.put(var0, COUNT.get(var0) + 1L);
                    SIZE.put(var0, SIZE.get(var0) + var1);
                } else {
                    COUNT.put(var0, 1L);
                    SIZE.put(var0, var1);
                }
            }
        }
    }
}

