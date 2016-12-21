package net.minecraft.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

public class EndPortalBlockEntity extends BlockEntity {
    @Environment(EnvType.CLIENT)
    public boolean method_11689(Direction direction) {
        return direction == Direction.UP;
    }
}

