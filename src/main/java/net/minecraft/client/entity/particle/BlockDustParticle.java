package net.minecraft.client.entity.particle;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.particle.BlockParticleOptions;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BlockDustParticle extends BlockParticle {
    protected BlockDustParticle(World world, double d, double e, double f, double g, double h, double i, BlockState blockState) {
        super(world, d, e, f, g, h, i, blockState);
        this.velocityX = g;
        this.velocityY = h;
        this.velocityZ = i;
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<BlockParticleOptions> {
        @Nullable
        public Particle create(BlockParticleOptions blockParticleOptions, World world, double d, double e, double f, double g, double h, double i) {
            BlockState blockState = blockParticleOptions.getBlockState();
            return blockState.getRenderType() == RenderType.INVISIBLE ? null : new BlockDustParticle(world, d, e, f, g, h, i, blockState).updateColor();
        }
    }
}

