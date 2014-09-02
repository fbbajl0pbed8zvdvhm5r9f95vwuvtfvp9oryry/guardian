package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.world.World;

public class SetCameraEntityS2CPacket implements Packet {
    public int id;

    public SetCameraEntityS2CPacket() {
    }

    public SetCameraEntityS2CPacket(Entity var1) {
        this.id = var1.getEntityId();
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readVarInt();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onSetCameraEntity(this);
    }

    @Environment(EnvType.CLIENT)
    public Entity getEntity(World var1) {
        return var1.getEntityById(this.id);
    }
}

