package net.minecraft.network.protocol;

import java.io.IOException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.PacketListener;

public interface Packet<T extends PacketListener> {
    void read(FriendlyByteBuf friendlyByteBuf) throws IOException;

    /**
     * Writes the raw packet data to the data stream.
     */
    void write(FriendlyByteBuf buffer) throws IOException;

    /**
     * Passes this Packet on to the PacketListener for processing.
     */
    void handle(T handler);

    /**
     * Whether decoding errors will be ignored for this packet.
     */
    default boolean isSkippable() {
        return false;
    }
}

