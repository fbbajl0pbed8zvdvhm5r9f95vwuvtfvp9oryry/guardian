package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;

public class NoSurfaceOreFeature extends Feature<OreConfiguration> {
    NoSurfaceOreFeature(Codec<OreConfiguration> codec) {
        super(codec);
    }

    public boolean place(FeaturePlaceContext<OreConfiguration> featurePlaceContext) {
        WorldGenLevel worldGenLevel = featurePlaceContext.level();
        Random random = featurePlaceContext.random();
        OreConfiguration oreConfiguration = (OreConfiguration)featurePlaceContext.config();
        BlockPos blockPos = featurePlaceContext.origin();
        int i = random.nextInt(oreConfiguration.size + 1);
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for(int j = 0; j < i; ++j) {
            this.offsetTargetPos(mutableBlockPos, random, blockPos, Math.min(j, 7));
            if (oreConfiguration.target.test(worldGenLevel.getBlockState(mutableBlockPos), random) && !this.isFacingAir(worldGenLevel, mutableBlockPos)) {
                worldGenLevel.setBlock(mutableBlockPos, oreConfiguration.state, 2);
            }
        }

        return true;
    }

    private void offsetTargetPos(BlockPos.MutableBlockPos mutableBlockPos, Random random, BlockPos blockPos, int i) {
        int j = this.getRandomPlacementInOneAxisRelativeToOrigin(random, i);
        int k = this.getRandomPlacementInOneAxisRelativeToOrigin(random, i);
        int l = this.getRandomPlacementInOneAxisRelativeToOrigin(random, i);
        mutableBlockPos.setWithOffset(blockPos, j, k, l);
    }

    private int getRandomPlacementInOneAxisRelativeToOrigin(Random random, int i) {
        return Math.round((random.nextFloat() - random.nextFloat()) * (float)i);
    }

    private boolean isFacingAir(LevelAccessor levelAccessor, BlockPos blockPos) {
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        Direction[] var4 = Direction.values();
        int var5 = var4.length;

        for(int var6 = 0; var6 < var5; ++var6) {
            Direction direction = var4[var6];
            mutableBlockPos.setWithOffset(blockPos, direction);
            if (levelAccessor.getBlockState(mutableBlockPos).isAir()) {
                return true;
            }
        }

        return false;
    }
}

