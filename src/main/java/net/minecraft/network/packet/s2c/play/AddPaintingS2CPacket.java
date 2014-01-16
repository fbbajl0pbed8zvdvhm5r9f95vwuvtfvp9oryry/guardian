package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.entity.decoration.PaintingEntity__Motive;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class AddPaintingS2CPacket extends Packet {
    private int id;
    private int x;
    private int y;
    private int z;
    private int facing;
    private String motive;

    public AddPaintingS2CPacket() {
    }

    public AddPaintingS2CPacket(PaintingEntity var1) {
        this.id = var1.getNetworkId();
        this.x = var1.blockX;
        this.y = var1.blockY;
        this.z = var1.blockZ;
        this.facing = var1.dir.getIdHorizontal();
        this.motive = var1.motive.name;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readVarInt();
        this.motive = var1.readString(PaintingEntity__Motive.SKULL_AND_ROSES_LENGTH);
        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
        this.facing = var1.readInt();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
        var1.writeString(this.motive);
        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
        var1.writeInt(this.facing);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleAddPainting(this);
    }

    @Override
    public String asString() {
        return String.format("id=%d, type=%s, x=%d, y=%d, z=%d", this.id, this.motive, this.x, this.y, this.z);
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public int getX() {
        return this.x;
    }

    @Environment(EnvType.CLIENT)
    public int getY() {
        return this.y;
    }

    @Environment(EnvType.CLIENT)
    public int getZ() {
        return this.z;
    }

    @Environment(EnvType.CLIENT)
    public int getFacing() {
        return this.facing;
    }

    @Environment(EnvType.CLIENT)
    public String getMotive() {
        return this.motive;
    }
}

