package net.minecraft.world.gen.feature.decorator;

import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public class NoneDecorator extends FeatureDecorator {
    @Override
    public void decorate(World world, Random random, Biome biome, BlockPos blockPos) {
    }
}

