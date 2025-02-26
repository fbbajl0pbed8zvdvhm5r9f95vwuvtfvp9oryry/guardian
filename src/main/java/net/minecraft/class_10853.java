package net.minecraft;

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
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.TreeFeature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import net.minecraft.world.gen.treedecorator.TreeDecorator;

public class class_10853 extends Feature<class_10854> {
    private static final int field_57808 = 1;
    private static final int field_57811 = 2;
    private static final int field_57812 = 5;
    private static final int field_57813 = 2;
    private static final int field_57809 = 2;
    private static final int field_57810 = 19;

    public class_10853(Codec<class_10854> codec) {
        super(codec);
    }

    @Override
    public boolean generate(FeatureContext<class_10854> context) {
        this.method_68309(context.getConfig(), context.getOrigin(), context.getWorld(), context.getRandom());
        return true;
    }

    private void method_68309(class_10854 featureConfig, BlockPos blockPos, StructureWorldAccess structureWorldAccess, Random random) {
        this.method_68307(featureConfig, structureWorldAccess, random, blockPos.mutableCopy());
        Direction direction = Direction.Type.HORIZONTAL.random(random);
        int i = featureConfig.field_57817.get(random) - 2;
        BlockPos.Mutable mutable = blockPos.offset(direction, 2 + random.nextInt(2)).mutableCopy();
        this.method_68304(structureWorldAccess, mutable);
        if (this.method_68302(structureWorldAccess, i, mutable, direction)) {
            this.method_68306(featureConfig, structureWorldAccess, random, i, mutable, direction);
        }
    }

    private void method_68304(StructureWorldAccess structureWorldAccess, BlockPos.Mutable mutable) {
        mutable.move(Direction.UP, 1);

        for (int i = 0; i < 6; i++) {
            if (this.method_68300(structureWorldAccess, mutable)) {
                return;
            }

            mutable.move(Direction.DOWN);
        }
    }

    private void method_68307(class_10854 featureConfig, StructureWorldAccess structureWorldAccess, Random random, BlockPos.Mutable mutable) {
        BlockPos blockPos = method_68308(featureConfig, structureWorldAccess, random, mutable, Function.identity());
        this.method_68303(structureWorldAccess, random, Set.of(blockPos), featureConfig.field_57818);
    }

    private boolean method_68302(StructureWorldAccess structureWorldAccess, int i, BlockPos.Mutable mutable, Direction direction) {
        int j = 0;

        for (int k = 0; k < i; k++) {
            if (!TreeFeature.canReplace(structureWorldAccess, mutable)) {
                return false;
            }

            if (!this.method_68313(structureWorldAccess, mutable)) {
                if (++j > 2) {
                    return false;
                }
            } else {
                j = 0;
            }

            mutable.move(direction);
        }

        mutable.move(direction.getOpposite(), i);
        return true;
    }

    private void method_68306(
        class_10854 featureConfig, StructureWorldAccess structureWorldAccess, Random random, int i, BlockPos.Mutable mutable, Direction direction
    ) {
        Set<BlockPos> set = new HashSet<>();

        for (int j = 0; j < i; j++) {
            set.add(method_68308(featureConfig, structureWorldAccess, random, mutable, method_68311(direction)));
            mutable.move(direction);
        }

        this.method_68303(structureWorldAccess, random, set, featureConfig.field_57819);
    }

    private boolean method_68300(WorldAccess worldAccess, BlockPos blockPos) {
        return TreeFeature.canReplace(worldAccess, blockPos) && this.method_68313(worldAccess, blockPos);
    }

    private boolean method_68313(WorldAccess worldAccess, BlockPos blockPos) {
        return worldAccess.getBlockState(blockPos.down()).isSideSolidFullSquare(worldAccess, blockPos, Direction.UP);
    }

    private static BlockPos method_68308(
        class_10854 featureConfig,
        StructureWorldAccess structureWorldAccess,
        Random random,
        BlockPos.Mutable mutable,
        Function<BlockState, BlockState> function
    ) {
        structureWorldAccess.setBlockState(mutable, function.apply(featureConfig.field_57816.get(random, mutable)), Block.NOTIFY_ALL | Block.FORCE_STATE);
        return mutable.toImmutable();
    }

    private void method_68303(StructureWorldAccess structureWorldAccess, Random random, Set<BlockPos> set, List<TreeDecorator> list) {
        if (!list.isEmpty()) {
            TreeDecorator.Generator generator = new TreeDecorator.Generator(
                structureWorldAccess, this.method_68301(structureWorldAccess), random, set, Set.of(), Set.of()
            );
            list.forEach(treeDecorator -> treeDecorator.generate(generator));
        }
    }

    private BiConsumer<BlockPos, BlockState> method_68301(StructureWorldAccess structureWorldAccess) {
        return (blockPos, blockState) -> structureWorldAccess.setBlockState(blockPos, blockState, Block.NOTIFY_ALL | Block.FORCE_STATE);
    }

    private static Function<BlockState, BlockState> method_68311(Direction direction) {
        return blockState -> blockState.withIfExists(PillarBlock.AXIS, direction.getAxis());
    }
}

