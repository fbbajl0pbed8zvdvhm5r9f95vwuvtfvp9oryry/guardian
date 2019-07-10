package net.minecraft.network;

import net.minecraft.network.handler.PacketHandler;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.BlockableEventLoop;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PacketUtils {
    private static final Logger f_89912907 = LogManager.getLogger();

    public static <T extends PacketHandler> void m_36694669(Packet<T> packet, T packetHandler, ServerWorld serverWorld) throws DifferentThreadException {
        ensureOnSameThread(packet, packetHandler, serverWorld.getServer());
    }

    public static <T extends PacketHandler> void ensureOnSameThread(Packet<T> packet, T packetHandler, BlockableEventLoop<?> blockableEventLoop) throws DifferentThreadException {
        if (!blockableEventLoop.isOnSameThread()) {
            blockableEventLoop.execute(() -> {
                if (packetHandler.getConnection().isConnected()) {
                    packet.handle(packetHandler);
                } else {
                    f_89912907.debug("Ignoring packet due to disconnection: " + packet);
                }
            });
            throw DifferentThreadException.INSTANCE;
        }
    }
}

