package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class TrunkVineDecorator extends TreeDecorator {
    public static final Codec<TrunkVineDecorator> CODEC = Codec.unit(() -> TrunkVineDecorator.INSTANCE);
    public static final TrunkVineDecorator INSTANCE = new TrunkVineDecorator();

    @Override
    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.TRUNK_VINE;
    }

    @Override
    public void place(LevelAccessor levelAccessor, Random random, List<BlockPos> list, List<BlockPos> list2, Set<BlockPos> set, BoundingBox boundingBox) {
        list.forEach(blockPos -> {
            if (random.nextInt(3) > 0) {
                BlockPos blockPos2 = blockPos.west();
                if (Feature.isAir(levelAccessor, blockPos2)) {
                    this.placeVine(levelAccessor, blockPos2, VineBlock.EAST, set, boundingBox);
                }
            }

            if (random.nextInt(3) > 0) {
                BlockPos blockPos3 = blockPos.east();
                if (Feature.isAir(levelAccessor, blockPos3)) {
                    this.placeVine(levelAccessor, blockPos3, VineBlock.WEST, set, boundingBox);
                }
            }

            if (random.nextInt(3) > 0) {
                BlockPos blockPos4 = blockPos.north();
                if (Feature.isAir(levelAccessor, blockPos4)) {
                    this.placeVine(levelAccessor, blockPos4, VineBlock.SOUTH, set, boundingBox);
                }
            }

            if (random.nextInt(3) > 0) {
                BlockPos blockPos5 = blockPos.south();
                if (Feature.isAir(levelAccessor, blockPos5)) {
                    this.placeVine(levelAccessor, blockPos5, VineBlock.NORTH, set, boundingBox);
                }
            }
        });
    }
}

