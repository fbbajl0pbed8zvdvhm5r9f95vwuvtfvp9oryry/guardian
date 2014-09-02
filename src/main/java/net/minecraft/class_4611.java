package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;

@Environment(EnvType.CLIENT)
final class class_4611 implements class_2168 {
    @Override
    public int method_8598(Biome var1, BlockPos var2) {
        return var1.getFoliageColor(var2);
    }
}

