package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;

public class OceanBiome extends Biome {
    public OceanBiome(int var1) {
        super(var1);
        this.passiveEntries.clear();
    }

    @Override
    public class_1743 method_6432() {
        return class_1743.OCEAN;
    }

    @Override
    public void method_6420(World var1, Random var2, Block[] var3, byte[] var4, int var5, int var6, double var7) {
        super.method_6420(var1, var2, var3, var4, var5, var6, var7);
    }
}

