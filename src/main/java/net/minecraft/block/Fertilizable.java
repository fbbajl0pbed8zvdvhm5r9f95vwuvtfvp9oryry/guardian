package net.minecraft.block;

import java.util.Random;
import net.minecraft.world.World;

public interface Fertilizable {
    boolean canGrow(World world, int i, int j, int k, boolean bl);

    boolean canBeFertilized(World world, Random random, int i, int j, int k);

    void grow(World world, Random random, int i, int j, int k);
}

