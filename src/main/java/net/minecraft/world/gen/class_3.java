package net.minecraft.world.gen;

import java.util.Random;
import net.minecraft.structure.class_5;
import net.minecraft.structure.class_6;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public class class_3 extends GeneratorConfig {
    public class_3(World var1, Random var2, int var3, int var4) {
        if (var1.getBiome(var3 * 16 + 8, var4 * 16 + 8) == Biome.JUNGLE) {
            class_6 var5 = new class_6(var2, var3 * 16, var4 * 16);
            this.children.add(var5);
        } else {
            class_5 var6 = new class_5(var2, var3 * 16, var4 * 16);
            this.children.add(var6);
        }

        this.setBoundingBoxFromChildren();
    }
}

