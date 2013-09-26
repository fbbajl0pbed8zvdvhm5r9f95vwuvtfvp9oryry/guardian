package net.minecraft.block.entity;

import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

class CommandBlockBlockEntity__5773788 extends CommandExecutor {
    CommandBlockBlockEntity__5773788(CommandBlockBlockEntity var1) {
        this.f_6355719 = var1;
    }

    @Override
    public Vec3i getCommandSourceBlockPos() {
        return new Vec3i(this.f_6355719.x, this.f_6355719.y, this.f_6355719.z);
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
        this.f_6355719.getWorld().notifyBlockChanged(this.f_6355719.x, this.f_6355719.y, this.f_6355719.z);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getType() {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void writeInfo(DataOutputStream var1) {
        var1.writeInt(this.f_6355719.x);
        var1.writeInt(this.f_6355719.y);
        var1.writeInt(this.f_6355719.z);
    }
}

