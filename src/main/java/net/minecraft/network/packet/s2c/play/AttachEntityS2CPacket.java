package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class AttachEntityS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int id;
    private int leashHolderId;

    public AttachEntityS2CPacket() {
    }

    public AttachEntityS2CPacket(Entity entity, @Nullable Entity entity2) {
        this.id = entity.getNetworkId();
        this.leashHolderId = entity2 != null ? entity2.getNetworkId() : -1;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readInt();
        this.leashHolderId = packetByteBuf.readInt();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeInt(this.id);
        packetByteBuf.writeInt(this.leashHolderId);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleAttachEntity(this);
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public int getLeashHolderId() {
        return this.leashHolderId;
    }
}

