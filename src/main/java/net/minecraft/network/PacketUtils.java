package net.minecraft.network;

import net.minecraft.network.handler.PacketHandler;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.BlockableEventLoop;

public class PacketUtils {
    public static <T extends PacketHandler> void ensureOnSameThread(Packet<T> packet, T packetHandler, BlockableEventLoop blockableEventLoop) throws DifferentThreadException {
        if (!blockableEventLoop.isOnSameThread()) {
            blockableEventLoop.executeTask(() -> packet.handle(packetHandler));
            throw DifferentThreadException.INSTANCE;
        }
    }
}

