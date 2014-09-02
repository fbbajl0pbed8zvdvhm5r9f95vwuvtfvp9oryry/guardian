package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.decoration.painting.Painting;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class PaintingSpawnS2CPacket implements Packet {
    private int id;
    private BlockPos pos;
    private Direction direction;
    private String name;

    public PaintingSpawnS2CPacket() {
    }

    public PaintingSpawnS2CPacket(PaintingEntity var1) {
        this.id = var1.getEntityId();
        this.pos = var1.getTilePos();
        this.direction = var1.direction;
        this.name = var1.field_3380.motive;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readVarInt();
        this.name = var1.readString(Painting.MAX_MOTIVE_LENGTH);
        this.pos = var1.readBlockPos();
        this.direction = Direction.fromHorizontal(var1.readUnsignedByte());
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
        var1.writeString(this.name);
        var1.writeBlockPos(this.pos);
        var1.writeByte(this.direction.getHorizontal());
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onPaintingSpawn(this);
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public BlockPos getPos() {
        return this.pos;
    }

    @Environment(EnvType.CLIENT)
    public Direction getFacing() {
        return this.direction;
    }

    @Environment(EnvType.CLIENT)
    public String getName() {
        return this.name;
    }
}

