package net.minecraft;

import io.netty.buffer.ByteBuf;
import java.util.function.Function;
import net.minecraft.network.NetworkState;
import net.minecraft.network.listener.PacketListener;

public interface class_10947<T extends PacketListener, B extends ByteBuf, C> extends class_9127$class_10940 {
    NetworkState<T> method_68875(Function<ByteBuf, B> function, C object);
}

