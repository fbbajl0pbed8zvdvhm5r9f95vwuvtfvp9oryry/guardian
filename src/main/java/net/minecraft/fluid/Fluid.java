package net.minecraft.fluid;

import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public interface Fluid {
    FluidState createState(int i, boolean bl, boolean bl2);

    @Environment(EnvType.CLIENT)
    BlockLayer getRenderLayer();

    Item asItem();

    default void randomTick(World world, BlockPos blockPos, FluidState fluidState, Random random) {
    }

    @Environment(EnvType.CLIENT)
    default void randomDisplayTick(World world, BlockPos blockPos, FluidState fluidState, Random random) {
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    default ParticleOptions getDripParticle() {
        return null;
    }

    int m_04813085(WorldAccess worldAccess);

    BlockState getLegacyBlockState(FluidState fluidState);

    int m_11029529(WorldAccess worldAccess);

    int getTickRate(WorldAccess worldAccess);

    boolean canBeReplaced(Fluid fluid);
}

