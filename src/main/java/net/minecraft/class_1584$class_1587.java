package net.minecraft;

import net.minecraft.entity.ai.pathing.LandPathNodeMaker;
import net.minecraft.entity.ai.pathing.PathNodeType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

class class_1584$class_1587 extends LandPathNodeMaker {
    private class_1584$class_1587() {
    }

    @Override
    protected PathNodeType method_61(BlockView blockView, boolean bl, boolean bl2, BlockPos blockPos, PathNodeType pathNodeType) {
        return pathNodeType == PathNodeType.LEAVES ? PathNodeType.OPEN : super.method_61(blockView, bl, bl2, blockPos, pathNodeType);
    }
}

