package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class AttachEntityS2CPacket implements Packet {
    private int type;
    private int id;
    private int attachedId;

    public AttachEntityS2CPacket() {
    }

    public AttachEntityS2CPacket(int var1, Entity var2, Entity var3) {
        this.type = var1;
        this.id = var2.getNetworkId();
        this.attachedId = var3 != null ? var3.getNetworkId() : -1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readInt();
        this.attachedId = var1.readInt();
        this.type = var1.readUnsignedByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.id);
        var1.writeInt(this.attachedId);
        var1.writeByte(this.type);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleAttachEntity(this);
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

