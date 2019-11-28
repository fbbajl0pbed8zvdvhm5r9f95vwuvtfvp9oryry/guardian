package net.minecraft.world.gen.decorator;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.VineBlock;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.IWorld;
import net.minecraft.world.gen.feature.AbstractTreeFeature;

public class TrunkVineTreeDecorator extends TreeDecorator {
    public TrunkVineTreeDecorator() {
        super(TreeDecoratorType.TRUNK_VINE);
    }

    public <T> TrunkVineTreeDecorator(Dynamic<T> dynamic) {
        this();
    }

    @Override
    public void generate(IWorld world, Random random, List<BlockPos> list, List<BlockPos> list2, Set<BlockPos> set, BlockBox box) {
        list.forEach(blockPos -> {
            if (random.nextInt(3) > 0) {
                BlockPos blockPos2 = blockPos.west();
                if (AbstractTreeFeature.isAir(world, blockPos2)) {
                    this.method_23471(world, blockPos2, VineBlock.EAST, set, box);
                }
            }

            if (random.nextInt(3) > 0) {
                BlockPos blockPos3 = blockPos.east();
                if (AbstractTreeFeature.isAir(world, blockPos3)) {
                    this.method_23471(world, blockPos3, VineBlock.WEST, set, box);
                }
            }

            if (random.nextInt(3) > 0) {
                BlockPos blockPos4 = blockPos.north();
                if (AbstractTreeFeature.isAir(world, blockPos4)) {
                    this.method_23471(world, blockPos4, VineBlock.SOUTH, set, box);
                }
            }

            if (random.nextInt(3) > 0) {
                BlockPos blockPos5 = blockPos.south();
                if (AbstractTreeFeature.isAir(world, blockPos5)) {
                    this.method_23471(world, blockPos5, VineBlock.NORTH, set, box);
                }
            }
        });
    }

    @Override
    public <T> T serialize(DynamicOps<T> ops) {
        return new Dynamic<>(
                ops,
                ops.createMap(ImmutableMap.of(ops.createString("type"), ops.createString(Registry.TREE_DECORATOR_TYPE.getId(this.field_21319).toString())))
            )
            .getValue();
    }
}

