package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.world.World;

public class UpdateEntityNbtS2CPacket implements Packet {
    private int id;
    private NbtCompound nbt;

    public UpdateEntityNbtS2CPacket() {
    }

    public UpdateEntityNbtS2CPacket(int var1, NbtCompound var2) {
        this.id = var1;
        this.nbt = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readVarInt();
        this.nbt = var1.readNbtCompound();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
        var1.writeNbtCompound(this.nbt);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onUpdateEntityNbt(this);
    }

    @Environment(EnvType.CLIENT)
    public NbtCompound getNbt() {
        return this.nbt;
    }

    @Environment(EnvType.CLIENT)
    public Entity getEntity(World var1) {
        return var1.getEntityById(this.id);
    }
}

