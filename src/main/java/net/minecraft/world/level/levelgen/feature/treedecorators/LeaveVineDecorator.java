package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelSimulatedRW;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class LeaveVineDecorator extends TreeDecorator {
    public static final Codec<LeaveVineDecorator> CODEC = Codec.unit(() -> {
        return INSTANCE;
    });
    public static final LeaveVineDecorator INSTANCE = new LeaveVineDecorator();

    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.LEAVE_VINE;
    }

    public void place(WorldGenLevel worldGenLevel, Random random, List<BlockPos> list, List<BlockPos> list2, Set<BlockPos> set, BoundingBox boundingBox) {
        list2.forEach((blockPos) -> {
            BlockPos blockPos5;
            if (random.nextInt(4) == 0) {
                blockPos5 = blockPos.west();
                if (Feature.isAir(worldGenLevel, blockPos5)) {
                    this.addHangingVine(worldGenLevel, blockPos5, VineBlock.EAST, set, boundingBox);
                }
            }

            if (random.nextInt(4) == 0) {
                blockPos5 = blockPos.east();
                if (Feature.isAir(worldGenLevel, blockPos5)) {
                    this.addHangingVine(worldGenLevel, blockPos5, VineBlock.WEST, set, boundingBox);
                }
            }

            if (random.nextInt(4) == 0) {
                blockPos5 = blockPos.north();
                if (Feature.isAir(worldGenLevel, blockPos5)) {
                    this.addHangingVine(worldGenLevel, blockPos5, VineBlock.SOUTH, set, boundingBox);
                }
            }

            if (random.nextInt(4) == 0) {
                blockPos5 = blockPos.south();
                if (Feature.isAir(worldGenLevel, blockPos5)) {
                    this.addHangingVine(worldGenLevel, blockPos5, VineBlock.NORTH, set, boundingBox);
                }
            }

        });
    }

    private void addHangingVine(LevelSimulatedRW levelSimulatedRW, BlockPos blockPos, BooleanProperty booleanProperty, Set<BlockPos> set, BoundingBox boundingBox) {
        this.placeVine(levelSimulatedRW, blockPos, booleanProperty, set, boundingBox);
        int i = 4;

        for(blockPos = blockPos.below(); Feature.isAir(levelSimulatedRW, blockPos) && i > 0; --i) {
            this.placeVine(levelSimulatedRW, blockPos, booleanProperty, set, boundingBox);
            blockPos = blockPos.below();
        }

    }
}

