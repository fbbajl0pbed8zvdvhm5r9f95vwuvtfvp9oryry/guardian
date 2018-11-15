package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.fluid.Fluids;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class LiquidPocketFeature extends Feature<LiquidPocketConfiguration> {
    private static final BlockState NETHERRACK = Blocks.NETHERRACK.defaultState();

    public LiquidPocketFeature(Function<Dynamic<?>, ? extends LiquidPocketConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        LiquidPocketConfiguration liquidPocketConfiguration
    ) {
        if (worldAccess.getBlockState(blockPos.up()) != NETHERRACK) {
            return false;
        }

        if (!worldAccess.getBlockState(blockPos).isAir() && worldAccess.getBlockState(blockPos) != NETHERRACK) {
            return false;
        }

        int i = 0;
        if (worldAccess.getBlockState(blockPos.west()) == NETHERRACK) {
            i++;
        }

        if (worldAccess.getBlockState(blockPos.east()) == NETHERRACK) {
            i++;
        }

        if (worldAccess.getBlockState(blockPos.north()) == NETHERRACK) {
            i++;
        }

        if (worldAccess.getBlockState(blockPos.south()) == NETHERRACK) {
            i++;
        }

        if (worldAccess.getBlockState(blockPos.down()) == NETHERRACK) {
            i++;
        }

        int j = 0;
        if (worldAccess.isAir(blockPos.west())) {
            j++;
        }

        if (worldAccess.isAir(blockPos.east())) {
            j++;
        }

        if (worldAccess.isAir(blockPos.north())) {
            j++;
        }

        if (worldAccess.isAir(blockPos.south())) {
            j++;
        }

        if (worldAccess.isAir(blockPos.down())) {
            j++;
        }

        if (!liquidPocketConfiguration.avoidAir && i == 4 && j == 1 || i == 5) {
            worldAccess.setBlockState(blockPos, Blocks.LAVA.defaultState(), 2);
            worldAccess.getFluidTicks().scheduleTick(blockPos, Fluids.LAVA, 0);
        }

        return true;
    }
}

