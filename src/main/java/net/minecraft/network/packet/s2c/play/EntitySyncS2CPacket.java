package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.World;

public class EntitySyncS2CPacket implements Packet {
    private int id;
    private NbtCompound nbt;

    public EntitySyncS2CPacket() {
    }

    public EntitySyncS2CPacket(int var1, NbtCompound var2) {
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

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleEntitySync(this);
    }

    @Environment(EnvType.CLIENT)
    public NbtCompound getNbt() {
        return this.nbt;
    }

    @Environment(EnvType.CLIENT)
    public Entity getEntity(World var1) {
        return var1.getEntity(this.id);
    }
}

