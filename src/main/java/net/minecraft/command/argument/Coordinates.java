package net.minecraft.command.argument;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public interface Coordinates {
    Vec3d getPosition(CommandSourceStack commandSourceStack) throws CommandSyntaxException;

    Vec2f getRotation(CommandSourceStack commandSourceStack) throws CommandSyntaxException;

    default BlockPos getBlockPos(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        return new BlockPos(this.getPosition(commandSourceStack));
    }

    boolean isXRelative();

    boolean isYRelative();

    boolean isZRelative();
}

