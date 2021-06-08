package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.Tag;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.configurations.VegetationPatchConfiguration;

public class VegetationPatchFeature extends Feature<VegetationPatchConfiguration> {
    public VegetationPatchFeature(Codec<VegetationPatchConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<VegetationPatchConfiguration> featurePlaceContext) {
        WorldGenLevel worldGenLevel = featurePlaceContext.level();
        VegetationPatchConfiguration vegetationPatchConfiguration = featurePlaceContext.config();
        Random random = featurePlaceContext.random();
        BlockPos blockPos = featurePlaceContext.origin();
        Predicate<BlockState> predicate = getReplaceableTag(vegetationPatchConfiguration);
        int i = vegetationPatchConfiguration.xzRadius.sample(random) + 1;
        int j = vegetationPatchConfiguration.xzRadius.sample(random) + 1;
        Set<BlockPos> set = this.placeGroundPatch(worldGenLevel, vegetationPatchConfiguration, random, blockPos, predicate, i, j);
        this.distributeVegetation(featurePlaceContext, worldGenLevel, vegetationPatchConfiguration, random, set, i, j);
        return !set.isEmpty();
    }

    protected Set<BlockPos> placeGroundPatch(
        WorldGenLevel level, VegetationPatchConfiguration config, Random random, BlockPos pos, Predicate<BlockState> state, int i, int j
    ) {
        BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
        BlockPos.MutableBlockPos mutableBlockPos2 = mutableBlockPos.mutable();
        Direction direction = config.surface.getDirection();
        Direction direction2 = direction.getOpposite();
        Set<BlockPos> set = new HashSet<>();

        for (int k = -i; k <= i; k++) {
            boolean bl = k == -i || k == i;

            for (int l = -j; l <= j; l++) {
                boolean bl2 = l == -j || l == j;
                boolean bl3 = bl || bl2;
                boolean bl4 = bl && bl2;
                boolean bl5 = bl3 && !bl4;
                if (!bl4 && (!bl5 || config.extraEdgeColumnChance != 0.0F && !(random.nextFloat() > config.extraEdgeColumnChance))) {
                    mutableBlockPos.setWithOffset(pos, k, 0, l);

                    for (int m = 0; level.isStateAtPosition(mutableBlockPos, BlockBehaviour.BlockStateBase::isAir) && m < config.verticalRange; m++) {
                        mutableBlockPos.move(direction);
                    }

                    for (int var25 = 0; level.isStateAtPosition(mutableBlockPos, blockStatex -> !blockStatex.isAir()) && var25 < config.verticalRange; var25++) {
                        mutableBlockPos.move(direction2);
                    }

                    mutableBlockPos2.setWithOffset(mutableBlockPos, config.surface.getDirection());
                    BlockState blockState = level.getBlockState(mutableBlockPos2);
                    if (level.isEmptyBlock(mutableBlockPos) && blockState.isFaceSturdy(level, mutableBlockPos2, config.surface.getDirection().getOpposite())) {
                        int n = config.depth.sample(random)
                            + (config.extraBottomBlockChance > 0.0F && random.nextFloat() < config.extraBottomBlockChance ? 1 : 0);
                        BlockPos blockPos = mutableBlockPos2.immutable();
                        boolean bl6 = this.placeGround(level, config, state, random, mutableBlockPos2, n);
                        if (bl6) {
                            set.add(blockPos);
                        }
                    }
                }
            }
        }

        return set;
    }

    protected void distributeVegetation(
        FeaturePlaceContext<VegetationPatchConfiguration> context,
        WorldGenLevel level,
        VegetationPatchConfiguration config,
        Random random,
        Set<BlockPos> possiblePositions,
        int i,
        int j
    ) {
        for (BlockPos blockPos : possiblePositions) {
            if (config.vegetationChance > 0.0F && random.nextFloat() < config.vegetationChance) {
                this.placeVegetation(level, config, context.chunkGenerator(), random, blockPos);
            }
        }
    }

    protected boolean placeVegetation(WorldGenLevel level, VegetationPatchConfiguration config, ChunkGenerator chunkGenerator, Random random, BlockPos pos) {
        return config.vegetationFeature.get().place(level, chunkGenerator, random, pos.relative(config.surface.getDirection().getOpposite()));
    }

    protected boolean placeGround(
        WorldGenLevel level, VegetationPatchConfiguration config, Predicate<BlockState> predicate, Random random, BlockPos.MutableBlockPos mutablePos, int i
    ) {
        for (int j = 0; j < i; j++) {
            BlockState blockState = config.groundState.getState(random, mutablePos);
            BlockState blockState2 = level.getBlockState(mutablePos);
            if (!blockState.is(blockState2.getBlock())) {
                if (!predicate.test(blockState2)) {
                    return j != 0;
                }

                level.setBlock(mutablePos, blockState, 2);
                mutablePos.move(config.surface.getDirection());
            }
        }

        return true;
    }

    private static Predicate<BlockState> getReplaceableTag(VegetationPatchConfiguration config) {
        Tag<Block> tag = BlockTags.getAllTags().getTag(config.replaceable);
        return tag == null ? blockState -> true : blockState -> blockState.is(tag);
    }
}

