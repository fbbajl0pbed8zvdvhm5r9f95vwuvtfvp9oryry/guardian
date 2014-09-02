package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2589;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class PlayerActionC2SPacket implements Packet {
    private BlockPos pos;
    private Direction direction;
    private class_2589 field_11707;

    public PlayerActionC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerActionC2SPacket(class_2589 var1, BlockPos var2, Direction var3) {
        this.field_11707 = var1;
        this.pos = var2;
        this.direction = var3;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.field_11707 = (class_2589)var1.readEnumConstant(class_2589.class);
        this.pos = var1.readBlockPos();
        this.direction = Direction.getById(var1.readUnsignedByte());
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeEnum(this.field_11707);
        var1.writeBlockPos(this.pos);
        var1.writeByte(this.direction.getId());
    }

    public void apply(ServerPlayPacketListener var1) {
        var1.onPlayerAction(this);
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public Direction getDirection() {
        return this.direction;
    }

    public class_2589 method_10726() {
        return this.field_11707;
    }
}

