package net.minecraft;

import com.google.common.collect.Queues;
import com.mojang.logging.LogUtils;
import java.util.Queue;
import java.util.concurrent.RejectedExecutionException;
import net.minecraft.network.NetworkThreadUtils;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.crash.CrashException;
import org.slf4j.Logger;

public class class_11980 implements AutoCloseable {
    static final Logger field_62767 = LogUtils.getLogger();
    private final Queue<class_11980.class_11981<?>> field_62768 = Queues.newConcurrentLinkedQueue();
    private final Thread field_62769;
    private boolean field_62770;

    public class_11980(Thread thread) {
        this.field_62769 = thread;
    }

    public boolean method_74447() {
        return Thread.currentThread() == this.field_62769;
    }

    public <T extends PacketListener> void method_74448(T packetListener, Packet<T> packet) {
        if (this.field_62770) {
            throw new RejectedExecutionException("Server already shutting down");
        }

        this.field_62768.add(new class_11980.class_11981<>(packetListener, packet));
    }

    public void method_74449() {
        if (!this.field_62770) {
            while (!this.field_62768.isEmpty()) {
                this.field_62768.poll().method_74450();
            }
        }
    }

    @Override
    public void close() {
        this.field_62770 = true;
    }

    record class_11981<T extends PacketListener>(T listener, Packet<T> packet) {
        public void method_74450() {
            if (this.listener.accepts(this.packet)) {
                try {
                    this.packet.apply(this.listener);
                } catch (Exception exception) {
                    if (exception instanceof CrashException crashException && crashException.getCause() instanceof OutOfMemoryError) {
                        throw NetworkThreadUtils.createCrashException(exception, this.packet, this.listener);
                    }

                    this.listener.onPacketException(this.packet, exception);
                }
            } else {
                class_11980.field_62767.debug("Ignoring packet due to disconnection: {}", this.packet);
            }
        }
    }
}

