package net.minecraft.client.entity.particle;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.particle.BlockParticleOptions;
import net.minecraft.unmapped.C_2206606;
import net.minecraft.unmapped.C_3465323;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BlockParticle extends C_3465323 {
    private final BlockState state;
    private BlockPos pos;
    private final float f_2075242;
    private final float f_5047899;

    public BlockParticle(World world, double d, double e, double f, double g, double h, double i, BlockState blockState) {
        super(world, d, e, f, g, h, i);
        this.state = blockState;
        this.m_7161721(Minecraft.getInstance().getBlockRenderDispatcher().getModelShaper().getParticleIcon(blockState));
        this.gravity = 1.0F;
        this.red = 0.6F;
        this.green = 0.6F;
        this.blue = 0.6F;
        this.f_2472743 /= 2.0F;
        this.f_2075242 = this.random.nextFloat() * 3.0F;
        this.f_5047899 = this.random.nextFloat() * 3.0F;
    }

    @Override
    public C_2206606 m_7185001() {
        return C_2206606.f_7709489;
    }

    public BlockParticle init(BlockPos blockPos) {
        this.pos = blockPos;
        if (this.state.getBlock() == Blocks.GRASS_BLOCK) {
            return this;
        }

        this.setRgb(blockPos);
        return this;
    }

    public BlockParticle updateColor() {
        this.pos = new BlockPos(this.x, this.y, this.z);
        Block block = this.state.getBlock();
        if (block == Blocks.GRASS_BLOCK) {
            return this;
        }

        this.setRgb(this.pos);
        return this;
    }

    protected void setRgb(@Nullable BlockPos blockPos) {
        int i = Minecraft.getInstance().getBlockColors().get(this.state, this.world, blockPos, 0);
        this.red *= (i >> 16 & 0xFF) / 255.0F;
        this.green *= (i >> 8 & 0xFF) / 255.0F;
        this.blue *= (i & 0xFF) / 255.0F;
    }

    @Override
    protected float m_0783457() {
        return this.f_6871557.getU((this.f_2075242 + 1.0F) / 4.0F * 16.0F);
    }

    @Override
    protected float m_9318665() {
        return this.f_6871557.getU(this.f_2075242 / 4.0F * 16.0F);
    }

    @Override
    protected float m_9900573() {
        return this.f_6871557.getV(this.f_5047899 / 4.0F * 16.0F);
    }

    @Override
    protected float m_8079442() {
        return this.f_6871557.getV((this.f_5047899 + 1.0F) / 4.0F * 16.0F);
    }

    @Override
    public int getLightColor(float f) {
        int i = super.getLightColor(f);
        int j = 0;
        if (this.world.isChunkLoaded(this.pos)) {
            j = this.world.getLightColor(this.pos, 0);
        }

        return i == 0 ? j : i;
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<BlockParticleOptions> {
        public Particle create(BlockParticleOptions blockParticleOptions, World world, double d, double e, double f, double g, double h, double i) {
            BlockState blockState = blockParticleOptions.getBlockState();
            return !blockState.isAir() && blockState.getBlock() != Blocks.MOVING_BLOCK
                ? new BlockParticle(world, d, e, f, g, h, i, blockState).updateColor()
                : null;
        }
    }
}

