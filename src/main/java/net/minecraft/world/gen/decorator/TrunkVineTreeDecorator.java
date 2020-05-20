package net.minecraft.world.gen.decorator;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.VineBlock;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.feature.Feature;

public class TrunkVineTreeDecorator extends TreeDecorator {
    public static final Codec<TrunkVineTreeDecorator> field_24964 = Codec.unit(() -> TrunkVineTreeDecorator.field_24965);
    public static final TrunkVineTreeDecorator field_24965 = new TrunkVineTreeDecorator();

    @Override
    protected TreeDecoratorType<?> method_28893() {
        return TreeDecoratorType.TRUNK_VINE;
    }

    @Override
    public void generate(WorldAccess world, Random random, List<BlockPos> logPositions, List<BlockPos> leavesPositions, Set<BlockPos> set, BlockBox box) {
        logPositions.forEach(blockPos -> {
            if (random.nextInt(3) > 0) {
                BlockPos blockPos2 = blockPos.west();
                if (Feature.method_27370(world, blockPos2)) {
                    this.placeVine(world, blockPos2, VineBlock.EAST, set, box);
                }
            }

            if (random.nextInt(3) > 0) {
                BlockPos blockPos3 = blockPos.east();
                if (Feature.method_27370(world, blockPos3)) {
                    this.placeVine(world, blockPos3, VineBlock.WEST, set, box);
                }
            }

            if (random.nextInt(3) > 0) {
                BlockPos blockPos4 = blockPos.north();
                if (Feature.method_27370(world, blockPos4)) {
                    this.placeVine(world, blockPos4, VineBlock.SOUTH, set, box);
                }
            }

            if (random.nextInt(3) > 0) {
                BlockPos blockPos5 = blockPos.south();
                if (Feature.method_27370(world, blockPos5)) {
                    this.placeVine(world, blockPos5, VineBlock.NORTH, set, box);
                }
            }
        });
    }
}

