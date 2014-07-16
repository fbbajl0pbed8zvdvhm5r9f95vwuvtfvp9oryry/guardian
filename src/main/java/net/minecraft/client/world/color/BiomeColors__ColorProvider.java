package net.minecraft.client.world.color;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;

@Environment(EnvType.CLIENT)
interface BiomeColors__ColorProvider {
    int getColor(Biome biome, BlockPos blockPos);
}

