package net.minecraft.network.protocol.game;

import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.network.chat.numbers.NumberFormatTypes;
import net.minecraft.network.protocol.Packet;

public record ClientboundSetScorePacket(String owner, String objectiveName, int score, @Nullable Component display, @Nullable NumberFormat numberFormat)
    implements Packet<ClientGamePacketListener> {
    public ClientboundSetScorePacket(FriendlyByteBuf buffer) {
        this(
            buffer.readUtf(),
            buffer.readUtf(),
            buffer.readVarInt(),
            buffer.readNullable(FriendlyByteBuf::readComponentTrusted),
            buffer.readNullable(NumberFormatTypes::readFromStream)
        );
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeUtf(this.owner);
        buffer.writeUtf(this.objectiveName);
        buffer.writeVarInt(this.score);
        buffer.writeNullable(this.display, FriendlyByteBuf::writeComponent);
        buffer.writeNullable(this.numberFormat, NumberFormatTypes::writeToStream);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleSetScore(this);
    }
}

