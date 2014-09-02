package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkBlockStateStorage;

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
    public void method_6420(World var1, Random var2, ChunkBlockStateStorage var3, int var4, int var5, double var6) {
        super.method_6420(var1, var2, var3, var4, var5, var6);
    }
}

