package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class LiquidFallFeature extends Feature<LiquidFallConfiguration> {
    public LiquidFallFeature(Function<Dynamic<?>, ? extends LiquidFallConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        LiquidFallConfiguration liquidFallConfiguration
    ) {
        if (!Block.isStone(worldAccess.getBlockState(blockPos.up()).getBlock())) {
            return false;
        }

        if (!Block.isStone(worldAccess.getBlockState(blockPos.down()).getBlock())) {
            return false;
        }

        BlockState blockState = worldAccess.getBlockState(blockPos);
        if (!blockState.isAir() && !Block.isStone(blockState.getBlock())) {
            return false;
        }

        int i = 0;
        int j = 0;
        if (Block.isStone(worldAccess.getBlockState(blockPos.west()).getBlock())) {
            j++;
        }

        if (Block.isStone(worldAccess.getBlockState(blockPos.east()).getBlock())) {
            j++;
        }

        if (Block.isStone(worldAccess.getBlockState(blockPos.north()).getBlock())) {
            j++;
        }

        if (Block.isStone(worldAccess.getBlockState(blockPos.south()).getBlock())) {
            j++;
        }

        int k = 0;
        if (worldAccess.isAir(blockPos.west())) {
            k++;
        }

        if (worldAccess.isAir(blockPos.east())) {
            k++;
        }

        if (worldAccess.isAir(blockPos.north())) {
            k++;
        }

        if (worldAccess.isAir(blockPos.south())) {
            k++;
        }

        if (j == 3 && k == 1) {
            worldAccess.setBlockState(blockPos, liquidFallConfiguration.liquid.getLegacyBlockState(), 2);
            worldAccess.getFluidTicks().scheduleTick(blockPos, liquidFallConfiguration.liquid.getFluid(), 0);
            i++;
        }

        return i > 0;
    }
}

