package net.minecraft.network.protocol.login;

import java.io.IOException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ServerboundCustomQueryPacket implements Packet<ServerLoginPacketListener> {
    private int transactionId;
    private FriendlyByteBuf data;

    public ServerboundCustomQueryPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ServerboundCustomQueryPacket(int transactionId, @Nullable FriendlyByteBuf data) {
        this.transactionId = transactionId;
        this.data = data;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.transactionId = friendlyByteBuf.readVarInt();
        if (friendlyByteBuf.readBoolean()) {
            int i = friendlyByteBuf.readableBytes();
            if (i < 0 || i > 1048576) {
                throw new IOException("Payload may not be larger than 1048576 bytes");
            }

            this.data = new FriendlyByteBuf(friendlyByteBuf.readBytes(i));
        } else {
            this.data = null;
        }
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeVarInt(this.transactionId);
        if (this.data != null) {
            buffer.writeBoolean(true);
            buffer.writeBytes(this.data.copy());
        } else {
            buffer.writeBoolean(false);
        }
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ServerLoginPacketListener handler) {
        handler.handleCustomQueryPacket(this);
    }
}

