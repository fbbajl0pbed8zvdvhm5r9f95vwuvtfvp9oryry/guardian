package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class TrunkVineDecorator extends TreeDecorator {
    public static final Codec<TrunkVineDecorator> CODEC = Codec.unit(() -> {
        return INSTANCE;
    });
    public static final TrunkVineDecorator INSTANCE = new TrunkVineDecorator();

    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.TRUNK_VINE;
    }

    public void place(WorldGenLevel worldGenLevel, Random random, List<BlockPos> list, List<BlockPos> list2, Set<BlockPos> set, BoundingBox boundingBox) {
        list.forEach((blockPos) -> {
            BlockPos blockPos5;
            if (random.nextInt(3) > 0) {
                blockPos5 = blockPos.west();
                if (Feature.isAir(worldGenLevel, blockPos5)) {
                    this.placeVine(worldGenLevel, blockPos5, VineBlock.EAST, set, boundingBox);
                }
            }

            if (random.nextInt(3) > 0) {
                blockPos5 = blockPos.east();
                if (Feature.isAir(worldGenLevel, blockPos5)) {
                    this.placeVine(worldGenLevel, blockPos5, VineBlock.WEST, set, boundingBox);
                }
            }

            if (random.nextInt(3) > 0) {
                blockPos5 = blockPos.north();
                if (Feature.isAir(worldGenLevel, blockPos5)) {
                    this.placeVine(worldGenLevel, blockPos5, VineBlock.SOUTH, set, boundingBox);
                }
            }

            if (random.nextInt(3) > 0) {
                blockPos5 = blockPos.south();
                if (Feature.isAir(worldGenLevel, blockPos5)) {
                    this.placeVine(worldGenLevel, blockPos5, VineBlock.NORTH, set, boundingBox);
                }
            }

        });
    }
}

