package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.world.World;

public class EntitySetHeadYawS2CPacket extends Packet {
    private int entity;
    private byte headYaw;

    public EntitySetHeadYawS2CPacket() {
    }

    public EntitySetHeadYawS2CPacket(Entity var1, byte var2) {
        this.entity = var1.getEntityId();
        this.headYaw = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.entity = var1.readInt();
        this.headYaw = var1.readByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.entity);
        var1.writeByte(this.headYaw);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onEntitySetHeadYaw(this);
    }

    @Override
    public String dataToString() {
        return String.format("id=%d, rot=%d", this.entity, this.headYaw);
    }

    @Environment(EnvType.CLIENT)
    public Entity getEntity(World var1) {
        return var1.getEntityById(this.entity);
    }

    @Environment(EnvType.CLIENT)
    public byte getHeadYaw() {
        return this.headYaw;
    }
}

