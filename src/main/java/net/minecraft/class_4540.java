package net.minecraft;

import io.netty.buffer.ByteBuf;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.vehicle.CommandBlockMinecartEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.CommandBlockExecutor;
import net.minecraft.world.World;

class class_4540 extends CommandBlockExecutor {
    class_4540(CommandBlockMinecartEntity var1) {
        this.field_9125 = var1;
    }

    @Override
    public void markDirty() {
        this.field_9125.getDataTracker().setProperty(23, this.getCommand());
        this.field_9125.getDataTracker().setProperty(24, class_1983.method_7476(this.getLastOutput()));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getType() {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void writeEntityId(ByteBuf var1) {
        var1.writeInt(this.field_9125.getEntityId());
    }

    @Override
    public BlockPos getBlockPos() {
        return new BlockPos(this.field_9125.x, this.field_9125.y + 0.5, this.field_9125.z);
    }

    @Override
    public Vec3d getPos() {
        return new Vec3d(this.field_9125.x, this.field_9125.y, this.field_9125.z);
    }

    @Override
    public World getWorld() {
        return this.field_9125.world;
    }

    @Override
    public Entity getEntity() {
        return this.field_9125;
    }
}

