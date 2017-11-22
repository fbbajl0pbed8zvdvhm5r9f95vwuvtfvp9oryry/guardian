package net.minecraft.inventory;

import javax.annotation.Nullable;
import net.minecraft.world.World;

public interface Hopper extends Inventory {
    @Nullable
    World getWorld();

    double getX();

    double getY();

    double getZ();
}

