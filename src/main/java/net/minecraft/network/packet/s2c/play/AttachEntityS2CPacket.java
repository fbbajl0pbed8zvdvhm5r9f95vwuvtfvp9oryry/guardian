package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class AttachEntityS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int type;
    private int id;
    private int attachedId;

    public AttachEntityS2CPacket() {
    }

    public AttachEntityS2CPacket(int i, Entity entity, Entity entity2) {
        this.type = i;
        this.id = entity.getNetworkId();
        this.attachedId = entity2 != null ? entity2.getNetworkId() : -1;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readInt();
        this.attachedId = packetByteBuf.readInt();
        this.type = packetByteBuf.readUnsignedByte();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeInt(this.id);
        packetByteBuf.writeInt(this.attachedId);
        packetByteBuf.writeByte(this.type);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleAttachEntity(this);
    }

    @Environment(EnvType.CLIENT)
    public int getType() {
        return this.type;
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public int getAttachedId() {
        return this.attachedId;
    }
}

