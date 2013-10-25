package net.minecraft;

import io.netty.buffer.ByteBuf;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.CommandBlockExecutor;
import net.minecraft.world.World;

class class_1766 extends CommandBlockExecutor {
    class_1766(CommandBlockBlockEntity var1) {
        this.field_7497 = var1;
    }

    @Override
    public BlockPos getPosition() {
        return new BlockPos(this.field_7497.x, this.field_7497.y, this.field_7497.z);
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
        this.field_7497.getEntityWorld().method_3709(this.field_7497.x, this.field_7497.y, this.field_7497.z);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getType() {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void writeEntityId(ByteBuf var1) {
        var1.writeInt(this.field_7497.x);
        var1.writeInt(this.field_7497.y);
        var1.writeInt(this.field_7497.z);
    }
}

