package net.minecraft.server.command.source;

import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public interface CommandSource {
    String getName();

    default Text getDisplayName() {
        return new LiteralText(this.getName());
    }

    default void sendMessage(Text text) {
    }

    boolean canUseCommand(int i, String string);

    default BlockPos getCommandSourceBlockPos() {
        return BlockPos.ORIGIN;
    }

    default Vec3d getCommandSourcePos() {
        return Vec3d.ZERO;
    }

    World getCommandSourceWorld();

    @Nullable
    default Entity asEntity() {
        return null;
    }

    default boolean sendCommandSuccessToOps() {
        return false;
    }

    default void addResult(CommandResults.Type type, int i) {
    }

    @Nullable
    MinecraftServer getServer();
}

