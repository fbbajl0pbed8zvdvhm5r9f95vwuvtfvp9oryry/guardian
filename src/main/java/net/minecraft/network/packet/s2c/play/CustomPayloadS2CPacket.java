package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.resource.Identifier;

public class CustomPayloadS2CPacket implements Packet<ClientPlayPacketHandler> {
    public static final Identifier TRADER_LIST = new Identifier("minecraft:trader_list");
    public static final Identifier BRAND = new Identifier("minecraft:brand");
    public static final Identifier BOOK_OPEN = new Identifier("minecraft:book_open");
    public static final Identifier DEBUG_PATH = new Identifier("minecraft:debug/path");
    public static final Identifier DEBUG_NEIGHBORS_UPDATE = new Identifier("minecraft:debug/neighbors_update");
    public static final Identifier DEBUG_CAVES = new Identifier("minecraft:debug/caves");
    public static final Identifier DEBUG_STRUCTURES = new Identifier("minecraft:debug/structures");
    public static final Identifier DEBUG_WORLDGEN_ATTEMPT = new Identifier("minecraft:debug/worldgen_attempt");
    private Identifier channel;
    private PacketByteBuf data;

    public CustomPayloadS2CPacket() {
    }

    public CustomPayloadS2CPacket(Identifier identifier, PacketByteBuf packetByteBuf) {
        this.channel = identifier;
        this.data = packetByteBuf;
        if (packetByteBuf.writerIndex() > 1048576) {
            throw new IllegalArgumentException("Payload may not be larger than 1048576 bytes");
        }
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.channel = packetByteBuf.readIdentifier();
        int i = packetByteBuf.readableBytes();
        if (i >= 0 && i <= 1048576) {
            this.data = new PacketByteBuf(packetByteBuf.readBytes(i));
        } else {
            throw new IOException("Payload may not be larger than 1048576 bytes");
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeIdentifier(this.channel);
        packetByteBuf.writeBytes(this.data.copy());
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleCustomPayload(this);
    }

    @Environment(EnvType.CLIENT)
    public Identifier getChannel() {
        return this.channel;
    }

    @Environment(EnvType.CLIENT)
    public PacketByteBuf getData() {
        return new PacketByteBuf(this.data.copy());
    }
}

