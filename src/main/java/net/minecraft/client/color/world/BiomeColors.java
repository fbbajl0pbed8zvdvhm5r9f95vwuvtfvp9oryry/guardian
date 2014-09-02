package net.minecraft.client.color.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2168;
import net.minecraft.class_2553;
import net.minecraft.class_4610;
import net.minecraft.class_4611;
import net.minecraft.class_4612;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

@Environment(EnvType.CLIENT)
public class BiomeColors {
    private static final class_2168 field_9229 = new class_4610();
    private static final class_2168 field_9230 = new class_4611();
    private static final class_2168 field_9231 = new class_4612();

    private static int method_8595(BlockView var0, BlockPos var1, class_2168 var2) {
        int var3 = 0;
        int var4 = 0;
        int var5 = 0;

        for (class_2553 var7 : BlockPos.mutableIterate(var1.add(-1, 0, -1), var1.add(1, 0, 1))) {
            int var8 = var2.method_8598(var0.getBiome(var7), var7);
            var3 += (var8 & 0xFF0000) >> 16;
            var4 += (var8 & 0xFF00) >> 8;
            var5 += var8 & 0xFF;
        }

        return (var3 / 9 & 0xFF) << 16 | (var4 / 9 & 0xFF) << 8 | var5 / 9 & 0xFF;
    }

    public static int getGrassColor(BlockView var0, BlockPos var1) {
        return method_8595(var0, var1, field_9229);
    }

    public static int getFoliageColor(BlockView var0, BlockPos var1) {
        return method_8595(var0, var1, field_9230);
    }

    public static int getWaterColor(BlockView var0, BlockPos var1) {
        return method_8595(var0, var1, field_9231);
    }
}

