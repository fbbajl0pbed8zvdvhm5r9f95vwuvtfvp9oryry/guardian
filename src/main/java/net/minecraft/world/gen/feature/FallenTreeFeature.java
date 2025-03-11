package net.minecraft.world.gen.feature;

import com.mojang.serialization.Codec;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.PillarBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.feature.util.FeatureContext;
import net.minecraft.world.gen.treedecorator.TreeDecorator;

public class FallenTreeFeature extends Feature<FallenTreeFeatureConfig> {
    private static final int field_57808 = 1;
    private static final int field_57811 = 2;
    private static final int field_57812 = 5;
    private static final int field_57813 = 2;
    private static final int field_57809 = 2;
    private static final int field_57810 = 19;

    public FallenTreeFeature(Codec<FallenTreeFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean generate(FeatureContext<FallenTreeFeatureConfig> context) {
        this.generate(context.getConfig(), context.getOrigin(), context.getWorld(), context.getRandom());
        return true;
    }

    private void generate(FallenTreeFeatureConfig config, BlockPos pos, StructureWorldAccess world, Random random) {
        this.generateStump(config, world, random, pos.mutableCopy());
        Direction direction = Direction.Type.HORIZONTAL.random(random);
        int i = config.logLength.get(random) - 2;
        BlockPos.Mutable mutable = pos.offset(direction, 2 + random.nextInt(2)).mutableCopy();
        this.moveToGroundPos(world, mutable);
        if (this.canPlaceLog(world, i, mutable, direction)) {
            this.generateLog(config, world, random, i, mutable, direction);
        }
    }

    private void moveToGroundPos(StructureWorldAccess world, BlockPos.Mutable pos) {
        pos.move(Direction.UP, 1);

        for (int i = 0; i < 6; i++) {
            if (this.canReplaceAndHasSolidBelow(world, pos)) {
                return;
            }

            pos.move(Direction.DOWN);
        }
    }

    private void generateStump(FallenTreeFeatureConfig fallenTreeFeatureConfig, StructureWorldAccess structureWorldAccess, Random random, BlockPos.Mutable pos) {
        BlockPos blockPos = this.setBlockStateAndGetPos(fallenTreeFeatureConfig, structureWorldAccess, random, pos, Function.identity());
        this.applyDecorators(structureWorldAccess, random, Set.of(blockPos), fallenTreeFeatureConfig.stumpDecorators);
    }

    private boolean canPlaceLog(StructureWorldAccess world, int length, BlockPos.Mutable pos, Direction direction) {
        int i = 0;

        for (int j = 0; j < length; j++) {
            if (!TreeFeature.canReplace(world, pos)) {
                return false;
            }

            if (!this.isSolidBelow(world, pos)) {
                if (++i > 2) {
                    return false;
                }
            } else {
                i = 0;
            }

            pos.move(direction);
        }

        pos.move(direction.getOpposite(), length);
        return true;
    }

    private void generateLog(
        FallenTreeFeatureConfig fallenTreeFeatureConfig,
        StructureWorldAccess structureWorldAccess,
        Random random,
        int length,
        BlockPos.Mutable pos,
        Direction direction
    ) {
        Set<BlockPos> set = new HashSet<>();

        for (int i = 0; i < length; i++) {
            set.add(this.setBlockStateAndGetPos(fallenTreeFeatureConfig, structureWorldAccess, random, pos, createAxisApplier(direction)));
            pos.move(direction);
        }

        this.applyDecorators(structureWorldAccess, random, set, fallenTreeFeatureConfig.logDecorators);
    }

    private boolean canReplaceAndHasSolidBelow(WorldAccess world, BlockPos pos) {
        return TreeFeature.canReplace(world, pos) && this.isSolidBelow(world, pos);
    }

    private boolean isSolidBelow(WorldAccess world, BlockPos pos) {
        return world.getBlockState(pos.down()).isSideSolidFullSquare(world, pos, Direction.UP);
    }

    private BlockPos setBlockStateAndGetPos(
        FallenTreeFeatureConfig fallenTreeFeatureConfig,
        StructureWorldAccess structureWorldAccess,
        Random random,
        BlockPos.Mutable mutable,
        Function<BlockState, BlockState> function
    ) {
        structureWorldAccess.setBlockState(mutable, function.apply(fallenTreeFeatureConfig.trunkProvider.get(random, mutable)), Block.NOTIFY_ALL);
        this.markBlocksAboveForPostProcessing(structureWorldAccess, mutable);
        return mutable.toImmutable();
    }

    private void applyDecorators(StructureWorldAccess world, Random random, Set<BlockPos> positions, List<TreeDecorator> decorators) {
        if (!decorators.isEmpty()) {
            TreeDecorator.Generator generator = new TreeDecorator.Generator(world, this.createStatePlacer(world), random, positions, Set.of(), Set.of());
            decorators.forEach(decorator -> decorator.generate(generator));
        }
    }

    private BiConsumer<BlockPos, BlockState> createStatePlacer(StructureWorldAccess world) {
        return (pos, state) -> world.setBlockState(pos, state, Block.NOTIFY_ALL | Block.FORCE_STATE);
    }

    private static Function<BlockState, BlockState> createAxisApplier(Direction direction) {
        return state -> state.withIfExists(PillarBlock.AXIS, direction.getAxis());
    }
}

