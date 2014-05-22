package net.minecraft.network;

import net.minecraft.network.handler.PacketHandler;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.BlockableEventLoop;

public class PacketUtils {
    public static void ensureOnSameThread(Packet var0, PacketHandler var1, BlockableEventLoop var2) {
        if (!var2.isOnSameThread()) {
            var2.execute(new PacketUtils__6886754(var0, var1));
            throw DifferentThreadException.INSTANCE;
        }
    }
}

