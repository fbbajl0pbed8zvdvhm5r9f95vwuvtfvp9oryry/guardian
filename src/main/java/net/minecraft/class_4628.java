package net.minecraft;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.BlockState;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.IWorld;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.ChunkGeneratorConfig;
import net.minecraft.world.gen.feature.Feature;

public class class_4628 extends Feature<class_4638> {
    public class_4628(Function<Dynamic<?>, ? extends class_4638> function) {
        super(function);
    }

    public boolean method_23401(
        IWorld iWorld, ChunkGenerator<? extends ChunkGeneratorConfig> chunkGenerator, Random random, BlockPos blockPos, class_4638 featureConfig
    ) {
        BlockState blockState = featureConfig.field_21237.method_23455(random, blockPos);
        BlockPos blockPos2;
        if (featureConfig.field_21246) {
            blockPos2 = iWorld.getTopPosition(Heightmap.Type.WORLD_SURFACE_WG, blockPos);
        } else {
            blockPos2 = blockPos;
        }

        int i = 0;
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int j = 0; j < featureConfig.field_21241; j++) {
            mutable.set(blockPos2)
                .setOffset(
                    random.nextInt(featureConfig.field_21242 + 1) - random.nextInt(featureConfig.field_21242 + 1),
                    random.nextInt(featureConfig.field_21243 + 1) - random.nextInt(featureConfig.field_21243 + 1),
                    random.nextInt(featureConfig.field_21244 + 1) - random.nextInt(featureConfig.field_21244 + 1)
                );
            BlockPos blockPos4 = mutable.method_10074();
            BlockState blockState2 = iWorld.getBlockState(blockPos4);
            if ((iWorld.isAir(mutable) || featureConfig.field_21245 && iWorld.getBlockState(mutable).getMaterial().isReplaceable())
                && blockState.canPlaceAt(iWorld, mutable)
                && (featureConfig.field_21239.isEmpty() || featureConfig.field_21239.contains(blockState2.getBlock()))
                && !featureConfig.field_21240.contains(blockState2)
                && (
                    !featureConfig.field_21247
                        || iWorld.getFluidState(blockPos4.west()).matches(FluidTags.WATER)
                        || iWorld.getFluidState(blockPos4.east()).matches(FluidTags.WATER)
                        || iWorld.getFluidState(blockPos4.north()).matches(FluidTags.WATER)
                        || iWorld.getFluidState(blockPos4.south()).matches(FluidTags.WATER)
                )) {
                featureConfig.field_21238.method_23403(iWorld, mutable, blockState, random);
                i++;
            }
        }

        return i > 0;
    }
}

