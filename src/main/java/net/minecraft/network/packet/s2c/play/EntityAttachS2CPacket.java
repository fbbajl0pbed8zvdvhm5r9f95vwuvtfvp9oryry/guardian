package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class EntityAttachS2CPacket implements Packet {
    private int attachedId;
    private int id;
    private int holdingId;

    public EntityAttachS2CPacket() {
    }

    public EntityAttachS2CPacket(int var1, Entity var2, Entity var3) {
        this.attachedId = var1;
        this.id = var2.getEntityId();
        this.holdingId = var3 != null ? var3.getEntityId() : -1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readInt();
        this.holdingId = var1.readInt();
        this.attachedId = var1.readUnsignedByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.id);
        var1.writeInt(this.holdingId);
        var1.writeByte(this.attachedId);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onEntityAttach(this);
    }

    @Environment(EnvType.CLIENT)
    public int getAttachedEntityId() {
        return this.attachedId;
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public int getHoldingEntityId() {
        return this.holdingId;
    }
}

