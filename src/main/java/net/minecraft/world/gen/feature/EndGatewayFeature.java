package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public class EndGatewayFeature extends Feature<FeatureConfiguration> {
    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        FeatureConfiguration featureConfiguration
    ) {
        for (BlockPos.Mutable mutable : BlockPos.iterateRegionMutable(blockPos.add(-1, -2, -1), blockPos.add(1, 2, 1))) {
            boolean bl = mutable.getX() == blockPos.getX();
            boolean bl2 = mutable.getY() == blockPos.getY();
            boolean bl3 = mutable.getZ() == blockPos.getZ();
            boolean bl4 = Math.abs(mutable.getY() - blockPos.getY()) == 2;
            if (bl && bl2 && bl3) {
                this.setBlockState(worldAccess, new BlockPos(mutable), Blocks.END_GATEWAY.defaultState());
            } else if (bl2) {
                this.setBlockState(worldAccess, mutable, Blocks.AIR.defaultState());
            } else if (bl4 && bl && bl3) {
                this.setBlockState(worldAccess, mutable, Blocks.BEDROCK.defaultState());
            } else if ((bl || bl3) && !bl4) {
                this.setBlockState(worldAccess, mutable, Blocks.BEDROCK.defaultState());
            } else {
                this.setBlockState(worldAccess, mutable, Blocks.AIR.defaultState());
            }
        }

        return true;
    }
}

