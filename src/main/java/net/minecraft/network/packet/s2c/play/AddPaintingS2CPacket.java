package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.entity.decoration.PaintingEntity__Motive;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class AddPaintingS2CPacket extends Packet {
    private int id;
    private BlockPos pos;
    private Direction facing;
    private String motive;

    public AddPaintingS2CPacket() {
    }

    public AddPaintingS2CPacket(PaintingEntity var1) {
        this.id = var1.getNetworkId();
        this.pos = var1.getBlockPos();
        this.facing = var1.dir;
        this.motive = var1.motive.name;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readVarInt();
        this.motive = var1.readString(PaintingEntity__Motive.SKULL_AND_ROSES_LENGTH);
        this.pos = var1.readBlockPos();
        this.facing = Direction.byIdHorizontal(var1.readUnsignedByte());
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
        var1.writeString(this.motive);
        var1.writeBlockPos(this.pos);
        var1.writeByte(this.facing.getIdHorizontal());
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleAddPainting(this);
    }

    @Override
    public String asString() {
        return String.format(
            "id=%d, type=%s, x=%d, y=%d, z=%d, facing=%s", this.id, this.motive, this.pos.getX(), this.pos.getY(), this.pos.getZ(), this.facing
        );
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
        return this.facing;
    }

    @Environment(EnvType.CLIENT)
    public String getMotive() {
        return this.motive;
    }
}

