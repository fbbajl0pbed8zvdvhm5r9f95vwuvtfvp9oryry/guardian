package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;

public class ClientboundTabListPacket implements Packet<ClientGamePacketListener> {
    private Component header;
    private Component footer;

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.header = friendlyByteBuf.readComponent();
        this.footer = friendlyByteBuf.readComponent();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeComponent(this.header);
        buffer.writeComponent(this.footer);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleTabListCustomisation(this);
    }

    @Environment(EnvType.CLIENT)
    public Component getHeader() {
        return this.header;
    }

    @Environment(EnvType.CLIENT)
    public Component getFooter() {
        return this.footer;
    }
}

