package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public final class BlockFace__Constants {
    public static final int MAX_Z = Direction.SOUTH.getId();
    public static final int MAX_Y = Direction.UP.getId();
    public static final int MAX_X = Direction.EAST.getId();
    public static final int MIN_Z = Direction.NORTH.getId();
    public static final int MIN_Y = Direction.DOWN.getId();
    public static final int MIN_X = Direction.WEST.getId();
}

