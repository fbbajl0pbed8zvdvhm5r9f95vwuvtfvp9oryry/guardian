package net.minecraft.command.argument;

import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public interface Coordinates {
    Vec3d getPosition(CommandSourceStack commandSourceStack);

    Vec2f getRotation(CommandSourceStack commandSourceStack);

    default BlockPos getBlockPos(CommandSourceStack commandSourceStack) {
        return new BlockPos(this.getPosition(commandSourceStack));
    }

    boolean isXRelative();

    boolean isYRelative();

    boolean isZRelative();
}

