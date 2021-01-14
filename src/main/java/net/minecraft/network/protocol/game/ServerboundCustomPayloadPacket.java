package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceLocation;

public class ServerboundCustomPayloadPacket implements Packet<ServerGamePacketListener> {
    public static final ResourceLocation BRAND = new ResourceLocation("brand");
    private ResourceLocation identifier;
    private FriendlyByteBuf data;

    public ServerboundCustomPayloadPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ServerboundCustomPayloadPacket(ResourceLocation identifier, FriendlyByteBuf data) {
        this.identifier = identifier;
        this.data = data;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.identifier = friendlyByteBuf.readResourceLocation();
        int i = friendlyByteBuf.readableBytes();
        if (i >= 0 && i <= 32767) {
            this.data = new FriendlyByteBuf(friendlyByteBuf.readBytes(i));
        } else {
            throw new IOException("Payload may not be larger than 32767 bytes");
        }
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeResourceLocation(this.identifier);
        buffer.writeBytes(this.data);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ServerGamePacketListener handler) {
        handler.handleCustomPayload(this);
        if (this.data != null) {
            this.data.release();
        }
    }
}

