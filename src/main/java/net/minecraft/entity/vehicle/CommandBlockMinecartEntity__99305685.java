package net.minecraft.entity.vehicle;

import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.text.Text__Serializer;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;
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
    public void writeInfo(DataOutputStream var1) {
        var1.writeInt(this.minecart.networkId);
    }

    @Override
    public Vec3i getCommandSourceBlockPos() {
        return new Vec3i(MathHelper.floor(this.minecart.x), MathHelper.floor(this.minecart.y + 0.5), MathHelper.floor(this.minecart.z));
    }

    @Override
    public World getCommandSourceWorld() {
        return this.minecart.world;
    }
}

