package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class EntityAnimationS2CPacket extends Packet {
    private int id;
    private int animationId;

    public EntityAnimationS2CPacket() {
    }

    public EntityAnimationS2CPacket(Entity var1, int var2) {
        this.id = var1.getEntityId();
        this.animationId = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readVarInt();
        this.animationId = var1.readUnsignedByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
        var1.writeByte(this.animationId);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onEntityAnimation(this);
    }

    @Override
    public String dataToString() {
        return String.format("id=%d, type=%d", this.id, this.animationId);
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public int getAnimationId() {
        return this.animationId;
    }
}

