package net.minecraft;

import io.netty.buffer.ByteBuf;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.CommandBlockExecutor;
import net.minecraft.world.World;

class class_4671 extends CommandBlockExecutor {
    class_4671(CommandBlockBlockEntity var1) {
        this.field_7497 = var1;
    }

    @Override
    public BlockPos getBlockPos() {
        return this.field_7497.pos;
    }

    @Override
    public Vec3d getPos() {
        return new Vec3d(this.field_7497.pos.getX() + 0.5, this.field_7497.pos.getY() + 0.5, this.field_7497.pos.getZ() + 0.5);
    }

    @Override
    public World getWorld() {
        return this.field_7497.getEntityWorld();
    }

    @Override
    public void setCommand(String var1) {
        super.setCommand(var1);
        this.field_7497.markDirty();
    }

    @Override
    public void markDirty() {
        this.field_7497.getEntityWorld().onBlockUpdate(this.field_7497.pos);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getType() {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void writeEntityId(ByteBuf var1) {
        var1.writeInt(this.field_7497.pos.getX());
        var1.writeInt(this.field_7497.pos.getY());
        var1.writeInt(this.field_7497.pos.getZ());
    }

    @Override
    public Entity getEntity() {
        return null;
    }
}

