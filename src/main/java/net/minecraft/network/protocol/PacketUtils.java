package net.minecraft.network.protocol;

import com.mojang.logging.LogUtils;
import net.minecraft.ReportedException;
import net.minecraft.network.PacketListener;
import net.minecraft.server.RunningOnDifferentThreadException;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.thread.BlockableEventLoop;
import org.slf4j.Logger;

public class PacketUtils {
    private static final Logger LOGGER = LogUtils.getLogger();

    public static <T extends PacketListener> void ensureRunningOnSameThread(Packet<T> packet, T packetListener, ServerLevel serverLevel) throws RunningOnDifferentThreadException {
        ensureRunningOnSameThread(packet, packetListener, (BlockableEventLoop)serverLevel.getServer());
    }

    public static <T extends PacketListener> void ensureRunningOnSameThread(Packet<T> packet, T packetListener, BlockableEventLoop<?> blockableEventLoop) throws RunningOnDifferentThreadException {
        if (!blockableEventLoop.isSameThread()) {
            blockableEventLoop.executeIfPossible(() -> {
                if (packetListener.shouldHandleMessage(packet)) {
                    try {
                        packet.handle(packetListener);
                    } catch (Exception var4) {
                        if (var4 instanceof ReportedException) {
                            ReportedException reportedException = (ReportedException)var4;
                            if (reportedException.getCause() instanceof OutOfMemoryError) {
                                throw var4;
                            }
                        }

                        if (!packetListener.shouldPropagateHandlingExceptions()) {
                            LOGGER.error((String)"Failed to handle packet {}, suppressing error", (Object)packet, (Object)var4);
                            return;
                        }

                        throw var4;
                    }
                } else {
                    LOGGER.debug((String)"Ignoring packet due to disconnection: {}", (Object)packet);
                }

            });
            throw RunningOnDifferentThreadException.RUNNING_ON_DIFFERENT_THREAD;
        }
    }
}

