package net.minecraft.client.entity.particle;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.RenderType;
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
    public static class Factory implements ParticleFactory {
        @Nullable
        @Override
        public Particle create(int i, World world, double d, double e, double f, double g, double h, double j, int... is) {
            BlockState blockState = Block.deserialize(is[0]);
            return blockState.getRenderType() == RenderType.INVISIBLE ? null : new BlockDustParticle(world, d, e, f, g, h, j, blockState).updateColor();
        }
    }
}

