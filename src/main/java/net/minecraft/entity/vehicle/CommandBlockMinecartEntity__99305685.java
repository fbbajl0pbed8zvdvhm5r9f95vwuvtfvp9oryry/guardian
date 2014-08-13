package net.minecraft.entity.vehicle;

import io.netty.buffer.ByteBuf;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.text.Text__Serializer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

class CommandBlockMinecartEntity__99305685 extends CommandExecutor {
    CommandBlockMinecartEntity__99305685(CommandBlockMinecartEntity var1) {
        this.minecart = var1;
    }

    @Override
    public void markDirty() {
        this.minecart.getSyncedData().update(23, this.getCommand());
        this.minecart.getSyncedData().update(24, Text__Serializer.toJson(this.getLastOutput()));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getType() {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void writeInfo(ByteBuf var1) {
        var1.writeInt(this.minecart.getNetworkId());
    }

    @Override
    public BlockPos getCommandSourceBlockPos() {
        return new BlockPos(this.minecart.x, this.minecart.y + 0.5, this.minecart.z);
    }

    @Override
    public Vec3d getCommandSourcePos() {
        return new Vec3d(this.minecart.x, this.minecart.y, this.minecart.z);
    }

    @Override
    public World getCommandSourceWorld() {
        return this.minecart.world;
    }

    @Override
    public Entity asEntity() {
        return this.minecart;
    }
}

