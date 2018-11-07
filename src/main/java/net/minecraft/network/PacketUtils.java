package net.minecraft.network;

import net.minecraft.network.handler.PacketHandler;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.BlockableEventLoop;

public class PacketUtils {
    public static <T extends PacketHandler> void m_36694669(Packet<T> packet, T packetHandler, ServerWorld serverWorld) throws DifferentThreadException {
        ensureOnSameThread(packet, packetHandler, serverWorld.getServer());
    }

    public static <T extends PacketHandler> void ensureOnSameThread(Packet<T> packet, T packetHandler, BlockableEventLoop<?> blockableEventLoop) throws DifferentThreadException {
        if (!blockableEventLoop.isOnSameThread()) {
            blockableEventLoop.submitAsync(() -> packet.handle(packetHandler));
            throw DifferentThreadException.INSTANCE;
        }
    }
}

