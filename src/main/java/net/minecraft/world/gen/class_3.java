package net.minecraft.world.gen;

import java.util.Random;
import net.minecraft.structure.class_1284;
import net.minecraft.structure.class_5;
import net.minecraft.structure.class_6;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public class class_3 extends GeneratorConfig {
    public class_3() {
    }

    public class_3(World var1, Random var2, int var3, int var4) {
        super(var3, var4);
        Biome var5 = var1.getBiome(new BlockPos(var3 * 16 + 8, 0, var4 * 16 + 8));
        if (var5 == Biome.JUNGLE || var5 == Biome.JUNGLE_HILLS) {
            class_6 var8 = new class_6(var2, var3 * 16, var4 * 16);
            this.children.add(var8);
        } else if (var5 == Biome.SWAMPLAND) {
            class_1284 var6 = new class_1284(var2, var3 * 16, var4 * 16);
            this.children.add(var6);
        } else if (var5 == Biome.DESERT || var5 == Biome.DESERT_HILLS) {
            class_5 var7 = new class_5(var2, var3 * 16, var4 * 16);
            this.children.add(var7);
        }

        this.setBoundingBoxFromChildren();
    }
}

