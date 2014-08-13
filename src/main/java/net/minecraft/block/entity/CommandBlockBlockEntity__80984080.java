package net.minecraft.block.entity;

import io.netty.buffer.ByteBuf;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

class CommandBlockBlockEntity__80984080 extends CommandExecutor {
    CommandBlockBlockEntity__80984080(CommandBlockBlockEntity var1) {
        this.f_66376764 = var1;
    }

    @Override
    public BlockPos getCommandSourceBlockPos() {
        return this.f_66376764.pos;
    }

    @Override
    public Vec3d getCommandSourcePos() {
        return new Vec3d(this.f_66376764.pos.getX() + 0.5, this.f_66376764.pos.getY() + 0.5, this.f_66376764.pos.getZ() + 0.5);
    }

    @Override
    public World getCommandSourceWorld() {
        return this.f_66376764.getWorld();
    }

    @Override
    public void setCommand(String var1) {
        super.setCommand(var1);
        this.f_66376764.markDirty();
    }

    @Override
    public void markDirty() {
        this.f_66376764.getWorld().notifyBlockChanged(this.f_66376764.pos);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getType() {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void writeInfo(ByteBuf var1) {
        var1.writeInt(this.f_66376764.pos.getX());
        var1.writeInt(this.f_66376764.pos.getY());
        var1.writeInt(this.f_66376764.pos.getZ());
    }

    @Override
    public Entity asEntity() {
        return null;
    }
}

