package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ServerboundRenameItemPacket implements Packet<ServerGamePacketListener> {
    private final String name;

    public ServerboundRenameItemPacket(String name) {
        this.name = name;
    }

    public ServerboundRenameItemPacket(FriendlyByteBuf buffer) {
        this.name = buffer.readUtf();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeUtf(this.name);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ServerGamePacketListener handler) {
        handler.handleRenameItem(this);
    }

    public String getName() {
        return this.name;
    }
}

