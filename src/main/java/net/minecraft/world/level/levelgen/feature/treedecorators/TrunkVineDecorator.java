package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.levelgen.feature.AbstractTreeFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class TrunkVineDecorator extends TreeDecorator {
    public TrunkVineDecorator() {
        super(TreeDecoratorType.TRUNK_VINE);
    }

    public <T> TrunkVineDecorator(Dynamic<T> dynamic) {
        this();
    }

    public void place(LevelAccessor levelAccessor, Random random, List<BlockPos> list, List<BlockPos> list2, Set<BlockPos> set, BoundingBox boundingBox) {
        list.forEach((blockPos) -> {
            BlockPos blockPos5;
            if (random.nextInt(3) > 0) {
                blockPos5 = blockPos.west();
                if (AbstractTreeFeature.isAir(levelAccessor, blockPos5)) {
                    this.placeVine(levelAccessor, blockPos5, VineBlock.EAST, set, boundingBox);
                }
            }

            if (random.nextInt(3) > 0) {
                blockPos5 = blockPos.east();
                if (AbstractTreeFeature.isAir(levelAccessor, blockPos5)) {
                    this.placeVine(levelAccessor, blockPos5, VineBlock.WEST, set, boundingBox);
                }
            }

            if (random.nextInt(3) > 0) {
                blockPos5 = blockPos.north();
                if (AbstractTreeFeature.isAir(levelAccessor, blockPos5)) {
                    this.placeVine(levelAccessor, blockPos5, VineBlock.SOUTH, set, boundingBox);
                }
            }

            if (random.nextInt(3) > 0) {
                blockPos5 = blockPos.south();
                if (AbstractTreeFeature.isAir(levelAccessor, blockPos5)) {
                    this.placeVine(levelAccessor, blockPos5, VineBlock.NORTH, set, boundingBox);
                }
            }

        });
    }

    public <T> T serialize(DynamicOps<T> dynamicOps) {
        return (new Dynamic(dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("type"), dynamicOps.createString(Registry.TREE_DECORATOR_TYPES.getKey(this.type).toString()))))).getValue();
    }
}

