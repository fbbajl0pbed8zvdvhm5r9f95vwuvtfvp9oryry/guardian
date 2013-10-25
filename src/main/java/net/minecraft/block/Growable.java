package net.minecraft.block;

import java.util.Random;
import net.minecraft.world.World;

public interface Growable {
    boolean method_6460(World world, int i, int j, int k, boolean bl);

    boolean method_6461(World world, Random random, int i, int j, int k);

    void method_6462(World world, Random random, int i, int j, int k);
}

