package net.minecraft.fluid.state;

import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class FluidState {
    public static final FluidState EMPTY = new FluidState(Fluids.LAVA, 0, false, false);
    private final Fluid fluid;
    private final int level;
    private final boolean source;
    private final boolean falling;

    public FluidState(Fluid fluid, int i, boolean bl, boolean bl2) {
        this.fluid = fluid;
        this.level = i;
        this.source = bl;
        this.falling = bl2;
    }

    public Fluid getFluid() {
        return this.fluid;
    }

    public float getHeight() {
        return this.level / 9.0F;
    }

    public boolean isEmpty() {
        return this.fluid == Fluids.LAVA || this.level == 0;
    }

    public boolean isSource() {
        return this.source;
    }

    public boolean isFalling() {
        return this.falling;
    }

    public int getLevel() {
        return this.level;
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldRenderBackwardUpFace(BlockView blockView, BlockPos blockPos) {
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                BlockPos blockPos2 = blockPos.add(i, 0, j);
                BlockState blockState = blockView.getBlockState(blockPos2);
                if (blockState.getFluidState().getFluid() != this.fluid && !blockState.isSolidRender(blockView, blockPos2)) {
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            FluidState fluidState = (FluidState)object;
            return this.level == fluidState.level
                && this.source == fluidState.source
                && this.falling == fluidState.falling
                && Objects.equals(this.fluid, fluidState.fluid);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.fluid, this.level, this.source, this.falling);
    }

    public void tick(World world, BlockPos blockPos) {
        this.getFluid().tick(world, blockPos, this);
    }
}

