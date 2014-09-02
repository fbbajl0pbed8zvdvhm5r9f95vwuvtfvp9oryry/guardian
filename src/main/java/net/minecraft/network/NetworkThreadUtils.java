package net.minecraft.network;

import net.minecraft.class_4898;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.util.ThreadExecutor;

public class NetworkThreadUtils {
    public static void forceMainThread(Packet var0, PacketListener var1, ThreadExecutor var2) {
        if (!var2.isOnThread()) {
            var2.submit(new class_4898(var0, var1));
            throw OffThreadException.INSTANCE;
        }
    }
}

