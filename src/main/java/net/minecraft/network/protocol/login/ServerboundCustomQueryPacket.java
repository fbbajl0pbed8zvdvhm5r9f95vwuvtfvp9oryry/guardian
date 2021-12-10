package net.minecraft.network.protocol.login;

import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ServerboundCustomQueryPacket implements Packet<ServerLoginPacketListener> {
    private static final int MAX_PAYLOAD_SIZE = 1048576;
    private final int transactionId;
    @Nullable
    private final FriendlyByteBuf data;

    public ServerboundCustomQueryPacket(int transactionId, @Nullable FriendlyByteBuf data) {
        this.transactionId = transactionId;
        this.data = data;
    }

    public ServerboundCustomQueryPacket(FriendlyByteBuf buffer) {
        this.transactionId = buffer.readVarInt();
        if (buffer.readBoolean()) {
            int i = buffer.readableBytes();
            if (i < 0 || i > 1048576) {
                throw new IllegalArgumentException("Payload may not be larger than 1048576 bytes");
            }

            this.data = new FriendlyByteBuf(buffer.readBytes(i));
        } else {
            this.data = null;
        }
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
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

    public int getTransactionId() {
        return this.transactionId;
    }

    @Nullable
    public FriendlyByteBuf getData() {
        return this.data;
    }
}

