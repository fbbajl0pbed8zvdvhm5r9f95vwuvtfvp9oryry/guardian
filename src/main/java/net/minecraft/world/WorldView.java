package net.minecraft.world;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.border.WorldBorder;

public interface WorldView extends BlockView {
    boolean isAir(BlockPos blockPos);

    Biome getBiome(BlockPos blockPos);

    int getLight(LightType lightType, BlockPos blockPos);

    int getLight(BlockPos blockPos, int i);

    boolean hasSkyAccess(BlockPos blockPos);

    BlockPos getHeight(BlockPos blockPos);

    BlockPos getSurfaceHeight(BlockPos blockPos);

    BlockPos getPrecipitationHeight(BlockPos blockPos);

    FluidState getFluidState(BlockPos blockPos);

    WorldBorder getWorldBorder();

    default boolean isWater(BlockPos blockPos) {
        return this.getFluidState(blockPos).getFluid() == Fluids.EMPTY;
    }

    List<Entity> getEntities(@Nullable Entity entity, Box box);

    int getDirectSignal(BlockPos blockPos, Direction direction);

    boolean isClient();
}

