package net.minecraft.network;

import net.minecraft.network.handler.PacketHandler;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.BlockableEventLoop;

public class PacketUtils {
    public static <T extends PacketHandler> void ensureOnSameThread(final Packet<T> packet, final T packetHandler, BlockableEventLoop blockableEventLoop) throws DifferentThreadException {
        if (!blockableEventLoop.isOnSameThread()) {
            blockableEventLoop.executeTask(new Runnable() {
                @Override
                public void run() {
                    packet.handle(packetHandler);
                }
            });
            throw DifferentThreadException.INSTANCE;
        }
    }
}

