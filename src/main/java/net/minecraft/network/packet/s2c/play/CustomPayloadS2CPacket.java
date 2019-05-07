package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.resource.Identifier;

public class CustomPayloadS2CPacket implements Packet<ClientPlayPacketHandler> {
    public static final Identifier BRAND = new Identifier("brand");
    public static final Identifier DEBUG_PATH = new Identifier("debug/path");
    public static final Identifier DEBUG_NEIGHBORS_UPDATE = new Identifier("debug/neighbors_update");
    public static final Identifier DEBUG_CAVES = new Identifier("debug/caves");
    public static final Identifier DEBUG_STRUCTURES = new Identifier("debug/structures");
    public static final Identifier DEBUG_WORLDGEN_ATTEMPT = new Identifier("debug/worldgen_attempt");
    public static final Identifier f_40464889 = new Identifier("debug/poi_ticket_count");
    public static final Identifier f_81856716 = new Identifier("debug/poi_added");
    public static final Identifier f_58926586 = new Identifier("debug/poi_removed");
    public static final Identifier f_21380044 = new Identifier("debug/village_sections");
    public static final Identifier f_68345230 = new Identifier("debug/goal_selector");
    public static final Identifier f_08572583 = new Identifier("debug/brain");
    public static final Identifier f_33343712 = new Identifier("debug/raids");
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

