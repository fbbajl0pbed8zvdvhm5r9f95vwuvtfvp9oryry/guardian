package net.minecraft.network.protocol.common;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.custom.BrandPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.DiscardedPayload;
import net.minecraft.resources.ResourceLocation;

public record ServerboundCustomPayloadPacket(CustomPacketPayload payload) implements Packet<ServerCommonPacketListener> {
    private static final int MAX_PAYLOAD_SIZE = 32767;
    private static final Map<ResourceLocation, FriendlyByteBuf.Reader<? extends CustomPacketPayload>> KNOWN_TYPES = ImmutableMap.<ResourceLocation, FriendlyByteBuf.Reader<? extends CustomPacketPayload>>builder()
        .put(BrandPayload.ID, BrandPayload::new)
        .build();

    public ServerboundCustomPayloadPacket(FriendlyByteBuf buffer) {
        this(readPayload(buffer.readResourceLocation(), buffer));
    }

    private static CustomPacketPayload readPayload(ResourceLocation id, FriendlyByteBuf buffer) {
        FriendlyByteBuf.Reader<? extends CustomPacketPayload> reader = KNOWN_TYPES.get(id);
        return reader != null ? reader.apply(buffer) : readUnknownPayload(id, buffer);
    }

    private static DiscardedPayload readUnknownPayload(ResourceLocation id, FriendlyByteBuf buffer) {
        int i = buffer.readableBytes();
        if (i >= 0 && i <= 32767) {
            buffer.skipBytes(i);
            return new DiscardedPayload(id);
        } else {
            throw new IllegalArgumentException("Payload may not be larger than 32767 bytes");
        }
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeResourceLocation(this.payload.id());
        this.payload.write(buffer);
    }

    /**
     * Passes this Packet on to the PacketListener for processing.
     */
    public void handle(ServerCommonPacketListener handler) {
        handler.handleCustomPayload(this);
    }
}

