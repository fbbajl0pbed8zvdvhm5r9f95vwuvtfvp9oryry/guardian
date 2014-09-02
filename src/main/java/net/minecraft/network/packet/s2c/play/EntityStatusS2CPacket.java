package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.world.World;

public class EntityStatusS2CPacket implements Packet {
    private int id;
    private byte status;

    public EntityStatusS2CPacket() {
    }

    public EntityStatusS2CPacket(Entity var1, byte var2) {
        this.id = var1.getEntityId();
        this.status = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readInt();
        this.status = var1.readByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.id);
        var1.writeByte(this.status);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onEntityStatus(this);
    }

    @Environment(EnvType.CLIENT)
    public Entity getEntity(World var1) {
        return var1.getEntityById(this.id);
    }

    @Environment(EnvType.CLIENT)
    public byte getStatus() {
        return this.status;
    }
}

