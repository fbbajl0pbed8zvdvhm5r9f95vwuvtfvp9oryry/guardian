package net.minecraft.network;

import net.minecraft.network.listener.PacketListener;
import net.minecraft.util.ThreadExecutor;

public class NetworkThreadUtils {
    public static <T extends PacketListener> void forceMainThread(final Packet<T> packet, final T listener, ThreadExecutor executor) throws OffThreadException {
        if (!executor.isOnThread()) {
            executor.submit(new Runnable() {
                @Override
                public void run() {
                    packet.apply(listener);
                }
            });
            throw OffThreadException.INSTANCE;
        }
    }
}

