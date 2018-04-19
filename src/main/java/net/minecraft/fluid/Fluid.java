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
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public interface Fluid {
    FluidState createState(int i, boolean bl, boolean bl2);

    @Environment(EnvType.CLIENT)
    BlockLayer getRenderLayer();

    Item asItem();

    default void tick(World world, BlockPos blockPos, FluidState fluidState) {
    }

    @Environment(EnvType.CLIENT)
    default void randomDisplayTick(World world, BlockPos blockPos, FluidState fluidState, Random random) {
    }

    default void randomTick(World world, BlockPos blockPos, FluidState fluidState, Random random) {
    }

    BlockState getLegacyBlockState(FluidState fluidState);

    @Nullable
    @Environment(EnvType.CLIENT)
    default ParticleOptions getDripParticle() {
        return null;
    }

    boolean canBeReplaced(Fluid fluid, Direction direction);

    Identifier getKey();

    Vec3d getFlow(WorldView worldView, BlockPos blockPos, FluidState fluidState);

    int getTickRate(WorldView worldView);
}

