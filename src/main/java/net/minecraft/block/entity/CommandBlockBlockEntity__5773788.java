package net.minecraft.block.entity;

import io.netty.buffer.ByteBuf;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

class CommandBlockBlockEntity__5773788 extends CommandExecutor {
    CommandBlockBlockEntity__5773788(CommandBlockBlockEntity var1) {
        this.f_6355719 = var1;
    }

    @Override
    public BlockPos getCommandSourceBlockPos() {
        return this.f_6355719.pos;
    }

    @Override
    public Vec3d getCommandSourcePos() {
        return new Vec3d(this.f_6355719.pos.getX() + 0.5, this.f_6355719.pos.getY() + 0.5, this.f_6355719.pos.getZ() + 0.5);
    }

    @Override
    public World getCommandSourceWorld() {
        return this.f_6355719.getWorld();
    }

    @Override
    public void setCommand(String var1) {
        super.setCommand(var1);
        this.f_6355719.markDirty();
    }

    @Override
    public void markDirty() {
        this.f_6355719.getWorld().notifyBlockChanged(this.f_6355719.pos);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getType() {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void writeInfo(ByteBuf var1) {
        var1.writeInt(this.f_6355719.pos.getX());
        var1.writeInt(this.f_6355719.pos.getY());
        var1.writeInt(this.f_6355719.pos.getZ());
    }

    @Override
    public Entity asEntity() {
        return null;
    }
}

