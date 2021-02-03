package net.minecraft.world.gen.feature;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.class_5821;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.WorldAccess;

public abstract class FlowerFeature<U extends FeatureConfig> extends Feature<U> {
    public FlowerFeature(Codec<U> codec) {
        super(codec);
    }

    @Override
    public boolean generate(class_5821<U> lvt1) {
        Random random = lvt1.method_33654();
        BlockPos blockPos = lvt1.method_33655();
        StructureWorldAccess structureWorldAccess = lvt1.method_33652();
        U featureConfig = lvt1.method_33656();
        BlockState blockState = this.getFlowerState(random, blockPos, featureConfig);
        int i = 0;

        for (int j = 0; j < this.getFlowerAmount(featureConfig); j++) {
            BlockPos blockPos2 = this.getPos(random, blockPos, featureConfig);
            if (structureWorldAccess.isAir(blockPos2)
                && blockState.canPlaceAt(structureWorldAccess, blockPos2)
                && this.isPosValid(structureWorldAccess, blockPos2, featureConfig)) {
                structureWorldAccess.setBlockState(blockPos2, blockState, 2);
                i++;
            }
        }

        return i > 0;
    }

    public abstract boolean isPosValid(WorldAccess world, BlockPos pos, U config);

    public abstract int getFlowerAmount(U config);

    public abstract BlockPos getPos(Random random, BlockPos pos, U config);

    public abstract BlockState getFlowerState(Random random, BlockPos pos, U config);
}

