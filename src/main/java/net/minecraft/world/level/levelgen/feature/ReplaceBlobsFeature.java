package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.Iterator;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.ReplaceSphereConfiguration;

public class ReplaceBlobsFeature extends Feature<ReplaceSphereConfiguration> {
    public ReplaceBlobsFeature(Codec<ReplaceSphereConfiguration> codec) {
        super(codec);
    }

    public boolean place(FeaturePlaceContext<ReplaceSphereConfiguration> featurePlaceContext) {
        ReplaceSphereConfiguration replaceSphereConfiguration = (ReplaceSphereConfiguration)featurePlaceContext.config();
        WorldGenLevel worldGenLevel = featurePlaceContext.level();
        RandomSource randomSource = featurePlaceContext.random();
        Block block = replaceSphereConfiguration.targetState.getBlock();
        BlockPos blockPos = findTarget(worldGenLevel, featurePlaceContext.origin().mutable().clamp(Direction.Axis.Y, worldGenLevel.getMinBuildHeight() + 1, worldGenLevel.getMaxBuildHeight() - 1), block);
        if (blockPos == null) {
            return false;
        } else {
            int i = replaceSphereConfiguration.radius().sample(randomSource);
            int j = replaceSphereConfiguration.radius().sample(randomSource);
            int k = replaceSphereConfiguration.radius().sample(randomSource);
            int l = Math.max(i, Math.max(j, k));
            boolean bl = false;
            Iterator var12 = BlockPos.withinManhattan(blockPos, i, j, k).iterator();

            while(var12.hasNext()) {
                BlockPos blockPos2 = (BlockPos)var12.next();
                if (blockPos2.distManhattan(blockPos) > l) {
                    break;
                }

                BlockState blockState = worldGenLevel.getBlockState(blockPos2);
                if (blockState.is(block)) {
                    this.setBlock(worldGenLevel, blockPos2, replaceSphereConfiguration.replaceState);
                    bl = true;
                }
            }

            return bl;
        }
    }

    @Nullable
    private static BlockPos findTarget(LevelAccessor levelAccessor, BlockPos.MutableBlockPos mutableBlockPos, Block block) {
        while(mutableBlockPos.getY() > levelAccessor.getMinBuildHeight() + 1) {
            BlockState blockState = levelAccessor.getBlockState(mutableBlockPos);
            if (blockState.is(block)) {
                return mutableBlockPos;
            }

            mutableBlockPos.move(Direction.DOWN);
        }

        return null;
    }
}

